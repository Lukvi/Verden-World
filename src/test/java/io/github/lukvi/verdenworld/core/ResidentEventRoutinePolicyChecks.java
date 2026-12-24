package io.github.lukvi.verdenworld.core;

import java.util.List;

/** Verifica a prioridade determinística dos acontecimentos nas rotinas dos moradores. */
public final class ResidentEventRoutinePolicyChecks {
    private static WorldEvent event(String id, WorldEvent.Category category, long start, int duration) {
        return new WorldEvent(id, id, "Descrição de teste", "flerin", category,
                WorldEvent.Origin.GAMEPLAY_ADAPTATION, "", start, duration);
    }

    public static void main(String[] args) {
        WorldEvent olderWeather = event("weather_old", WorldEvent.Category.WEATHER, 10, 5);
        WorldEvent newerTrade = event("trade_new", WorldEvent.Category.TRADE, 12, 3);
        WorldEvent newerNotice = event("notice_new", WorldEvent.Category.WORLD_NOTICE, 13, 2);
        WorldEvent newestWeather = event("weather_new", WorldEvent.Category.WEATHER, 14, 2);
        WorldEvent sameDayTrade = event("z_market", WorldEvent.Category.TRADE, 14, 2);
        WorldEvent sameDayWeather = event("a_weather", WorldEvent.Category.WEATHER, 14, 2);
        WorldEvent sameDayTrade = event("same_day_trade", WorldEvent.Category.TRADE, 16, 2);
        WorldEvent sameDayWeather = event("same_day_weather", WorldEvent.Category.WEATHER, 16, 2);

        require("square".equals(ResidentEventRoutinePolicy.destination(
                List.of(olderWeather, newerTrade), 13, false)),
                "evento comercial mais recente prevalece sobre clima antigo");
        require("home".equals(ResidentEventRoutinePolicy.destination(
                List.of(newerTrade, newestWeather), 14, false)),
                "evento climático mais recente leva moradores para casa");
        require("home".equals(ResidentEventRoutinePolicy.destination(
                List.of(sameDayTrade, sameDayWeather), 14, false))
                && "home".equals(ResidentEventRoutinePolicy.destination(
                List.of(sameDayWeather, sameDayTrade), 14, false)),
                "clima adverso prevalece sobre comércio no mesmo dia, independentemente da ordem e dos IDs");
        require("home".equals(ResidentEventRoutinePolicy.destination(
                List.of(sameDayTrade, sameDayWeather), 16, false)),
                "clima prevalece sobre comércio quando começam no mesmo dia");
        require("home".equals(ResidentEventRoutinePolicy.destination(
                java.util.Arrays.asList(newerTrade, null), 13, false)) == false,
                "evento nulo é ignorado sem quebrar a rotina");
        require("home".equals(ResidentEventRoutinePolicy.destination(
                List.of(newerTrade), 13, true)),
                "chuva ou tempestade real mantém moradores em casa");
        require("square".equals(ResidentEventRoutinePolicy.destination(
                List.of(newerNotice, newerTrade), 13, false)),
                "aviso sem efeito de rotina não apaga evento econômico");
        require(ResidentEventRoutinePolicy.destination(
                List.of(newerTrade), 15, false) == null,
                "evento encerrado não altera a rotina");
        require(ResidentEventRoutinePolicy.destination(List.of(), 13, false) == null,
                "sem evento a agenda diária permanece soberana");
        System.out.println("ResidentEventRoutinePolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
