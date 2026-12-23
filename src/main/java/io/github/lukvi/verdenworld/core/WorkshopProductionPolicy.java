package io.github.lukvi.verdenworld.core;

import java.util.List;

/**
 * Receitas simples de ofício para produção em oficinas físicas.
 * São regras de gameplay, não receitas ou costumes afirmados pelos livros.
 */
public final class WorkshopProductionPolicy {
    public record Recipe(String profileId, String workstationId, String inputItemId,
                         int inputCount, String outputItemId, int outputCount, int cooldownTicks) { }

    private static final List<Recipe> RECIPES = List.of(
            new Recipe("amalia", "minecraft:furnace", "minecraft:wheat", 3,
                    "minecraft:bread", 1, 1200),
            new Recipe("amalia", "minecraft:smoker", "minecraft:wheat", 3,
                    "minecraft:bread", 1, 1200),
            new Recipe("amalia", "minecraft:blast_furnace", "minecraft:wheat", 3,
                    "minecraft:bread", 1, 1200),
            new Recipe("tomas", "minecraft:composter", "minecraft:wheat_seeds", 4,
                    "minecraft:bone_meal", 1, 1200),
            new Recipe("ivo", "minecraft:crafting_table", "minecraft:oak_log", 1,
                    "minecraft:oak_planks", 4, 1200),
            new Recipe("ivo", "minecraft:stonecutter", "minecraft:oak_log", 1,
                    "minecraft:oak_planks", 4, 1200),
            new Recipe("ivo", "minecraft:loom", "minecraft:oak_log", 1,
                    "minecraft:oak_planks", 4, 1200)
    );

    private WorkshopProductionPolicy() { }

    public static Recipe recipe(String profileId, String workstationId) {
        if (profileId == null || workstationId == null) return null;
        return RECIPES.stream().filter(recipe -> recipe.profileId().equals(profileId)
                && recipe.workstationId().equals(workstationId)).findFirst().orElse(null);
    }

    public static List<Recipe> recipes() {
        return RECIPES;
    }
}
