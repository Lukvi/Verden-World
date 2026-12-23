package io.github.lukvi.verdenworld.core;

/** Plantas de porte e estruturas vegetais que ocupam mais de um bloco. */
public final class SurfaceDetails {
    private SurfaceDetails() { }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        renderCacti(t, minX, minZ, maxX, maxZ, out);
        renderReeds(t, minX, minZ, maxX, maxZ, out);
    }

    /** Cactos espaçados em células de 8 m: evita agrupamentos acidentais e costuras entre chunks. */
    private static void renderCacti(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int cell = 8;
        int x0 = Math.floorDiv(minX, cell), x1 = Math.floorDiv(maxX, cell);
        int z0 = Math.floorDiv(minZ, cell), z1 = Math.floorDiv(maxZ, cell);
        Column c = new Column();
        for (int gx = x0; gx <= x1; gx++) for (int gz = z0; gz <= z1; gz++) {
            long h = Trees.mix(gx, gz, 991);
            if (((h >>> 20) & 0xFFFF) / 65536.0 > 0.20) continue;
            int x = gx * cell + (int) ((h >>> 8) & 7);
            int z = gz * cell + (int) ((h >>> 12) & 7);
            if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
            t.sample(x, z, c);
            if (c.sea || c.hasWater() || c.flat > 0.25
                    || (c.biomeClass != VerdenTerrain.DESERT && c.biomeClass != VerdenTerrain.BADLANDS)
                    || !("minecraft:sand".equals(c.topBlock) || "minecraft:red_sand".equals(c.topBlock))) continue;
            int height = 1 + (int) ((h >>> 40) & 3);
            for (int dy = 1; dy <= height; dy++) out.set(x, c.surface + dy, z, "minecraft:cactus");
        }
    }

    /** Canaviais e canas-de-açúcar surgem apenas em margens com água realmente adjacente. */
    private static void renderReeds(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = new Column(), n = new Column();
        for (int x = minX; x <= maxX; x++) for (int z = minZ; z <= maxZ; z++) {
            long h = Trees.mix(x, z, 177);
            if (((h >>> 16) & 0xFFFF) / 65536.0 > 0.018) continue;
            t.sample(x, z, c);
            if (c.sea || c.hasWater() || c.flat > 0.2
                    || (c.biomeClass != VerdenTerrain.SWAMP && c.biomeClass != VerdenTerrain.MANGROVE
                    && c.biomeClass != VerdenTerrain.PLAINS && c.biomeClass != VerdenTerrain.MEADOW)) continue;
            boolean wet = false;
            int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
            for (int[] d : dirs) {
                t.sample(x + d[0], z + d[1], n);
                if (!n.sea && n.hasWater() && n.water > c.surface) { wet = true; break; }
            }
            if (!wet) continue;
            int height = 1 + (int) ((h >>> 40) & 1);
            for (int dy = 1; dy <= height; dy++) out.set(x, c.surface + dy, z, "minecraft:sugar_cane");
        }
    }
}
