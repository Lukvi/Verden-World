package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.RegionalProduction;
import io.github.lukvi.verdenworld.core.CommunityEventCalendar;
import io.github.lukvi.verdenworld.core.TransportManifest;
import io.github.lukvi.verdenworld.core.RegionalTradeNetwork;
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
 * Simula produção, consumo e comércio diário dos assentamentos a partir da população virtual.
 * Não exige que milhares de entidades estejam carregadas.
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
            int marketDemand = CommunityEventCalendar.marketDemandMultiplierPercent(settlement, day - 1L);
            RegionalProduction.dailyNet(population, occupations, marketDemand)
                    .forEach((item, delta) -> state.apply(settlement, item, delta));
        }

        int shipments = 0;
        for (RegionalTradeNetwork.Shipment shipment
                : RegionalTradeNetwork.planDailyShipments(state.snapshotAll())) {
            TransportManifest manifest = TransportManifest.load(shipment,
                    state.stock(shipment.from(), shipment.itemId()));
            if (manifest.isEmpty()) continue;
            shipments += state.transfer(manifest.from(), manifest.to(), manifest.itemId(), manifest.quantity());
        }
        VerdenWorldMod.LOG.debug("Economia regional: {} assentamentos, {} unidades transportadas no dia {}",
                ResidentPopulationCatalog.activeSettlementIds().size(), shipments, day);
    }
}
