package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.SettlementDemographics;
import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog;
import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog.Entry;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.minecraft.block.Blocks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.Heightmap;

import java.util.List;

/**
 * Mantém milhares de perfis virtuais e materializa apenas moradores próximos.
 * Todas as localidades habitadas, inclusive Flerin, participam da ativação.
 */
public final class ResidentPopulationService {
    private static final double RESIDENT_RADIUS = 88.0;
    private static final int SPAWN_BATCH_PER_PLAYER = 4;

    private ResidentPopulationService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(ResidentPopulationService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 100L != 0L) return;
        if (!(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        PlayerProgressState state = PlayerProgressState.get(world);

        for (ServerPlayerEntity player : world.getPlayers()) {
            for (String settlementId : ResidentPopulationCatalog.activeSettlementIds()) {
                Location settlement = VerdenWorldMod.terrain().byId.get(settlementId);
                if (settlement == null || settlement.pending) continue;

                int radius = ResidentPopulationCatalog.settlementRadius(settlementId);
                double centerDistance = player.squaredDistanceTo(settlement.x + 0.5, player.getY(), settlement.z + 0.5);
                double activationRadius = radius + RESIDENT_RADIUS;
                if (centerDistance > activationRadius * activationRadius) continue;

                Box localArea = player.getBoundingBox().expand(RESIDENT_RADIUS, 24.0, RESIDENT_RADIUS);
                int activeNearby = world.getEntitiesByType(VerdenWorldMod.RESIDENT, localArea,
                        VerdenResidentEntity::isAlive).size();
                int cap = SettlementDemographics.activeNpcCap(settlement.kind);
                if (activeNearby >= cap) continue;

                List<Entry> candidates = ResidentPopulationCatalog.nearbyInSettlement(
                        settlementId, player.getX() - settlement.x, player.getZ() - settlement.z,
                        RESIDENT_RADIUS, SPAWN_BATCH_PER_PLAYER * 3);
                int spawnedThisPass = 0;
                for (Entry entry : candidates) {
                    if (spawnedThisPass >= SPAWN_BATCH_PER_PLAYER || activeNearby >= cap) break;
                    String residentId = entry.profile().id();
                    if (state.populationResidentSpawned(residentId)) continue;

                    int x = settlement.x + entry.offsetX();
                    int z = settlement.z + entry.offsetZ();
                    if (world.getChunkManager().getWorldChunk(x >> 4, z >> 4, false) == null) continue;
                    int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
                    if (y <= world.getBottomY()) continue;
                    BlockPos feet = new BlockPos(x, y, z);
                    if (!world.getBlockState(feet).isAir() || !world.getBlockState(feet.down()).isSolidBlock(world, feet.down())) continue;

                    VerdenResidentEntity resident = VerdenWorldMod.RESIDENT.create(world);
                    if (resident == null) continue;
                    resident.assignProfile(entry.profile());
                    resident.refreshPositionAndAngles(x + 0.5, y, z + 0.5,
                            (float) ((residentId.hashCode() & 0xFFFF) % 360), 0.0F);
                    if (world.spawnEntity(resident)) {
                        state.markPopulationResidentSpawned(residentId);
                        spawnedThisPass++;
                        activeNearby++;
                    }
                }
            }
        }
    }
    /** Encontra um ponto de apoio seguro em um chunk que já esteja carregado. */
    public static BlockPos findSafeStandPosition(ServerWorld world, int x, int z) {
        if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) return null;
        int terrainSurface = VerdenWorldMod.terrain().sample(x, z).surface;
        int maxY = Math.min(world.getTopY() - 2, terrainSurface + 6);
        for (int y = terrainSurface + 1; y <= maxY; y++) {
            BlockPos feet = new BlockPos(x, y, z);
            BlockPos head = feet.up();
            var feetState = world.getBlockState(feet);
            var headState = world.getBlockState(head);
            if (!(feetState.isAir() || feetState.isReplaceable())
                    || !(headState.isAir() || headState.isReplaceable())) continue;
            if (!isSafeResidentGround(world, feet.down())) continue;
            if (!world.getFluidState(feet).isEmpty() || !world.getFluidState(head).isEmpty()) continue;
            return feet;
        }
        return null;
    }

    public static boolean isSafeResidentGround(ServerWorld world, BlockPos floor) {
        var state = world.getBlockState(floor);
        return state.isSolidBlock(world, floor) && !state.isOf(Blocks.CACTUS)
                && !state.isOf(Blocks.MAGMA_BLOCK) && !state.isOf(Blocks.CAMPFIRE)
                && !state.isOf(Blocks.SOUL_CAMPFIRE) && !state.isOf(Blocks.FIRE)
                && !state.isOf(Blocks.SOUL_FIRE) && !state.isOf(Blocks.WITHER_ROSE);
    }

}
