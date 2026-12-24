package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.RoadEncounterPolicy;
import io.github.lukvi.verdenworld.core.TravelerDeparturePolicy;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.core.WorldEvent;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import io.github.lukvi.verdenworld.world.RegionalRoadStructures;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.Heightmap;

/**
 * Encontros ocasionais com viajantes em áreas afastadas de assentamentos.
 * O viajante é um figurante original de gameplay, não um NPC canônico
 * nem a afirmação de uma rota fixa nos livros.
 */
public final class RoadEncounterService {
    private static final int CHECK_INTERVAL_TICKS = 1200;
    private static final int SETTLEMENT_CLEARANCE = 72;
    private static final int ENCOUNTER_RADIUS = 112;
    private static final int[][] OFFSETS = {
            {28, 8}, {-31, 12}, {14, -34}, {-22, -29},
            {39, -18}, {-8, 42}, {45, 27}, {-43, -35}
    };

    private RoadEncounterService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(RoadEncounterService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % CHECK_INTERVAL_TICKS != 0L) return;
        if (!(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;

        VerdenTerrain terrain = VerdenWorldMod.terrain();
        for (ServerPlayerEntity player : world.getPlayers()) {
            // Espectadores não devem materializar entidades; tempestades fortes
            // também suspendem novos encontros até o tempo melhorar.
            if (!RoadEncounterPolicy.shouldRoll(player.isSpectator(), world.isThundering())) continue;
            int chanceDenominator = RoadEncounterPolicy.chanceDenominator(
                    hasActiveTravelEvent(world, terrain, player));
            if (world.random.nextInt(chanceDenominator) != 0) continue;
            if (!RoadEncounterPolicy.shouldSpawn(
                    hasNearbyTraveler(world, player), nearSettlement(terrain, player))) continue;
            spawnTraveler(world, terrain, player);
        }
    }

    private static boolean hasActiveTravelEvent(ServerWorld world, VerdenTerrain terrain, ServerPlayerEntity player) {
        Location nearest = terrain.nearestLocation(player.getBlockX(), player.getBlockZ());
        if (nearest == null || nearest.region == null || nearest.region.isBlank()) return false;
        long day = VerdenCalendar.atWorldTicks(world.getTime()).dayOfWorld();
        return PlayerProgressState.get(world).worldEvents()
                .activeOn(day, nearest.region.toLowerCase(java.util.Locale.ROOT)).stream()
                .anyMatch(event -> event.category() == WorldEvent.Category.TRAVEL);
    }

    private static boolean hasNearbyTraveler(ServerWorld world, ServerPlayerEntity player) {
        Box area = player.getBoundingBox().expand(ENCOUNTER_RADIUS, 48.0, ENCOUNTER_RADIUS);
        return !world.getEntitiesByType(VerdenWorldMod.RESIDENT, area,
                resident -> resident.isAlive() && ResidentProfile.TRAVELER.id().equals(resident.getProfileId())).isEmpty();
    }

    private static boolean nearSettlement(VerdenTerrain terrain, ServerPlayerEntity player) {
        return nearSettlement(terrain, player.getX(), player.getZ());
    }

    private static boolean nearSettlement(VerdenTerrain terrain, double x, double z) {
        for (Location location : terrain.locations) {
            if (io.github.lukvi.verdenworld.core.SettlementClearancePolicy.blocksEncounterAt(
                    location.pending, location.isSettlement(), location.x, location.z,
                    x, z, SETTLEMENT_CLEARANCE)) return true;
        }
        return false;
    }

    private static void spawnTraveler(ServerWorld world, VerdenTerrain terrain, ServerPlayerEntity player) {
        int start = world.random.nextInt(OFFSETS.length);
        for (int attempt = 0; attempt < OFFSETS.length; attempt++) {
            int[] offset = OFFSETS[(start + attempt) % OFFSETS.length];
            int x = player.getBlockX() + offset[0];
            int z = player.getBlockZ() + offset[1];
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;

            // Encontros acontecem no acostamento de uma estrada existente, não
            // em qualquer clareira aleatória. Mantemos espaço para o pequeno
            // acampamento sem ocupar a faixa de passagem.
            double roadDistance = RegionalRoadStructures.distanceToRoad(terrain, x + 0.5, z + 0.5);
            if (roadDistance < 6.0D || roadDistance > 12.0D) continue;
            // O jogador pode estar longe da cidade enquanto o offset escolhido cai
            // dentro dela; valide o local efetivo antes de criar entidade ou acampamento.
            if (nearSettlement(terrain, x + 0.5, z + 0.5)) continue;

            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos feet = new BlockPos(x, y, z);
            BlockPos head = feet.up();
            BlockPos floor = feet.down();
            if (!world.getBlockState(feet).isAir() || !world.getBlockState(head).isAir()) continue;
            if (!ResidentPopulationService.isSafeResidentGround(world, floor)) continue;
            if (!world.getFluidState(feet).isEmpty() || !world.getFluidState(head).isEmpty()) continue;

            VerdenResidentEntity traveler = VerdenWorldMod.RESIDENT.create(world);
            if (traveler == null) continue;
            traveler.assignProfile(ResidentProfile.TRAVELER);
            traveler.scheduleTravelerDeparture(world.getTime(), TravelerDeparturePolicy.DEFAULT_LIFETIME_TICKS);
            traveler.setCustomNameVisible(false);
            traveler.refreshPositionAndAngles(x + 0.5, y, z + 0.5,
                    world.random.nextFloat() * 360.0F, 0.0F);
            // A checagem de pés/cabeça não cobre a largura e a altura reais
            // da entidade; rejeita galhos, paredes e outros obstáculos no AABB.
            if (!world.isSpaceEmpty(traveler)) continue;
            if (!world.spawnEntity(traveler)) {
                traveler.discard();
                continue;
            }
            boolean campBuilt = buildSmallRoadsideCamp(world, x, y, z);
            VerdenWorldMod.LOG.debug("Encontro de estrada: viajante apareceu em ({}, {}, {}); acampamento={}",
                    x, y, z, campBuilt);
            return;
        }
    }

    /**
     * Pequeno abrigo improvisado, construído apenas em espaço vazio e em terreno
     * já sólido. É uma ambientação temporária de gameplay, não arquitetura canônica.
     */
    private static boolean allChunksLoaded(ServerWorld world, BlockPos[] positions) {
        for (BlockPos pos : positions) {
            if (!world.getChunkManager().isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)) return false;
        }
        return true;
    }

    private static boolean buildSmallRoadsideCamp(ServerWorld world, int x, int y, int z) {
        boolean alongX = world.random.nextBoolean();
        int dx = alongX ? 1 : 0;
        int dz = alongX ? 0 : 1;
        BlockPos leftPost = new BlockPos(x - dx, y, z - dz);
        BlockPos rightPost = new BlockPos(x + dx, y, z + dz);
        BlockPos roof = new BlockPos(x, y + 2, z);
        BlockPos leftTop = leftPost.up();
        BlockPos rightTop = rightPost.up();
        BlockPos fire = new BlockPos(x + dz * 2, y, z + dx * 2);
        BlockPos supplies = new BlockPos(x - dz * 2, y, z - dx * 2);
        BlockPos[] airPositions = {leftPost, rightPost, roof, leftTop, rightTop, fire, supplies};
        BlockPos[] floorPositions = {leftPost.down(), rightPost.down(), fire.down(), supplies.down()};

        // A barraca pode atravessar uma borda de chunk mesmo quando o viajante
        // está num chunk carregado. Validar o conjunto inteiro evita leituras
        // que forcem chunks vizinhos a carregar durante um encontro aleatório.
        if (!allChunksLoaded(world, airPositions) || !allChunksLoaded(world, floorPositions)) return false;

        for (BlockPos pos : airPositions) {
            if (!world.getBlockState(pos).isAir() || !world.getFluidState(pos).isEmpty()) return false;
        }
        for (BlockPos pos : floorPositions) {
            if (!ResidentPopulationService.isSafeResidentGround(world, pos)) return false;
        }

        // Três paletas simples e duas orientações dão variedade sem ampliar
        // a área ocupada nem transformar o abrigo em arquitetura canônica.
        int style = world.random.nextInt(3);
        var log = switch (style) {
            case 1 -> Blocks.DARK_OAK_LOG.getDefaultState();
            case 2 -> Blocks.BIRCH_LOG.getDefaultState();
            default -> Blocks.SPRUCE_LOG.getDefaultState();
        };
        var fence = switch (style) {
            case 1 -> Blocks.DARK_OAK_FENCE.getDefaultState();
            case 2 -> Blocks.BIRCH_FENCE.getDefaultState();
            default -> Blocks.SPRUCE_FENCE.getDefaultState();
        };
        var cloth = switch (style) {
            case 1 -> Blocks.LIGHT_GRAY_WOOL.getDefaultState();
            case 2 -> Blocks.BROWN_WOOL.getDefaultState();
            default -> Blocks.WHITE_WOOL.getDefaultState();
        };
        world.setBlockState(leftPost, log);
        world.setBlockState(rightPost, log);
        world.setBlockState(leftTop, fence);
        world.setBlockState(rightTop, fence);
        world.setBlockState(roof, cloth);
        world.setBlockState(fire, Blocks.CAMPFIRE.getDefaultState());
        world.setBlockState(supplies, Blocks.BARREL.getDefaultState());
        if (world.getBlockEntity(supplies) instanceof BarrelBlockEntity barrel) {
            barrel.setStack(0, new ItemStack(Items.BREAD, 2 + world.random.nextInt(3)));
            barrel.setStack(1, new ItemStack(Items.TORCH, 4 + world.random.nextInt(3)));
            ItemStack extra = world.random.nextBoolean()
                    ? new ItemStack(Items.COOKED_COD)
                    : new ItemStack(Items.APPLE, 1 + world.random.nextInt(2));
            barrel.setStack(2, extra);
            barrel.markDirty();
        }
        return true;
    }
}
