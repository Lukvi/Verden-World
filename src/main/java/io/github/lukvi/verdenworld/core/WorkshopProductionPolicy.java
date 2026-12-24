package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Receitas simples de ofício para produção em oficinas físicas.
 * São regras de gameplay, não receitas ou costumes afirmados pelos livros.
 */
public final class WorkshopProductionPolicy {
    public record Ingredient(String itemId, int count) { }

    public record Recipe(String profileId, String workstationId, String inputItemId,
                         int inputCount, String outputItemId, int outputCount, int cooldownTicks,
                         List<Ingredient> additionalInputs) {
        public Recipe {
            additionalInputs = additionalInputs == null ? List.of() : List.copyOf(additionalInputs);
        }

        public Recipe(String profileId, String workstationId, String inputItemId,
                      int inputCount, String outputItemId, int outputCount, int cooldownTicks) {
            this(profileId, workstationId, inputItemId, inputCount, outputItemId, outputCount,
                    cooldownTicks, List.of());
        }

        /** Ingredientes completos, incluindo a matéria-prima principal legada. */
        public List<Ingredient> inputs() {
            List<Ingredient> all = new ArrayList<>(additionalInputs.size() + 1);
            all.add(new Ingredient(inputItemId, inputCount));
            all.addAll(additionalInputs);
            return List.copyOf(all);
        }
    }

    private static final List<Recipe> RECIPES = List.of(
            new Recipe("amalia", "minecraft:furnace", "minecraft:wheat", 3,
                    "minecraft:bread", 1, 1200),
            new Recipe("amalia", "minecraft:smoker", "minecraft:wheat", 3,
                    "minecraft:bread", 1, 1200),
            new Recipe("tomas", "minecraft:composter", "minecraft:wheat_seeds", 4,
                    "minecraft:bone_meal", 1, 1200),
            // Sobras de colheita também podem ser compostadas; regra de gameplay.
            new Recipe("tomas", "minecraft:composter", "minecraft:carrot", 4,
                    "minecraft:bone_meal", 1, 1200),
            new Recipe("tomas", "minecraft:smoker", "minecraft:potato", 1,
                    "minecraft:baked_potato", 1, 1200),
            new Recipe("ivo", "minecraft:crafting_table", "minecraft:oak_log", 1,
                    "minecraft:oak_planks", 4, 1200),
            // Etapas de marcenaria: tábuas e gravetos viram móveis próprios da taverna;
            // tábuas também viram caixotes para consignação no mercado regional.
            new Recipe("ivo", "minecraft:crafting_table", "minecraft:oak_planks", 8,
                    "verden_world:tavern_table", 1, 2400,
                    List.of(new Ingredient("minecraft:stick", 4))),
            new Recipe("ivo", "minecraft:crafting_table", "minecraft:oak_planks", 4,
                    "verden_world:tavern_stool", 1, 1600,
                    List.of(new Ingredient("minecraft:stick", 4))),
            new Recipe("ivo", "minecraft:crafting_table", "minecraft:oak_planks", 8,
                    "verden_world:wooden_crate", 1, 1800),
            // A hospedaria prepara o ensopado com a mesma combinação de ingredientes
            // das receitas culinárias do mod; produção de gameplay, não cânone literário.
            new Recipe("villaes_tavern_host", "minecraft:smoker", "minecraft:cooked_beef", 1,
                    "verden_world:travel_stew", 1, 1800, List.of(
                    new Ingredient("minecraft:bowl", 1),
                    new Ingredient("minecraft:carrot", 1),
                    new Ingredient("minecraft:potato", 1)))
    );

    private WorkshopProductionPolicy() { }

    public static Recipe recipe(String profileId, String workstationId) {
        List<Recipe> matches = recipes(profileId, workstationId);
        return matches.isEmpty() ? null : matches.get(0);
    }

    /** Todas as etapas possíveis no mesmo posto; o inventário decide qual está pronta. */
    public static List<Recipe> recipes(String profileId, String workstationId) {
        if (profileId == null || workstationId == null) return List.of();
        return RECIPES.stream().filter(recipe -> recipe.profileId().equals(profileId)
                && recipe.workstationId().equals(workstationId)).toList();
    }

    /** Uma estação só é válida se houver receita explícita para o perfil. */
    public static boolean supportsWorkstation(String profileId, String workstationId) {
        return !recipes(profileId, workstationId).isEmpty();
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
