package io.github.lukvi.verdenworld.core;

/** Regras de apoio para vegetação rasteira: nunca aceitar piso de construção ou ar. */
public final class GroundCoverChecks {
    public static void main(String[] args) {
        String[] plants = {
                "minecraft:short_grass", "minecraft:fern", "minecraft:dandelion",
                "minecraft:pink_petals", "minecraft:moss_carpet", "minecraft:brown_mushroom",
                "minecraft:dead_bush", "minecraft:sweet_berry_bush", "minecraft:snow"
        };
        for (String plant : plants)
            if (!GroundCover.isGroundVegetation(plant))
                throw new AssertionError("Planta rasteira não reconhecida: " + plant);

        String[] natural = {
                "minecraft:grass_block", "minecraft:dirt", "minecraft:coarse_dirt",
                "minecraft:podzol", "minecraft:moss_block", "minecraft:mud",
                "minecraft:sand", "minecraft:snow_block"
        };
        for (String support : natural)
            if (!GroundCover.isNaturalGroundSupport(support))
                throw new AssertionError("Solo natural não reconhecido: " + support);

        String[] invalid = {
                "minecraft:air", "minecraft:water", "minecraft:gravel", "minecraft:stone_bricks",
                "minecraft:oak_planks", "minecraft:dirt_path", "minecraft:farmland"
        };
        for (String support : invalid)
            if (GroundCover.isNaturalGroundSupport(support))
                throw new AssertionError("Piso artificial/inválido aceito como solo vegetal: " + support);

        if (GroundCover.isGroundVegetation("minecraft:oak_leaves"))
            throw new AssertionError("Folhas de copa não devem ser removidas como vegetação rasteira.");
        System.out.println("GroundCoverChecks: plantas rasteiras exigem apoio natural; ruas e pisos artificiais são rejeitados.");
    }
}
