package io.github.lukvi.verdenworld.core;

public final class WorkshopProductionPolicyChecks {
    public static void main(String[] args) {
        var bakery = WorkshopProductionPolicy.recipe("amalia", "minecraft:smoker");
        require(bakery != null && bakery.inputCount() == 3
                && "minecraft:bread".equals(bakery.outputItemId()), "bakery recipe");

        var farm = WorkshopProductionPolicy.recipe("tomas", "minecraft:composter");
        require(farm != null && farm.inputCount() == 4
                && "minecraft:bone_meal".equals(farm.outputItemId()), "farmer compost byproduct");

        var compostRecipes = WorkshopProductionPolicy.recipes("tomas", "minecraft:composter");
        require(compostRecipes.size() == 2
                        && "minecraft:wheat_seeds".equals(compostRecipes.get(0).inputItemId())
                        && "minecraft:carrot".equals(compostRecipes.get(1).inputItemId())
                        && "minecraft:bone_meal".equals(compostRecipes.get(1).outputItemId()),
                "farmer can compost both seed surplus and carrot harvest");

        var cook = WorkshopProductionPolicy.recipe("tomas", "minecraft:smoker");
        require(cook != null && cook.inputCount() == 1
                && "minecraft:potato".equals(cook.inputItemId())
                && "minecraft:baked_potato".equals(cook.outputItemId()), "farmstead cooked potato recipe");

        var carpenter = WorkshopProductionPolicy.recipe("ivo", "minecraft:crafting_table");
        require(carpenter != null && carpenter.outputCount() == 4
                && "minecraft:oak_planks".equals(carpenter.outputItemId()), "carpenter lumber recipe");
        var carpenterStages = WorkshopProductionPolicy.recipes("ivo", "minecraft:crafting_table");
        require(carpenterStages.size() == 4, "carpenter has lumber, furniture and crate stages");
        var tableMaker = carpenterStages.get(1);
        require(tableMaker.inputCount() == 8
                && "minecraft:oak_planks".equals(tableMaker.inputItemId())
                && tableMaker.inputs().size() == 2
                && "minecraft:stick".equals(tableMaker.inputs().get(1).itemId())
                && tableMaker.inputs().get(1).count() == 4
                && "verden_world:tavern_table".equals(tableMaker.outputItemId()),
                "carpenter makes custom tavern tables from planks and sticks");
        var stoolMaker = carpenterStages.get(2);
        require(stoolMaker.inputCount() == 4
                && stoolMaker.inputs().size() == 2
                && "minecraft:stick".equals(stoolMaker.inputs().get(1).itemId())
                && stoolMaker.inputs().get(1).count() == 4
                && "verden_world:tavern_stool".equals(stoolMaker.outputItemId()),
                "carpenter makes custom stools from planks and sticks");
        var crateMaker = carpenterStages.get(3);
        require(crateMaker.inputCount() == 8
                && "minecraft:oak_planks".equals(crateMaker.inputItemId())
                && "verden_world:wooden_crate".equals(crateMaker.outputItemId())
                && crateMaker.outputCount() == 1, "carpenter crate supply-chain recipe");

        var tavernStew = WorkshopProductionPolicy.recipe("villaes_tavern_host", "minecraft:smoker");
        require(tavernStew != null
                        && "minecraft:cooked_beef".equals(tavernStew.inputItemId())
                        && "verden_world:travel_stew".equals(tavernStew.outputItemId())
                        && tavernStew.inputs().size() == 4,
                "Villaes tavern produces travel stew from four physical ingredients");
        require(tavernStew.inputs().get(1).itemId().equals("minecraft:bowl")
                        && tavernStew.inputs().get(2).itemId().equals("minecraft:carrot")
                        && tavernStew.inputs().get(3).itemId().equals("minecraft:potato"),
                "travel stew uses bowl, cooked beef, carrot and potato");
        require(WorkshopProductionPolicy.supportsWorkstation("villaes_tavern_host", "minecraft:smoker"),
                "tavern host has a valid cooking workstation");
        require(WorkshopProductionPolicy.minimumCooldownTicks("villaes_tavern_host") == 1800L,
                "tavern stew production cooldown");

        require(WorkshopProductionPolicy.recipe("unknown", "minecraft:crafting_table") == null,
                "unknown profession must not produce");
        require(WorkshopProductionPolicy.recipe("ivo", "minecraft:furnace") == null,
                "wrong workstation must not produce");
        require(WorkshopProductionPolicy.recipe("amalia", "minecraft:blast_furnace") == null,
                "a blast furnace is not a food workstation");
        require(WorkshopProductionPolicy.recipe("ivo", "minecraft:stonecutter") == null,
                "a stonecutter must not turn wood into planks");
        require(WorkshopProductionPolicy.recipe("ivo", "minecraft:loom") == null,
                "a loom must not turn wood into planks");
        require(WorkshopProductionPolicy.supportsWorkstation("amalia", "minecraft:furnace")
                        && WorkshopProductionPolicy.supportsWorkstation("amalia", "minecraft:smoker"),
                "routine resolver accepts only bakery workstations with recipes");
        require(!WorkshopProductionPolicy.supportsWorkstation("amalia", "minecraft:blast_furnace")
                        && !WorkshopProductionPolicy.supportsWorkstation("ivo", "minecraft:stonecutter")
                        && !WorkshopProductionPolicy.supportsWorkstation("ivo", "minecraft:loom"),
                "routine resolver rejects workstations that cannot produce for the profile");
        require(WorkshopProductionPolicy.minimumCooldownTicks("amalia") == 1200L,
                "bakery cooldown");
        require(WorkshopProductionPolicy.minimumCooldownTicks("tomas") == 1200L,
                "farmer cooldown");
        require(WorkshopProductionPolicy.minimumCooldownTicks("ivo") == 1200L,
                "carpenter cooldown");
        require(WorkshopProductionPolicy.minimumCooldownTicks("unknown") == Long.MAX_VALUE,
                "unknown profile has no production schedule");
        require(WorkshopProductionPolicy.minimumCooldownTicks(null) == Long.MAX_VALUE,
                "null profile has no production schedule");
        var repeatedIngredient = new WorkshopProductionPolicy.Recipe(
                "test_profile", "minecraft:crafting_table", "minecraft:wheat", 3,
                "minecraft:bread", 1, 200,
                java.util.List.of(new WorkshopProductionPolicy.Ingredient("minecraft:wheat", 2),
                        new WorkshopProductionPolicy.Ingredient("minecraft:carrot", 1)));
        require(repeatedIngredient.inputs().size() == 2
                        && repeatedIngredient.inputs().get(0).count() == 5
                        && "minecraft:wheat".equals(repeatedIngredient.inputs().get(0).itemId())
                        && "minecraft:carrot".equals(repeatedIngredient.inputs().get(1).itemId()),
                "repeated ingredients are consolidated before checking physical stock");
        expectIllegalArgument(() -> new WorkshopProductionPolicy.Ingredient("minecraft:wheat", 0),
                "zero-quantity ingredients are rejected");
        expectIllegalArgument(() -> new WorkshopProductionPolicy.Recipe(
                "test_profile", "minecraft:crafting_table", "minecraft:wheat", 1,
                "minecraft:bread", 1, 0), "zero-cooldown recipes are rejected");

        var recipes = WorkshopProductionPolicy.recipes();
        require(recipes.size() == 10, "ten explicit profession recipes are supported");
        for (var recipe : recipes) {
            require(recipe.inputCount() > 0 && recipe.outputCount() > 0
                    && recipe.cooldownTicks() > 0, "recipe quantities and cooldown must be positive");
            for (var ingredient : recipe.inputs()) {
                require(ingredient.itemId() != null && !ingredient.itemId().isBlank()
                        && ingredient.count() > 0, "every recipe ingredient must be valid");
            }
        }
        require(WorkshopProductionPolicy.recipe(null, "minecraft:furnace") == null,
                "null profile must be safe");
        System.out.println("WorkshopProductionPolicyChecks: OK");
    }

    private static void expectIllegalArgument(Runnable action, String message) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError(message);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
