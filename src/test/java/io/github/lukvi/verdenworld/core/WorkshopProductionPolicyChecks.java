package io.github.lukvi.verdenworld.core;

public final class WorkshopProductionPolicyChecks {
    public static void main(String[] args) {
        var bakery = WorkshopProductionPolicy.recipe("amalia", "minecraft:smoker");
        require(bakery != null && bakery.inputCount() == 3
                && "minecraft:bread".equals(bakery.outputItemId()), "bakery recipe");

        var farm = WorkshopProductionPolicy.recipe("tomas", "minecraft:composter");
        require(farm != null && farm.inputCount() == 4
                && "minecraft:bone_meal".equals(farm.outputItemId()), "farmer compost byproduct");

        var carpenter = WorkshopProductionPolicy.recipe("ivo", "minecraft:crafting_table");
        require(carpenter != null && carpenter.outputCount() == 4
                && "minecraft:oak_planks".equals(carpenter.outputItemId()), "carpenter recipe");

        require(WorkshopProductionPolicy.recipe("unknown", "minecraft:crafting_table") == null,
                "unknown profession must not produce");
        require(WorkshopProductionPolicy.recipe("ivo", "minecraft:furnace") == null,
                "wrong workstation must not produce");
        require(WorkshopProductionPolicy.recipe(null, "minecraft:furnace") == null,
                "null profile must be safe");
        System.out.println("WorkshopProductionPolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
