package io.github.lukvi.verdenworld.core;

/** Regras de apoio para vegetação rasteira: nunca aceitar piso de construção ou ar. */
public final class GroundCoverChecks {
    public static void main(String[] args) {
        String[] plants = {
                "minecraft:short_grass", "minecraft:fern", "minecraft:dandelion",
                "minecraft:pink_petals", "minecraft:moss_carpet", "minecraft:brown_mushroom",
                "minecraft:dead_bush", "minecraft:sweet_berry_bush", "minecraft:snow", "minecraft:tall_grass", "minecraft:large_fern"
        };
        for (String plant : plants)
            if (!GroundCover.isGroundVegetation(plant))
                throw new AssertionError("Planta rasteira não reconhecida: " + plant);

        String[] natural = {
                "minecraft:grass_block", "minecraft:dirt", "minecraft:coarse_dirt",
                "minecraft:podzol", "minecraft:moss_block", "minecraft:mud",
                "minecraft:sand", "minecraft:snow_block", "minecraft:gravel"
        };
        for (String support : natural)
            if (!GroundCover.isNaturalGroundSupport(support))
                throw new AssertionError("Solo natural não reconhecido: " + support);

        String[] invalid = {
                "minecraft:air", "minecraft:water", "minecraft:stone_bricks",
                "minecraft:oak_planks", "minecraft:dirt_path", "minecraft:farmland"
        };
        for (String support : invalid)
            if (GroundCover.isNaturalGroundSupport(support))
                throw new AssertionError("Piso artificial/inválido aceito como solo vegetal: " + support);

        String[][] supportCases = {
                {"minecraft:short_grass", "minecraft:grass_block", "true"},
                {"minecraft:fern", "minecraft:podzol", "true"},
                {"minecraft:dandelion", "minecraft:stone", "false"},
                {"minecraft:snow", "minecraft:stone", "true"},
                {"minecraft:snow", "minecraft:water", "false"},
                {"minecraft:short_grass", "minecraft:dirt_path", "false"},
                {"minecraft:short_grass", "minecraft:oak_planks", "false"}
        };
        for (String[] testCase : supportCases) {
            boolean actual = GroundCover.hasValidSupport(testCase[0], testCase[1]);
            boolean expected = Boolean.parseBoolean(testCase[2]);
            if (actual != expected)
                throw new AssertionError("Apoio inesperado para " + testCase[0] + " sobre " + testCase[1]);
        }

        if (GroundCover.isGroundVegetation("minecraft:oak_leaves"))
            throw new AssertionError("Folhas de copa não devem ser removidas como vegetação rasteira.");
        System.out.println("GroundCoverChecks: plantas rasteiras exigem apoio natural; ruas e pisos artificiais são rejeitados.");
    }
}
