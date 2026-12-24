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
            new Recipe("tomas", "minecraft:composter", "minecraft:wheat_seeds", 4,
                    "minecraft:bone_meal", 1, 1200),
            new Recipe("tomas", "minecraft:smoker", "minecraft:potato", 1,
                    "minecraft:baked_potato", 1, 1200),
            new Recipe("ivo", "minecraft:crafting_table", "minecraft:oak_log", 1,
                    "minecraft:oak_planks", 4, 1200),
            // Segunda etapa do ofício: tábuas trabalhadas viram caixotes que
            // podem seguir para o depósito de consignação do mercado regional.
            new Recipe("ivo", "minecraft:crafting_table", "minecraft:oak_planks", 8,
                    "verden_world:wooden_crate", 1, 1800)
    );

    private WorkshopProductionPolicy() { }

    public static Recipe recipe(String profileId, String workstationId) {
        if (profileId == null || workstationId == null) return null;
        return RECIPES.stream().filter(recipe -> recipe.profileId().equals(profileId)
                && recipe.workstationId().equals(workstationId)).findFirst().orElse(null);
    }

    /** Uma estação só é válida se houver receita explícita para o perfil. */
    public static boolean supportsWorkstation(String profileId, String workstationId) {
        return recipe(profileId, workstationId) != null;
    }

    /**
     * Menor intervalo entre receitas de um perfil. Permite evitar buscas
     * físicas por estações enquanto nenhuma receita daquele perfil pode estar pronta.
     */
    public static long minimumCooldownTicks(String profileId) {
        if (profileId == null) return Long.MAX_VALUE;
        return RECIPES.stream().filter(recipe -> recipe.profileId().equals(profileId))
                .mapToLong(Recipe::cooldownTicks).min().orElse(Long.MAX_VALUE);
    }

    public static List<Recipe> recipes() {
        return RECIPES;
    }
}
