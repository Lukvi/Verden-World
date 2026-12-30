package io.github.lukvi.verdenworld.core;

/** Lírios, cogumelos e círculos druídicos de Verlaaf. Determinístico e sem emenda entre chunks. */
public final class VerlaafFlora {
    private VerlaafFlora() { }

    private static final int CELL = 80, RADIUS = 5;

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = new Column();
        for (int x = minX; x <= maxX; x++)
            for (int z = minZ; z <= maxZ; z++) {
                long h = Trees.mix(x, z, 9311);
                int roll = (int) ((h >>> 16) & 0x3FF);
                if (roll >= 26 || !ground(t, x, z, c)) continue;
                out.set(x, c.surface + 1, z, roll < 14 ? "verden_world:lirio_verlaaf" : "verden_world:cogumelo_luar");
            }
        int[][] ring = {{RADIUS, 0}, {3, 4}, {-3, 4}, {-RADIUS, 0}, {-3, -4}, {3, -4}};
        for (int gx = Math.floorDiv(minX - RADIUS, CELL); gx <= Math.floorDiv(maxX + RADIUS, CELL); gx++)
            for (int gz = Math.floorDiv(minZ - RADIUS, CELL); gz <= Math.floorDiv(maxZ + RADIUS, CELL); gz++) {
                long h = Trees.mix(gx, gz, 5557);
                if ((h & 1) != 0) continue;
                int cx = gx * CELL + 16 + (int) ((h >>> 8) & 31), cz = gz * CELL + 16 + (int) ((h >>> 20) & 31);
                if (!ground(t, cx, cz, c)) continue;
                place(t, c, cx, cz, "minecraft:soul_campfire", minX, minZ, maxX, maxZ, out);
                for (int[] d : ring)
                    place(t, c, cx + d[0], cz + d[1], "verden_world:pedra_runica", minX, minZ, maxX, maxZ, out);
            }
    }

    private static void place(VerdenTerrain t, Column c, int x, int z, String id,
                              int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        if (x >= minX && x <= maxX && z >= minZ && z <= maxZ && ground(t, x, z, c)) out.set(x, c.surface + 1, z, id);
    }

    private static boolean ground(VerdenTerrain t, int x, int z, Column c) {
        t.sample(x, z, c);
        return c.biomeClass == VerdenTerrain.FOREST_VERLAAF && "minecraft:grass_block".equals(c.topBlock)
                && !c.sea && !c.river && !c.lake && !c.hasWater() && c.flat <= 0.02;
    }
}
