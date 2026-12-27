package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Cemitério de De Tous Les Anges, ao lado do Templo Casthiel.
 * As descrições materiais vêm do cânone; implantação e soluções de gameplay são adaptações.
 */
public final class NorthernLandmarksStructures {
    private NorthernLandmarksStructures() { }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        cemetery(t, minX, minZ, maxX, maxZ, out);
    }

    private static void cemetery(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location loc = t.byId.get("templo_casthiel");
        if (loc == null || maxX < loc.x - 70 || minX > loc.x + 70 || maxZ < loc.z - 70 || minZ > loc.z + 70) return;
        // Pequeno cemitério ao lado do templo: caminhos de terra úmida e lápides diferentes.
        int cx = loc.x + 34, cz = loc.z + 8;
        Column center = t.sample(cx, cz);
        if (center.sea || center.hasWater()) return;
        for (int x = Math.max(minX, cx - 24); x <= Math.min(maxX, cx + 24); x++)
            for (int z = Math.max(minZ, cz - 20); z <= Math.min(maxZ, cz + 20); z++) {
                int dx = x - cx, dz = z - cz;
                if (dx * dx / 2 + dz * dz < 470) {
                    Column c = t.sample(x, z);
                    if (!c.sea && !c.hasWater()) {
                        String ground = Math.floorMod(x * 3 + z, 11) == 0 ? "minecraft:moss_block" : "minecraft:rooted_dirt";
                        put(out, x, c.surface + 1, z, ground, minX, minZ, maxX, maxZ);
                        if (Math.floorMod(x + z * 2, 19) == 0)
                            put(out, x, c.surface + 2, z, "minecraft:glow_lichen[up=true]", minX, minZ, maxX, maxZ);
                    }
                }
            }
        int[][] graves = {{-15,-10},{-7,-12},{3,-11},{12,-8},{-17,0},{-8,1},{2,0},{14,2},{-13,11},{-3,12},{8,11},{17,10}};
        for (int i = 0; i < graves.length; i++) {
            int x = cx + graves[i][0], z = cz + graves[i][1];
            Column c = t.sample(x, z);
            if (c.sea || c.hasWater()) continue;
            int y = c.surface + 1;
            String stone = i % 3 == 0 ? "minecraft:polished_andesite" : i % 3 == 1 ? "minecraft:stone_bricks" : "minecraft:andesite";
            put(out, x, y, z, stone, minX, minZ, maxX, maxZ);
            put(out, x, y + 1, z, i % 2 == 0 ? "minecraft:stone_brick_wall" : "minecraft:stone_brick_slab", minX, minZ, maxX, maxZ);
            if (i % 4 == 0) put(out, x, y + 2, z, "minecraft:stone_brick_wall", minX, minZ, maxX, maxZ);
            put(out, x + 1, y + 1, z, "minecraft:white_tulip", minX, minZ, maxX, maxZ);
            if (i % 3 == 0) put(out, x - 1, y + 1, z, "minecraft:azure_bluet", minX, minZ, maxX, maxZ);
        }
        // Caminho discreto entre a entrada do cemitério e a direção do templo.
        for (int i = 0; i <= 22; i++) {
            int x = cx - 22 + i, z = cz - 2;
            Column c = t.sample(x, z);
            if (!c.sea && !c.hasWater()) put(out, x, c.surface + 1, z,
                    "minecraft:coarse_dirt", minX, minZ, maxX, maxZ);
        }
    }

    private static void put(Trees.Sink out, int x, int y, int z, String id, int minX, int minZ, int maxX, int maxZ) {
        if (x >= minX && x <= maxX && z >= minZ && z <= maxZ && y > VerdenTerrain.MIN_Y && y < VerdenTerrain.MAX_Y)
            out.set(x, y, z, id);
    }
}
