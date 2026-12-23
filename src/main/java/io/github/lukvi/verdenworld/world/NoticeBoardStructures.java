package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Quadros de avisos nas áreas públicas já previstas nas estruturas.
 * As posições exatas dos quadros são adaptações de gameplay, não cânone geográfico.
 */
public final class NoticeBoardStructures {
    private NoticeBoardStructures() { }

    public static void render(VerdenTerrain terrain, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        place(terrain, "flerin", 34, 12, minX, minZ, maxX, maxZ, out);
        place(terrain, "okse", 25, 16, minX, minZ, maxX, maxZ, out);
        place(terrain, "geerd", 27, -7, minX, minZ, maxX, maxZ, out);
        place(terrain, "hjam", 22, -12, minX, minZ, maxX, maxZ, out);
        place(terrain, "hejury", 15, -10, minX, minZ, maxX, maxZ, out);
        place(terrain, "hyjnottir", 0, 0, minX, minZ, maxX, maxZ, out);
    }

    private static void place(VerdenTerrain terrain, String id, int dx, int dz,
                              int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location location = terrain.byId.get(id);
        if (location == null) return;
        int x = location.x + dx, z = location.z + dz;
        if (x < minX || x > maxX || z < minZ || z > maxZ) return;
        Column column = terrain.sample(x, z);
        if (column.sea || column.hasWater()) return;
        int base = column.surface + 1;
        // Pernas, moldura e painel; madeira escura contrasta sem virar monumento.
        for (int y = 0; y <= 2; y++) {
            out.set(x - 2, base + y, z, "minecraft:spruce_log");
            out.set(x + 2, base + y, z, "minecraft:spruce_log");
        }
        for (int dx2 = -3; dx2 <= 3; dx2++) {
            out.set(x + dx2, base + 3, z, "minecraft:dark_oak_planks");
            out.set(x + dx2, base + 6, z, "minecraft:dark_oak_planks");
        }
        for (int y = 4; y <= 5; y++) {
            out.set(x - 3, base + y, z, "minecraft:dark_oak_planks");
            out.set(x + 3, base + y, z, "minecraft:dark_oak_planks");
            for (int dx2 = -2; dx2 <= 2; dx2++)
                out.set(x + dx2, base + y, z, "minecraft:spruce_planks");
        }
        out.set(x, base + 7, z, "minecraft:lantern");
        out.set(x, base + 3, z - 1, "verden_world:notice_board");
    }
}
