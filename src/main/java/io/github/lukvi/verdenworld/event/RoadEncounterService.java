package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.block.Blocks;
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
            if (world.random.nextInt(4) != 0) continue;
            if (hasNearbyTraveler(world, player)) continue;
            if (nearSettlement(terrain, player)) continue;
            spawnTraveler(world, player);
        }
    }

    private static boolean hasNearbyTraveler(ServerWorld world, ServerPlayerEntity player) {
        Box area = player.getBoundingBox().expand(ENCOUNTER_RADIUS, 48.0, ENCOUNTER_RADIUS);
        return !world.getEntitiesByType(VerdenWorldMod.RESIDENT, area,
                resident -> resident.isAlive() && ResidentProfile.TRAVELER.id().equals(resident.getProfileId())).isEmpty();
    }

    private static boolean nearSettlement(VerdenTerrain terrain, ServerPlayerEntity player) {
        double limit = (double) SETTLEMENT_CLEARANCE * SETTLEMENT_CLEARANCE;
        for (Location location : terrain.locations) {
            if (location.pending) continue;
            double dx = location.x - player.getX();
            double dz = location.z - player.getZ();
            if (dx * dx + dz * dz < limit) return true;
        }
        return false;
    }

    private static void spawnTraveler(ServerWorld world, ServerPlayerEntity player) {
        int start = world.random.nextInt(OFFSETS.length);
        for (int attempt = 0; attempt < OFFSETS.length; attempt++) {
            int[] offset = OFFSETS[(start + attempt) % OFFSETS.length];
            int x = player.getBlockX() + offset[0];
            int z = player.getBlockZ() + offset[1];
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;

            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos feet = new BlockPos(x, y, z);
            BlockPos head = feet.up();
            BlockPos floor = feet.down();
            if (!world.getBlockState(feet).isAir() || !world.getBlockState(head).isAir()) continue;
            if (!world.getBlockState(floor).isSolidBlock(world, floor)) continue;
            if (!world.getFluidState(feet).isEmpty() || !world.getFluidState(head).isEmpty()) continue;

            VerdenResidentEntity traveler = VerdenWorldMod.RESIDENT.create(world);
            if (traveler == null) return;
            traveler.assignProfile(ResidentProfile.TRAVELER);
            traveler.setCustomNameVisible(false);
            traveler.refreshPositionAndAngles(x + 0.5, y, z + 0.5,
                    world.random.nextFloat() * 360.0F, 0.0F);
            if (world.spawnEntity(traveler)) {
                boolean campBuilt = buildSmallRoadsideCamp(world, x, y, z);
                VerdenWorldMod.LOG.debug("Encontro de estrada: viajante apareceu em ({}, {}, {}); acampamento={}",
                        x, y, z, campBuilt);
            }
            return;
        }
    }

    /**
     * Pequeno abrigo improvisado, construído apenas em espaço vazio e em terreno
     * já sólido. É uma ambientação temporária de gameplay, não arquitetura canônica.
     */
    private static boolean buildSmallRoadsideCamp(ServerWorld world, int x, int y, int z) {
        BlockPos leftPost = new BlockPos(x - 1, y, z);
        BlockPos rightPost = new BlockPos(x + 1, y, z);
        BlockPos roof = new BlockPos(x, y + 2, z);
        BlockPos leftTop = leftPost.up();
        BlockPos rightTop = rightPost.up();
        BlockPos fire = new BlockPos(x + 2, y, z);
        BlockPos[] airPositions = {leftPost, rightPost, roof, leftTop, rightTop, fire};
        BlockPos[] floorPositions = {leftPost.down(), rightPost.down(), fire.down()};

        for (BlockPos pos : airPositions) {
            if (!world.getBlockState(pos).isAir() || !world.getFluidState(pos).isEmpty()) return false;
        }
        for (BlockPos pos : floorPositions) {
            if (!world.getBlockState(pos).isSolidBlock(world, pos)) return false;
        }

        world.setBlockState(leftPost, Blocks.SPRUCE_LOG.getDefaultState());
        world.setBlockState(rightPost, Blocks.SPRUCE_LOG.getDefaultState());
        world.setBlockState(leftTop, Blocks.SPRUCE_FENCE.getDefaultState());
        world.setBlockState(rightTop, Blocks.SPRUCE_FENCE.getDefaultState());
        world.setBlockState(roof, Blocks.WHITE_WOOL.getDefaultState());
        world.setBlockState(fire, Blocks.CAMPFIRE.getDefaultState());
        return true;
    }
}
