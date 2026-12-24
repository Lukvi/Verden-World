package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Mobiliário interno determinístico para moradias e estabelecimentos.
 * Os layouts são adaptações de gameplay; não inventam plantas canônicas.
 */
public final class SettlementInteriorStructures {
    private SettlementInteriorStructures() { }

    public static void furnishHome(VerdenTerrain terrain, int cx, int cz, int width, int depth,
                                   int variant, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        if (width < 7 || depth < 7) return;
        Column column = terrain.sample(cx, cz);
        if (column.sea || column.hasWater()) return;
        int floor = column.surface + 1;
        int west = cx - width / 2 + 2, east = cx + width / 2 - 2;
        int north = cz - depth / 2 + 2, south = cz + depth / 2 - 2;

        String[] beds = {"minecraft:red_bed", "minecraft:blue_bed", "minecraft:green_bed", "minecraft:brown_bed"};
        String bed = beds[Math.floorMod(variant, beds.length)];
        put(out, west, floor + 1, north, bed + "[facing=east,part=foot,occupied=false]", minX, minZ, maxX, maxZ);
        put(out, west + 1, floor + 1, north, bed + "[facing=east,part=head,occupied=false]", minX, minZ, maxX, maxZ);
        put(out, east, floor + 1, north, "minecraft:chest", minX, minZ, maxX, maxZ);
        put(out, east, floor + 1, south, "verden_world:tavern_table", minX, minZ, maxX, maxZ);
        // Móveis dos mods obrigatórios: assentos reais, prateleiras e armazenamento.
        put(out, east - 1, floor + 1, south, "another_furniture:oak_chair", minX, minZ, maxX, maxZ);
        put(out, west + 2, floor + 1, north + 2, "handcrafted:oak_chair", minX, minZ, maxX, maxZ);
        put(out, west, floor + 1, south, Math.floorMod(variant, 3) == 0
                ? "minecraft:smoker" : "minecraft:crafting_table", minX, minZ, maxX, maxZ);
        put(out, west + 1, floor + 1, south, "minecraft:barrel", minX, minZ, maxX, maxZ);
        put(out, west, floor + 1, north + 2, "handcrafted:oak_shelf", minX, minZ, maxX, maxZ);
        put(out, east - 2, floor + 1, north, "handcrafted:oak_nightstand", minX, minZ, maxX, maxZ);
        put(out, east, floor + 1, south - 2, "another_furniture:oak_drawer", minX, minZ, maxX, maxZ);
        put(out, cx, floor + 4, cz, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
        if (width >= 9 && depth >= 9) {
            put(out, cx, floor + 1, cz + 1, "another_furniture:oak_table", minX, minZ, maxX, maxZ);
            put(out, cx + 2, floor + 1, cz + 1, "handcrafted:oak_bench", minX, minZ, maxX, maxZ);
        }
    }

    public static void furnishWorkplace(VerdenTerrain terrain, int cx, int cz, int width, int depth,
                                        int role, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        if (width < 7 || depth < 7) return;
        Column column = terrain.sample(cx, cz);
        if (column.sea || column.hasWater()) return;
        int floor = column.surface + 1;
        int west = cx - width / 2 + 2, east = cx + width / 2 - 2;
        int north = cz - depth / 2 + 2, south = cz + depth / 2 - 2;

        put(out, cx, floor + 1, north, "verden_world:tavern_table", minX, minZ, maxX, maxZ);
        put(out, cx - 1, floor + 1, north + 1, "another_furniture:oak_chair", minX, minZ, maxX, maxZ);
        put(out, cx + 1, floor + 1, north + 1, "handcrafted:oak_chair", minX, minZ, maxX, maxZ);
        put(out, west, floor + 1, south, "minecraft:chest", minX, minZ, maxX, maxZ);
        put(out, east, floor + 1, south, "another_furniture:oak_drawer", minX, minZ, maxX, maxZ);
        put(out, east, floor + 1, north, "handcrafted:oak_desk", minX, minZ, maxX, maxZ);
        put(out, west, floor + 1, north, "another_furniture:oak_shelf", minX, minZ, maxX, maxZ);
        String station = switch (Math.floorMod(role, 6)) {
            case 0 -> "minecraft:cartography_table";
            case 1 -> "minecraft:loom";
            case 2 -> "minecraft:lectern";
            case 3 -> "minecraft:smithing_table";
            case 4 -> "minecraft:composter";
            default -> "minecraft:smoker";
        };
        put(out, cx, floor + 1, south, station, minX, minZ, maxX, maxZ);
        put(out, west + 1, floor + 1, north, "minecraft:bookshelf", minX, minZ, maxX, maxZ);
        put(out, cx, floor + 4, cz, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
    }

    private static void put(Trees.Sink out, int x, int y, int z, String block,
                            int minX, int minZ, int maxX, int maxZ) {
        if (x >= minX && x <= maxX && z >= minZ && z <= maxZ
                && y > VerdenTerrain.MIN_Y && y < VerdenTerrain.MAX_Y) out.set(x, y, z, block);
    }
}
