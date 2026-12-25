package io.github.lukvi.verdenworld.core;

import io.github.lukvi.verdenworld.event.WorldNewsNetwork;
import java.util.List;

/** Verifica prazos e tipos de transporte da rede de notícias. */
public final class WorldNewsNetworkChecks {
    public static void main(String[] args) {
        List<Location> locations = List.of(
                new Location("north", "North", "capital-porto", "North", 0, 0, 0, 0, "CANON", false),
                new Location("south", "South", "vila", "South", 70_000, 0, 0, 0, "CANON", false),
                new Location("island_port", "Island Port", "ILHA-PORTO", " Island ", 0, 70_000, 0, 0, "CANON", false),
                // Localidades pendentes não devem distorcer distâncias nem rotas ativas.
                new Location("planned_north", "Planned North", "vila", "North", 1_000_000, 1_000_000, 0, 0, "CANON", true)
        );
        WorldEvent event = new WorldEvent("market_notice", "Mercado aberto", "Aviso de teste",
                " NORTH ", WorldEvent.Category.TRADE, WorldEvent.Origin.GAMEPLAY_ADAPTATION,
                "teste", 20, 3);
        check(WorldNewsNetwork.departureDay(5, 12) == 12,
                "notícias de evento futuro só partem quando ele começa");
        check(WorldNewsNetwork.departureDay(12, 5) == 12,
                "evento já iniciado pode ser noticiado imediatamente");
        boolean invalidPublicationRejected = false;
        try {
            WorldNewsNetwork.departureDay(0, 1);
        } catch (IllegalArgumentException expected) {
            invalidPublicationRejected = true;
        }
        check(invalidPublicationRejected, "dia de publicação inválido é rejeitado");

        check(WorldNewsNetwork.arrivalDay(Long.MAX_VALUE - 2, 8) == Long.MAX_VALUE,
                "prazo de notícia satura sem overflow");
        check(WorldNewsNetwork.arrivalDay(5, 0) == 6,
                "prazo inválido mantém ao menos um dia de viagem");
        boolean invalidDepartureRejected = false;
        try {
            WorldNewsNetwork.arrivalDay(0, 1);
        } catch (IllegalArgumentException expected) {
            invalidDepartureRejected = true;
        }
        check(invalidDepartureRejected, "dia de partida inválido é rejeitado");

        List<WorldNewsDelivery> deliveries = WorldNewsNetwork.dispatch(event, locations, 5);
        check(deliveries.size() == 2, "cada outra região recebe uma rota");
        WorldNewsDelivery south = deliveries.stream().filter(d -> d.regionId().equals("south")).findFirst().orElseThrow();
        check(south.arrivalDay() == 22,
                "a notícia só parte no início do evento e percorre dois dias de viagem");
        check(south.arrivalDay() >= event.startDay(),
                "nenhuma notícia pode chegar antes do acontecimento começar");
        check(south.carrier().equals("caravana mercante"), "rota terrestre usa caravana");
        WorldNewsDelivery island = deliveries.stream().filter(d -> d.regionId().equals("island")).findFirst().orElseThrow();
        check(island.arrivalDay() == 22, "rota marítima respeita o início do evento");
        check(island.carrier().equals("navio mercante"), "ligação entre duas regiões portuárias usa navio mercante");
        System.out.println("WorldNewsNetworkChecks: OK");
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
