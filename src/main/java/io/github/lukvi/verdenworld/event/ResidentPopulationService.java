package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog;
import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog.Entry;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.world.Heightmap;

import java.util.List;
import java.util.Set;

/**
 * Materializa a população de uma localidade quando um jogador se aproxima.
 * A população distante permanece no catálogo e não exige entidades/ticks carregados.
 */
public final class ResidentPopulationService {
    private static final Set<String> SETTLEMENTS = Set.of(
            "jord", "nagdaar", "flerin", "veroogh", "montainezz",
            "geerd", "hejury", "okse", "rodi", "hjam"
    );
    private static final double ACTIVATION_DISTANCE_SQUARED = 112.0 * 112.0;

    private ResidentPopulationService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(ResidentPopulationService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 100L != 0L) return;
        if (!(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        PlayerProgressState state = PlayerProgressState.get(world);
        for (ServerPlayerEntity player : world.getPlayers()) {
            for (String settlementId : SETTLEMENTS) {
                if (state.populationSettlementSpawned(settlementId)) continue;
                Location settlement = VerdenWorldMod.terrain().byId.get(settlementId);
                if (settlement == null || settlement.pending) continue;
                if (player.squaredDistanceTo(settlement.x + 0.5, player.getY(), settlement.z + 0.5)
                        > ACTIVATION_DISTANCE_SQUARED) continue;
                if (spawnSettlement(world, settlement)) {
                    state.markPopulationSettlementSpawned(settlementId);
                    VerdenWorldMod.LOG.info("População de {} materializada: {} habitantes.",
                            settlement.name, ResidentPopulationCatalog.inSettlement(settlementId).size());
                }
            }
        }
    }

    private static boolean spawnSettlement(ServerWorld world, Location settlement) {
        List<Entry> entries = ResidentPopulationCatalog.inSettlement(settlement.id);
        if (entries.isEmpty()) return true;
        Box area = new Box(settlement.x - 48, world.getBottomY(), settlement.z - 48,
                settlement.x + 48, world.getTopY(), settlement.z + 48);

        // Não iniciar parcialmente: todos os chunks de destino precisam já estar carregados.
        for (Entry entry : entries) {
            int x = settlement.x + entry.offsetX();
            int z = settlement.z + entry.offsetZ();
            if (world.getChunkManager().getWorldChunk(x >> 4, z >> 4, false) == null) return false;
        }

        boolean allReady = true;
        for (Entry entry : entries) {
            if (!world.getEntitiesByType(VerdenWorldMod.RESIDENT, area,
                    resident -> resident.getProfileId().equals(entry.profile().id())).isEmpty()) continue;
            int x = settlement.x + entry.offsetX();
            int z = settlement.z + entry.offsetZ();
            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (y <= world.getBottomY() || !world.getBlockState(new net.minecraft.util.math.BlockPos(x, y, z)).isAir()) {
                allReady = false;
                continue;
            }
            VerdenResidentEntity resident = VerdenWorldMod.RESIDENT.create(world);
            if (resident == null) {
                allReady = false;
                continue;
            }
            resident.assignProfile(entry.profile());
            resident.refreshPositionAndAngles(x + 0.5, y, z + 0.5,
                    (float) ((entry.profile().id().hashCode() & 0xFFFF) % 360), 0.0F);
            if (!world.spawnEntity(resident)) allReady = false;
        }
        return allReady;
    }
}
