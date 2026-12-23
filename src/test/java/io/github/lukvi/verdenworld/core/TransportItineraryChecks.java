package io.github.lukvi.verdenworld.core;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Verifica destinos físicos usando apenas as localidades e ligações oficiais. */
public final class TransportItineraryChecks {
    public static void main(String[] args) throws Exception {
        VerdenTerrain terrain = VerdenTerrain.loadFromDir(Path.of("src/main/resources/verden_world/maps"));
        Map<String, SettlementRoutePlanner.Position> positions = new HashMap<>();
        for (Location location : terrain.locations) {
            positions.put(location.id, new SettlementRoutePlanner.Position(location.x, location.z));
        }

        TransportItinerary.Itinerary road = TransportItinerary.plan("flerin", TransportCatalog.Kind.CARGO_CART, positions);
        check(road != null && road.firstMode() == RegionalTradeNetwork.Mode.ROAD,
                "carroça deve escolher uma saída terrestre");
        check(road.origin().equals("flerin") && !road.destination().equals("flerin"),
                "destino terrestre distinto da origem");
        check(road.nextStop().equals(road.legs().get(0).to()),
                "próxima parada deve ser o primeiro trecho da rota");
        check(road.travelDays() >= 1, "viagem deve ter duração positiva");
        check(road.legs().stream().allMatch(leg -> leg.mode() == RegionalTradeNetwork.Mode.ROAD),
                "carroça não pode receber trecho marítimo ou fluvial");

        TransportItinerary.Itinerary sea = TransportItinerary.plan("flerin", TransportCatalog.Kind.MERCHANT_SHIP, positions);
        check(sea != null && sea.firstMode() == RegionalTradeNetwork.Mode.SEA,
                "navio mercante deve escolher saída marítima");
        check(sea.legs().stream().allMatch(leg -> leg.mode() == RegionalTradeNetwork.Mode.SEA),
                "navio mercante deve permanecer em trechos marítimos");
        check(sea.legs().get(0).to().equals("okse") || sea.legs().get(0).to().equals("porto_jord"),
                "navio deve iniciar por uma ligação marítima direta de Flerin");

        TransportItinerary.Itinerary sail = TransportItinerary.plan("flerin", TransportCatalog.Kind.SMALL_SAILBOAT, positions);
        check(sail != null && sail.legs().stream().allMatch(leg ->
                        leg.mode() == RegionalTradeNetwork.Mode.RIVER || leg.mode() == RegionalTradeNetwork.Mode.SEA),
                "barco pequeno deve permanecer em trechos fluviais ou marítimos");

        TransportItinerary.Itinerary mount = TransportItinerary.plan("flerin", TransportCatalog.Kind.MOUNT, positions);
        check(mount != null && mount.firstMode() == RegionalTradeNetwork.Mode.ROAD,
                "montaria deve escolher estrada");
        check(mount.legs().stream().allMatch(leg -> leg.mode() == RegionalTradeNetwork.Mode.ROAD),
                "montaria não pode receber trecho marítimo ou fluvial");
        boolean invalidOriginRejected = false;
        try {
            TransportItinerary.plan("localidade_inexistente", TransportCatalog.Kind.MOUNT, positions);
        } catch (IllegalArgumentException expected) {
            invalidOriginRejected = true;
        }
        check(invalidOriginRejected, "origem ausente deve ser recusada antes da rota");
        System.out.println("TransportItineraryChecks: OK");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
