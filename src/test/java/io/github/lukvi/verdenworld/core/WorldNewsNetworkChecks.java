package io.github.lukvi.verdenworld.core;

import io.github.lukvi.verdenworld.event.WorldNewsNetwork;
import java.util.List;

/** Verifica prazos e tipos de transporte da rede de notícias. */
public final class WorldNewsNetworkChecks {
    public static void main(String[] args) {
        List<Location> locations = List.of(
                new Location("north", "North", "capital", "North", 0, 0, 0, 0, "CANON", false),
                new Location("south", "South", "vila", "South", 70_000, 0, 0, 0, "CANON", false),
                new Location("island_port", "Island Port", "ilha-porto", "Island", 0, 70_000, 0, 0, "CANON", false)
        );
        WorldEvent event = new WorldEvent("market_notice", "Mercado aberto", "Aviso de teste",
                "north", WorldEvent.Category.TRADE, WorldEvent.Origin.GAMEPLAY_ADAPTATION,
                "teste", 20, 3);
        List<WorldNewsDelivery> deliveries = WorldNewsNetwork.dispatch(event, locations, 5);
        check(deliveries.size() == 2, "cada outra região recebe uma rota");
        WorldNewsDelivery south = deliveries.stream().filter(d -> d.regionId().equals("south")).findFirst().orElseThrow();
        check(south.arrivalDay() == 7, "70 km a 35 km/dia levam dois dias");
        check(south.carrier().equals("caravana mercante"), "rota terrestre usa caravana");
        WorldNewsDelivery island = deliveries.stream().filter(d -> d.regionId().equals("island")).findFirst().orElseThrow();
        check(island.carrier().equals("navio mercante"), "região portuária usa navio mercante");
        check(WorldNewsNetwork.dispatch(event, locations, 0).isEmpty() == false, "partida válida produz entregas");
        System.out.println("WorldNewsNetworkChecks: OK");
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
