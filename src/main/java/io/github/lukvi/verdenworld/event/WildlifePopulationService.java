package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.FaunaContent;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.Heightmap;

/**
 * Pequena camada de fauna ambiente para o continente.
 * Usa espécies vanilla e biomas efetivamente amostrados no terreno de Verden;
 * não cria espécies ou distribuições como afirmações de cânone.
 */
public final class WildlifePopulationService {
    private static final int WILDLIFE_RADIUS = 144;
    private static final int MAX_WILDLIFE_NEAR_PLAYER = 8;
    private static final int SPAWN_INTERVAL_TICKS = 600;
    private static final int VARIATIONS = 6;
    private static final int[][] OFFSETS = {
            {36, 12}, {-42, 19}, {18, -47}, {-31, -38},
            {55, -8}, {-12, 57}, {8, -63}, {-58, -24},
            {64, 31}, {-67, 42}, {43, 61}, {-49, -62}
    };

    private WildlifePopulationService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(WildlifePopulationService::tick);
    }

    private static void tick(ServerWorld world) {
        // A fauna acompanha o mesmo relógio persistente usado pelo calendário global,
        // evitando ciclos diferentes quando o jogador alterna entre dimensões.
        long persistentTime = PlayerProgressState.persistentWorldTime(world);
        if (persistentTime % SPAWN_INTERVAL_TICKS != 0L) return;
        if (!(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        // Adaptação de ambientação: durante tempestades fortes, novos grupos
        // não surgem ao ar livre; chuva comum apenas reduz a frequência.
        if (world.isThundering() || (world.isRaining() && world.random.nextBoolean())) return;

        VerdenTerrain terrain = VerdenWorldMod.terrain();
        long day = VerdenCalendar.atWorldTicks(persistentTime).dayOfWorld();
        var eventCalendar = PlayerProgressState.get(world).worldEvents();
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator() || countNearbyWildlife(world, player) >= MAX_WILDLIFE_NEAR_PLAYER) continue;
            Location nearest = terrain.nearestLocation(player.getBlockX(), player.getBlockZ());
            if (nearest != null && nearest.isSettlement()
                    && squaredDistance(nearest.x, nearest.z, player.getBlockX(), player.getBlockZ())
                    < 52.0 * 52.0) continue;
            if (nearest != null && eventCalendar.activeOn(day,
                    nearest.region.toLowerCase(java.util.Locale.ROOT)).stream()
                    .anyMatch(event -> event.category() == io.github.lukvi.verdenworld.core.WorldEvent.Category.WEATHER))
                continue;
            spawnOne(world, terrain, player);
        }
    }

    private static int countNearbyWildlife(ServerWorld world, ServerPlayerEntity player) {
        Box area = player.getBoundingBox().expand(WILDLIFE_RADIUS, 64.0, WILDLIFE_RADIUS);
        return world.getOtherEntities(player, area, WildlifePopulationService::isManagedWildlife).size();
    }

    private static boolean isManagedWildlife(Entity entity) {
        // Conta também criaturas passivas adicionadas por mods parceiros.
        // Assim o limite local considera Naturalist/Mo' Animals, em vez de
        // limitar apenas as espécies vanilla e permitir superpopulação.
        return entity instanceof MobEntity
                && entity.getType().getSpawnGroup() == net.minecraft.entity.SpawnGroup.CREATURE;
    }

    private static void spawnOne(ServerWorld world, VerdenTerrain terrain, ServerPlayerEntity player) {
        int start = world.random.nextInt(OFFSETS.length);
        for (int attempt = 0; attempt < OFFSETS.length; attempt++) {
            int[] offset = OFFSETS[(start + attempt) % OFFSETS.length];
            int x = player.getBlockX() + offset[0];
            int z = player.getBlockZ() + offset[1];
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;

            Column column = terrain.sample(x, z);
            EntityType<? extends MobEntity> species = speciesFor(column.mcBiome, world.random.nextInt(VARIATIONS));
            if (species == null) continue;

            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos feet = new BlockPos(x, y, z);
            BlockPos floor = feet.down();
            if (!isSafeAnimalFloor(world, floor)) continue;
            if (!world.getFluidState(feet).isEmpty()) continue;

            MobEntity animal = species.create(world);
            if (animal == null) continue;
            animal.refreshPositionAndAngles(x + 0.5, y, z + 0.5, world.random.nextFloat() * 360.0F, 0.0F);
            if (!world.isSpaceEmpty(animal)) {
                animal.discard();
                continue;
            }
            if (!world.spawnEntity(animal)) {
                animal.discard();
                continue;
            }
            VerdenWorldMod.LOG.debug("Fauna ambiente criada: {} em ({}, {}, {})",
                    species, x, y, z);
            spawnCompanion(world, terrain, player, species, x, z, column.mcBiome);
            return;
        }
    }

    /**
     * Adaptação de ambientação: algumas espécies sociáveis podem surgir em
     * pequenos pares, em vez de sempre aparecerem como indivíduos isolados.
     * O grupo é limitado a dois animais e respeita o mesmo bioma e o teto local.
     */
    private static void spawnCompanion(ServerWorld world, VerdenTerrain terrain,
                                        ServerPlayerEntity player,
                                        EntityType<? extends MobEntity> species,
                                        int originX, int originZ, String originBiome) {
        if (world.random.nextBoolean()) return;
        if (species != EntityType.RABBIT && species != EntityType.GOAT
                && species != EntityType.PIG && species != EntityType.CHICKEN
                && species != EntityType.SHEEP && species != EntityType.HORSE
                && species != EntityType.COW
                && species != FaunaContent.DEER && species != FaunaContent.BOAR) return;
        if (countNearbyWildlife(world, player) >= MAX_WILDLIFE_NEAR_PLAYER) return;

        int[][] groupOffsets = {{4, 2}, {-4, 2}, {2, -4}, {-3, -4},
                {6, 0}, {0, 6}, {-6, 0}, {0, -6}};
        int start = world.random.nextInt(groupOffsets.length);
        for (int attempt = 0; attempt < groupOffsets.length; attempt++) {
            int[] offset = groupOffsets[(start + attempt) % groupOffsets.length];
            int x = originX + offset[0];
            int z = originZ + offset[1];
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;

            Column column = terrain.sample(x, z);
            if (!originBiome.equals(column.mcBiome) || !supportsSpecies(column.mcBiome, species)) continue;

            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos feet = new BlockPos(x, y, z);
            BlockPos floor = feet.down();
            if (!isSafeAnimalFloor(world, floor)
                    || !world.getFluidState(feet).isEmpty()) continue;

            MobEntity companion = species.create(world);
            if (companion == null) continue;
            companion.refreshPositionAndAngles(x + 0.5, y, z + 0.5,
                    world.random.nextFloat() * 360.0F, 0.0F);
            if (!world.isSpaceEmpty(companion)) {
                companion.discard();
                continue;
            }
            if (!world.spawnEntity(companion)) {
                companion.discard();
                continue;
            }
            VerdenWorldMod.LOG.debug("Grupo de fauna ambiente: {} em ({}, {}, {})",
                    species, x, y, z);
            return;
        }
    }


    /** Evita criar animais sobre superfícies que causam dano ou queimadura. */
    private static boolean isSafeAnimalFloor(ServerWorld world, BlockPos floor) {
        var state = world.getBlockState(floor);
        if (!state.isSolidBlock(world, floor)) return false;
        return !state.isOf(Blocks.FARMLAND) && !state.isOf(Blocks.CACTUS) && !state.isOf(Blocks.MAGMA_BLOCK)
                && !state.isOf(Blocks.CAMPFIRE) && !state.isOf(Blocks.SOUL_CAMPFIRE)
                && !state.isOf(Blocks.FIRE) && !state.isOf(Blocks.SOUL_FIRE)
                && !state.isOf(Blocks.WITHER_ROSE);
    }

    private static boolean supportsSpecies(String biome, EntityType<? extends MobEntity> species) {
        for (int variation = 0; variation < VARIATIONS; variation++) {
            if (species == speciesFor(biome, variation)) return true;
        }
        return false;
    }

    private static EntityType<? extends MobEntity> speciesFor(String biome, int variation) {
        if (biome == null) return null;
        return switch (biome) {
            case "minecraft:desert", "minecraft:badlands", "minecraft:eroded_badlands" ->
                    EntityType.RABBIT;
            case "minecraft:swamp", "minecraft:mangrove_swamp" ->
                    variation < 2 ? FaunaContent.BOAR : EntityType.FROG;
            case "minecraft:jagged_peaks", "minecraft:frozen_peaks",
                    "minecraft:stony_peaks", "minecraft:snowy_slopes" ->
                    variation == 0 ? EntityType.GOAT : EntityType.RABBIT;
            case "minecraft:taiga", "minecraft:old_growth_pine_taiga",
                    "minecraft:old_growth_spruce_taiga", "minecraft:snowy_taiga",
                    "minecraft:grove" -> switch (variation) {
                        case 0 -> EntityType.WOLF;
                        case 1 -> EntityType.FOX;
                        case 2, 3 -> FaunaContent.DEER;
                        default -> EntityType.RABBIT;
                    };
            case "minecraft:snowy_plains" ->
                    variation == 0 ? EntityType.WOLF : EntityType.RABBIT;
            case "minecraft:forest", "minecraft:flower_forest", "minecraft:birch_forest", "verden_world:floresta_verlaaf",
                    "minecraft:old_growth_birch_forest", "minecraft:dark_forest" -> switch (variation) {
                        case 0 -> EntityType.FOX;
                        case 1 -> EntityType.COW;
                        case 2 -> EntityType.PIG;
                        case 3 -> FaunaContent.DEER;
                        case 4 -> FaunaContent.BOAR;
                        default -> EntityType.RABBIT;
                    };
            case "minecraft:jungle", "minecraft:sparse_jungle", "minecraft:bamboo_jungle" ->
                    variation == 0 ? EntityType.PIG : variation == 1 ? EntityType.CHICKEN : EntityType.COW;
            case "minecraft:plains", "minecraft:sunflower_plains" -> switch (variation) {
                case 0 -> EntityType.SHEEP;
                case 1 -> EntityType.CHICKEN;
                case 2 -> EntityType.HORSE;
                default -> EntityType.COW;
            };
            case "minecraft:meadow" -> switch (variation) {
                case 0 -> EntityType.SHEEP;
                case 1 -> EntityType.HORSE;
                case 2 -> FaunaContent.DEER;
                default -> EntityType.COW;
            };
            case "minecraft:savanna", "minecraft:savanna_plateau" ->
                    variation == 0 ? EntityType.HORSE : variation == 1 ? EntityType.CHICKEN : EntityType.COW;
            default -> null;
        };
    }

    private static double squaredDistance(double x1, double z1, double x2, double z2) {
        double dx = x1 - x2;
        double dz = z1 - z2;
        return dx * dx + dz * dz;
    }
}
