package io.github.lukvi.verdenworld.core;

import java.util.List;

/** Verifica a simulação diária de produção, consumo e eventos regionais. */
public final class RegionalEconomyPolicyChecks {
    public static void main(String[] args) {
        check(RegionalEconomyPolicy.supportedGoods().size() == 15, "economy covers all market goods");
        check(RegionalEconomyPolicy.dailyNetChange("minecraft:wheat", 1, List.of(), 1) == 3, "wheat surplus");
        check(RegionalEconomyPolicy.dailyNetChange("minecraft:bread", 1, List.of(), 1) == -1, "bread consumption");
        check(RegionalEconomyPolicy.dailyNetChange("minecraft:wheat", 2, List.of(), 1) == 6, "settlement scaling");
        check(RegionalEconomyPolicy.dailyNetChange("minecraft:wheat", 99, List.of(), 1) == 12, "bounded scaling");
        check(RegionalEconomyPolicy.dailyNetChange("minecraft:wheat", 1,
                List.of(event(WorldEvent.Category.WEATHER)), 1) == -1, "weather reduces crops");
        check(RegionalEconomyPolicy.dailyNetChange("minecraft:bread", 1,
                List.of(event(WorldEvent.Category.COMMUNITY)), 1) == -5, "community increases food demand");
        check(RegionalEconomyPolicy.dailyNetChange("verden_world:wooden_crate", 1,
                List.of(event(WorldEvent.Category.TRADE)), 1) == 5, "trade increases cargo supply");
        check(RegionalEconomyPolicy.dailyNetChange("verden_world:tavern_stool", 1, List.of(), 1) == 1,
                "carpentry creates a small daily stool surplus");
        check(RegionalEconomyPolicy.dailyNetChange("verden_world:tavern_table", 1,
                List.of(event(WorldEvent.Category.TRADE)), 1) == 2,
                "trade events increase the supply of custom tables");
        check(RegionalEconomyPolicy.dailyNetChange("minecraft:torch", 1,
                List.of(event(WorldEvent.Category.DISCOVERY)), 1) == -5, "exploration consumes torches");
        check(RegionalEconomyPolicy.dailyNetChange("minecraft:torch", 1,
                List.of(event(WorldEvent.Category.TRAVEL)), 1) == 0, "unrelated event has no effect");
        check(RegionalEconomyPolicy.dailyNetChange("unknown:item", 1, List.of(), 1) == 0, "unknown good ignored");
        check(RegionalEconomyPolicy.dailyNetChange("minecraft:wheat", 0, List.of(), 1) == 0, "empty region has no flow");
        check(RegionalEconomyPolicy.dailyNetChange("minecraft:bread", 4,
                List.of(event(WorldEvent.Category.COMMUNITY), event(WorldEvent.Category.TRAVEL)), 1) >= -24,
                "daily flows are bounded");
        System.out.println("RegionalEconomyPolicyChecks: OK");
    }
    private static WorldEvent event(WorldEvent.Category category) {
        return new WorldEvent("economy_" + category.name().toLowerCase(), "Teste", "Evento de teste",
                "flerin", category, WorldEvent.Origin.GAMEPLAY_ADAPTATION, "teste", 1, 1);
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
