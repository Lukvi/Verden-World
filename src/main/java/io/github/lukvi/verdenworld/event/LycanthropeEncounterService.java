package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.entity.VerdenLycanthropeEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.Heightmap;

/**
 * Encontro raro com licantropos no entorno do Pântano Palusfor.
 * A localização e a criatura vêm do livro; frequência, raio e regras de spawn
 * são adaptações para o modo de exploração.
 */
public final class LycanthropeEncounterService {
    private static final int CHECK_INTERVAL = 1200;
    private static final int REGION_RADIUS = 420;
    private static final String[] CANONICAL_HUNTING_GROUNDS = {"pantano_palusfor", "campos_malditos"};
    private static final int PLAYER_RADIUS = 160;
    private static final int MAX_NEAR_PLAYER = 2;
    private static final int[][] OFFSETS = {
            {31, 12}, {-28, 19}, {17, -35}, {-39, -22},
            {44, 7}, {-12, 46}, {8, -51}, {-48, 34}
    };

    private LycanthropeEncounterService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(LycanthropeEncounterService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % CHECK_INTERVAL != 0L) return;
        if (!(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        long time = world.getTimeOfDay() % 24000L;
        if (time < 13000L || time > 23000L) return;

        var huntingGrounds = java.util.Arrays.stream(CANONICAL_HUNTING_GROUNDS)
                .map(id -> VerdenWorldMod.terrain().byId.get(id))
                .filter(location -> location != null && !location.pending)
                .toList();
        if (huntingGrounds.isEmpty()) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator()) continue;
            boolean nearCanonicalGround = huntingGrounds.stream().anyMatch(location ->
                    distanceSquared(player.getX(), player.getZ(), location.x, location.z)
                            <= (double) REGION_RADIUS * REGION_RADIUS);
            if (!nearCanonicalGround) continue;
            if (countNearby(world, player) >= MAX_NEAR_PLAYER) continue;
            if (world.random.nextInt(5) != 0) continue;
            spawnOne(world, player);
        }
    }

    private static int countNearby(ServerWorld world, ServerPlayerEntity player) {
        Box area = player.getBoundingBox().expand(PLAYER_RADIUS, 48.0, PLAYER_RADIUS);
        return world.getOtherEntities(player, area,
                entity -> entity instanceof VerdenLycanthropeEntity && entity.isAlive()).size();
    }

    private static void spawnOne(ServerWorld world, ServerPlayerEntity player) {
        int start = world.random.nextInt(OFFSETS.length);
        VerdenTerrain terrain = VerdenWorldMod.terrain();
        for (int attempt = 0; attempt < OFFSETS.length; attempt++) {
            int[] offset = OFFSETS[(start + attempt) % OFFSETS.length];
            int x = player.getBlockX() + offset[0];
            int z = player.getBlockZ() + offset[1];
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;

            if (nearSettlement(terrain, x, z)) continue;
            var column = terrain.sample(x, z);
            boolean suitableBiome = "minecraft:swamp".equals(column.mcBiome)
                    || "minecraft:mangrove_swamp".equals(column.mcBiome)
                    || "minecraft:plains".equals(column.mcBiome)
                    || "minecraft:forest".equals(column.mcBiome)
                    || "minecraft:dark_forest".equals(column.mcBiome)
                    || "minecraft:meadow".equals(column.mcBiome);
            if (!suitableBiome) continue;

            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos feet = new BlockPos(x, y, z);
            BlockPos head = feet.up();
            BlockPos floor = feet.down();
            if (!world.getBlockState(feet).isAir() || !world.getBlockState(head).isAir()) continue;
            var floorState = world.getBlockState(floor);
            if (!floorState.isSolidBlock(world, floor)
                    || floorState.isOf(net.minecraft.block.Blocks.CACTUS)
                    || floorState.isOf(net.minecraft.block.Blocks.MAGMA_BLOCK)
                    || floorState.isOf(net.minecraft.block.Blocks.POINTED_DRIPSTONE)
                    || floorState.isOf(net.minecraft.block.Blocks.CAMPFIRE)
                    || floorState.isOf(net.minecraft.block.Blocks.SOUL_CAMPFIRE)) continue;
            if (!world.getFluidState(feet).isEmpty() || !world.getFluidState(head).isEmpty()) continue;

            VerdenLycanthropeEntity creature = VerdenWorldMod.LYCANTHROPE.create(world);
            if (creature == null) return;
            creature.refreshPositionAndAngles(x + 0.5, y, z + 0.5,
                    world.random.nextFloat() * 360.0F, 0.0F);
            if (world.spawnEntity(creature)) {
                VerdenWorldMod.LOG.debug("Licantropo encontrado perto do Pântano Palusfor em ({}, {}, {})", x, y, z);
            }
            return;
        }
    }

    private static boolean nearSettlement(VerdenTerrain terrain, int x, int z) {
        for (Location location : terrain.locations) {
            if (location.pending || !location.isSettlement()) continue;
            if (distanceSquared(x, z, location.x, location.z) < 96.0 * 96.0) return true;
        }
        return false;
    }

    private static double distanceSquared(double x1, double z1, double x2, double z2) {
        double dx = x1 - x2;
        double dz = z1 - z2;
        return dx * dx + dz * dz;
    }
}
