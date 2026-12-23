package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Seleciona o próximo destino real de um veículo a partir da rede cadastrada.
 * A viagem de longa distância é simulada por prazo; a entidade física só percorre
 * trechos locais em chunks já carregados.
 */
public final class TransportItinerary {
    public record Itinerary(String origin, String destination, String nextStop,
                            RegionalTradeNetwork.Mode firstMode, List<SettlementRoutePlanner.Leg> legs,
                            double distance, double travelCost, long travelDays) {
        public Itinerary { legs = List.copyOf(legs); }
    }

    private TransportItinerary() { }

    public static Itinerary plan(String origin, TransportCatalog.Kind kind,
                                 Map<String, SettlementRoutePlanner.Position> positions) {
        if (origin == null || origin.isBlank() || kind == null || positions == null
                || !positions.containsKey(origin)) {
            throw new IllegalArgumentException("origem, veículo e coordenadas são obrigatórios");
        }
        List<RegionalTradeNetwork.Mode> allowed = switch (kind) {
            case MOUNT, CARGO_CART, CARRIAGE -> List.of(RegionalTradeNetwork.Mode.ROAD);
            case SMALL_SAILBOAT -> List.of(RegionalTradeNetwork.Mode.RIVER, RegionalTradeNetwork.Mode.SEA);
            case MERCHANT_SHIP -> List.of(RegionalTradeNetwork.Mode.SEA);
        };

        List<Itinerary> candidates = new ArrayList<>();
        for (String destination : positions.keySet()) {
            if (origin.equals(destination)) continue;
            SettlementRoutePlanner.Plan route = SettlementRoutePlanner.plan(origin, destination, positions);
            if (!route.isReachable() || route.legs().isEmpty()
                    || route.legs().stream().anyMatch(leg -> !allowed.contains(leg.mode()))) continue;
            RegionalTradeNetwork.Mode mode = route.legs().get(0).mode();
            long days = Math.max(1L, (long) Math.ceil(route.travelCost() / 60000.0));
            candidates.add(new Itinerary(origin, destination, route.nextSettlement(), mode,
                    route.legs(), route.distance(), route.travelCost(), days));
        }
        return candidates.stream()
                .min(Comparator.comparingDouble(Itinerary::travelCost)
                        .thenComparing(Itinerary::destination))
                .orElse(null);
    }
}
