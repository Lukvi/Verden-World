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
        place(terrain, "porto_jord", 110, 0, minX, minZ, maxX, maxZ, out);
        place(terrain, "jord", -145, 105, minX, minZ, maxX, maxZ, out);
        place(terrain, "nagdaar", 0, 0, minX, minZ, maxX, maxZ, out);
        place(terrain, "veroogh", 0, 0, minX, minZ, maxX, maxZ, out);
        place(terrain, "montainezz", 20, 15, minX, minZ, maxX, maxZ, out);
        place(terrain, "suttbahr", 18, 12, minX, minZ, maxX, maxZ, out);
        place(terrain, "verfaeg", 0, 0, minX, minZ, maxX, maxZ, out);
        place(terrain, "villaes", 10, 8, minX, minZ, maxX, maxZ, out);
        place(terrain, "rodi", 18, 10, minX, minZ, maxX, maxZ, out);
        place(terrain, "juttok", 0, 0, minX, minZ, maxX, maxZ, out);
    }

    private static void place(VerdenTerrain terrain, String id, int dx, int dz,
                              int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location location = terrain.byId.get(id);
        if (location == null) return;
        int x = location.x + dx, z = location.z + dz;
        if (x < minX || x > maxX || z < minZ || z > maxZ) return;
        Column column = terrain.sample(x, z);
        if (column.sea || column.hasWater()) return;
        int base = column.surface + (("flerin".equals(id) || "porto_jord".equals(id)) ? 1 : 2);
        out.set(x, base, z, "verden_world:notice_board");
        out.set(x + 2, base, z, "verden_world:wooden_crate");
        // Um ponto de luz discreto identifica o quadro à noite sem criar um marco monumental.
        out.set(x + 4, base, z - 1, "minecraft:spruce_fence");
        out.set(x + 4, base + 1, z - 1, "minecraft:spruce_fence");
        out.set(x + 4, base + 2, z - 1, "minecraft:lantern");
    }
}
