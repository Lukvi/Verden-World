package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.RegionalProduction;
import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog;
import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog.Entry;
import io.github.lukvi.verdenworld.player.RegionalEconomyState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simula a economia dos assentamentos a partir da população virtual, sem exigir
 * que milhares de entidades estejam carregadas. A produção é persistida por região.
 */
public final class RegionalEconomyService {
    private RegionalEconomyService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(RegionalEconomyService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)
                || world.getTime() % 24000L != 0L) return;

        long day = Math.max(1L, world.getTime() / 24000L + 1L);
        RegionalEconomyState state = RegionalEconomyState.get(world);
        if (!state.beginDay(day)) return;

        List<Entry> residents = ResidentPopulationCatalog.entries();
        for (String settlement : ResidentPopulationCatalog.activeSettlementIds()) {
            Map<String, Integer> occupations = new HashMap<>();
            for (Entry resident : residents) {
                if (!settlement.equals(resident.settlementId())) continue;
                occupations.merge(resident.profile().occupation(), 1, Integer::sum);
            }
            int population = ResidentPopulationCatalog.populationForSettlement(settlement);
            RegionalProduction.dailyNet(population, occupations)
                    .forEach((item, delta) -> state.apply(settlement, item, delta));
        }
        VerdenWorldMod.LOG.debug("Economia regional simulada para {} assentamentos no dia {}",
                ResidentPopulationCatalog.activeSettlementIds().size(), day);
    }
}
