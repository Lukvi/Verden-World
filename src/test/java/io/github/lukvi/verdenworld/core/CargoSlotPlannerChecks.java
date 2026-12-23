package io.github.lukvi.verdenworld.core;

import java.util.List;
import java.util.Map;

public final class CargoSlotPlannerChecks {
    public static void main(String[] args) {
        preservesOccupiedSlots();
        respectsStockAndStackLimit();
        skipsInvalidAndDuplicateEntries();
        stopsAtInventoryCapacity();
        System.out.println("CargoSlotPlannerChecks: OK");
    }

    private static void preservesOccupiedSlots() {
        boolean[] occupied = {true, false, true, false};
        var plan = CargoSlotPlanner.plan(List.of("minecraft:bread", "minecraft:carrot"),
                Map.of("minecraft:bread", 12, "minecraft:carrot", 8), occupied, 16);
        check(plan.size() == 2, "two free slots should receive cargo");
        check(plan.get(0).slot() == 1 && plan.get(1).slot() == 3,
                "planner must skip slots already occupied by the player");
        check(occupied[0] && occupied[2], "occupied slots must remain reserved");
    }

    private static void respectsStockAndStackLimit() {
        var plan = CargoSlotPlanner.plan(List.of("a", "b"),
                Map.of("a", 64, "b", 3), new boolean[3], 16);
        check(plan.get(0).quantity() == 16, "a stack must not exceed the configured cap");
        check(plan.get(1).quantity() == 3, "cargo must not exceed available stock");
    }

    private static void skipsInvalidAndDuplicateEntries() {
        var plan = CargoSlotPlanner.plan(java.util.Arrays.asList("a", "", null, "a", "b"),
                Map.of("a", 4, "b", 5), new boolean[3], 16);
        check(plan.size() == 2, "blank, null and duplicate item ids must be ignored");
    }

    private static void stopsAtInventoryCapacity() {
        var plan = CargoSlotPlanner.plan(List.of("a", "b", "c"),
                Map.of("a", 1, "b", 1, "c", 1), new boolean[]{true, false}, 16);
        check(plan.size() == 1 && plan.get(0).slot() == 1,
                "planner must stop when no free inventory slots remain");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
