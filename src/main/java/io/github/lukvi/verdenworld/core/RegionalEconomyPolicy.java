package io.github.lukvi.verdenworld.core;

import java.util.List;

/** Simulação de produção e consumo por assentamento; não é dado econômico canônico. */
public final class RegionalEconomyPolicy {
    private record Flow(String itemId, int production, int consumption) { }
    private static final List<Flow> FLOWS = List.of(
            new Flow("minecraft:wheat", 6, 3),
            new Flow("minecraft:bread", 3, 4),
            new Flow("minecraft:oak_log", 3, 1),
            new Flow("minecraft:cod", 2, 2),
            new Flow("verden_world:travel_stew", 2, 3),
            new Flow("minecraft:carrot", 4, 2),
            new Flow("minecraft:cooked_chicken", 2, 2),
            new Flow("minecraft:leather", 1, 1),
            new Flow("verden_world:wooden_crate", 2, 1),
            new Flow("verden_world:tavern_stool", 2, 1),
            new Flow("verden_world:tavern_table", 1, 1),
            new Flow("minecraft:bone_meal", 2, 1),
            new Flow("minecraft:oak_planks", 3, 1),
            new Flow("minecraft:baked_potato", 3, 2),
            new Flow("minecraft:torch", 1, 1)
    );

    private RegionalEconomyPolicy() { }

    public static int dailyNetChange(String itemId, int settlementCount,
                                     List<WorldEvent> activeEvents, long day) {
        if (itemId == null || day < 1 || settlementCount <= 0) return 0;
        Flow flow = FLOWS.stream().filter(candidate -> candidate.itemId().equals(itemId))
                .findFirst().orElse(null);
        if (flow == null) return 0;
        int scale = Math.min(4, settlementCount);
        int delta = (flow.production() - flow.consumption()) * scale;
        boolean trade = false, community = false, weather = false, travel = false, discovery = false;
        if (activeEvents != null) for (WorldEvent event : activeEvents) {
            if (event == null || !event.includesDay(day)) continue;
            switch (event.category()) {
                case TRADE -> trade = true;
                case COMMUNITY -> community = true;
                case WEATHER -> weather = true;
                case TRAVEL -> travel = true;
                case DISCOVERY -> discovery = true;
                default -> { }
            }
        }
        if (trade) {
            if (itemId.equals("verden_world:wooden_crate")) delta += 4;
            if (itemId.equals("verden_world:tavern_stool") || itemId.equals("verden_world:tavern_table")) delta += 2;
            if (itemId.equals("minecraft:oak_planks")) delta += 3;
            if (itemId.equals("minecraft:oak_log")) delta += 2;
        }
        if (community) {
            if (itemId.equals("minecraft:bread")) delta -= 4;
            if (itemId.equals("verden_world:travel_stew")) delta -= 3;
            if (itemId.equals("minecraft:carrot")) delta -= 2;
            if (itemId.equals("minecraft:cooked_chicken")) delta -= 2;
        }
        if (weather) {
            if (itemId.equals("minecraft:wheat")) delta -= 4;
            if (itemId.equals("minecraft:carrot")) delta -= 3;
            if (itemId.equals("minecraft:cod")) delta -= 3;
            if (itemId.equals("minecraft:baked_potato")) delta -= 2;
        }
        if (travel) {
            if (itemId.equals("minecraft:bread")) delta -= 2;
            if (itemId.equals("verden_world:travel_stew")) delta -= 2;
            if (itemId.equals("minecraft:cod")) delta -= 1;
        }
        if (discovery) {
            if (itemId.equals("minecraft:torch")) delta -= 5;
            if (itemId.equals("verden_world:wooden_crate")) delta -= 1;
        }
        return Math.max(-24, Math.min(24, delta));
    }

    public static List<String> supportedGoods() {
        return FLOWS.stream().map(Flow::itemId).toList();
    }
}
