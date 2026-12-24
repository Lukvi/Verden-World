package io.github.lukvi.verdenworld.core;

import java.util.List;

public final class TravelerEventDialoguePolicyChecks {
    public static void main(String[] args) {
        WorldEvent activeTravel = event("caravan", "Caravana regional", WorldEvent.Category.TRAVEL, 8, 3);
        WorldEvent futureTravel = event("future_route", "Rota futura", WorldEvent.Category.TRAVEL, 12, 2);
        WorldEvent finishedTravel = event("old_route", "Rota encerrada", WorldEvent.Category.TRAVEL, 2, 2);
        WorldEvent activeTrade = event("market", "Feira regional", WorldEvent.Category.TRADE, 8, 3);

        require(("Ouvi dizer que há movimentação nas estradas por causa de "
                + "Caravana regional.").equals(
                TravelerEventDialoguePolicy.travelHint(
                        List.of(activeTravel, futureTravel, finishedTravel, activeTrade), 9)),
                "somente eventos de viagem ativos geram a dica");
        require(TravelerEventDialoguePolicy.activeTravelEvent(
                List.of(activeTravel, futureTravel, finishedTravel, activeTrade), 9) == activeTravel,
                "a política retorna o mesmo evento selecionado para evitar rumores duplicados");
        require(TravelerEventDialoguePolicy.travelHint(
                List.of(futureTravel, finishedTravel, activeTrade), 9) == null,
                "eventos futuros, encerrados ou de comércio não geram dica");
        require(TravelerEventDialoguePolicy.travelHint(
                java.util.Arrays.asList(activeTravel, null), 9) != null,
                "evento nulo é ignorado");
        require(TravelerEventDialoguePolicy.travelHint(List.of(activeTravel), 11) == null,
                "a dica termina junto com o evento");
        System.out.println("TravelerEventDialoguePolicyChecks: OK");
    }

    private static WorldEvent event(String id, String title, WorldEvent.Category category,
                                    long start, int duration) {
        return new WorldEvent(id, title, "Adaptação de gameplay para teste.", "flerin",
                category, WorldEvent.Origin.GAMEPLAY_ADAPTATION, "", start, duration);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
