package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.RegionalProduction;
import io.github.lukvi.verdenworld.core.CommunityEventCalendar;
import io.github.lukvi.verdenworld.core.TransportManifest;
import io.github.lukvi.verdenworld.core.RegionalTradeNetwork;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.SettlementRoutePlanner;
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

        int delivered = state.deliverArrivals(day);
        Map<String, SettlementRoutePlanner.Position> positions = new HashMap<>();
        for (Location location : VerdenWorldMod.terrain().locations) {
            positions.put(location.id, new SettlementRoutePlanner.Position(location.x, location.z));
        }

        int dispatched = 0;
        int planned = 0;
        for (RegionalTradeNetwork.Shipment shipment
                : RegionalTradeNetwork.planDailyShipments(state.snapshotAll())) {
            TransportManifest manifest = TransportManifest.load(shipment,
                    state.stock(shipment.from(), shipment.itemId()));
            if (manifest.isEmpty()) continue;
            SettlementRoutePlanner.Plan route = SettlementRoutePlanner.plan(
                    manifest.from(), manifest.to(), positions);
            if (!route.isReachable()) continue;
            // Um dia simulado representa até 60 km de deslocamento ponderado.
            // A remessa sai do estoque agora e só entra no destino após a viagem.
            long travelDays = Math.max(1L, (long) Math.ceil(route.travelCost() / 60000.0));
            int quantity = state.scheduleTransfer(manifest.from(), manifest.to(), manifest.itemId(),
                    manifest.quantity(), day + travelDays);
            if (quantity > 0) { dispatched += quantity; planned++; }
        }
        VerdenWorldMod.LOG.debug("Logística regional: {} entregues, {} unidades despachadas em {} viagens; {} em trânsito (dia {})",
                delivered, dispatched, planned, state.pendingShipmentCount(), day);
    }
}
