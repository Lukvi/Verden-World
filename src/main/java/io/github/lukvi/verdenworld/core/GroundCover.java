package io.github.lukvi.verdenworld.core;

/**
 * Detalhes de superfície determinísticos: vegetação rasteira, flores, neve, plantas aquáticas e cactos.
 * As espécies e densidades são escolhas de ambientação/gameplay, sem alterar a geografia do mapa.
 */
public final class GroundCover {
    private GroundCover() { }

    private static final String[] FLOWERS = {
            "minecraft:dandelion", "minecraft:poppy", "minecraft:azure_bluet",
            "minecraft:cornflower", "minecraft:oxeye_daisy", "minecraft:allium"
    };

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        render(t, minX, minZ, maxX, maxZ, null, out);
    }

    /** Reutiliza as 256 colunas já amostradas pelo gerador de chunks. */
    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ,
                              Column[] sampledColumns, Trees.Sink out) {
        Column temporary = sampledColumns == null ? new Column() : null;
        for (int x = minX; x <= maxX; x++) for (int z = minZ; z <= maxZ; z++) {
            long h = Trees.mix(x, z, 7);
            double r = ((h >>> 11) & 0xFFFF) / 65536.0;
            Column c;
            if (sampledColumns == null) {
                t.sample(x, z, temporary);
                c = temporary;
            } else {
                c = sampledColumns[(x - minX) * 16 + (z - minZ)];
            }

            if (c.sea) {
                aquaticOcean(c, x, z, r, h, out);
                continue;
            }
            if (c.hasWater()) {
                aquaticFreshwater(c, x, z, r, h, out);
                continue;
            }
            if (c.surface + 1 >= VerdenTerrain.MAX_Y) continue;
            String id = pick(c, r, h);
            if (id != null) out.set(x, c.surface + 1, z, id);
        }
        renderCacti(t, minX, minZ, maxX, maxZ, out);
        renderReeds(t, minX, minZ, maxX, maxZ, out);
    }

    private static String pick(Column c, double r, long h) {
        boolean grass = "minecraft:grass_block".equals(c.topBlock);
        switch (c.biomeClass) {
            case VerdenTerrain.PLAINS:
                return grass ? (r < 0.29 ? "minecraft:short_grass" : r < 0.345 ? flower(h) : null) : null;
            case VerdenTerrain.MEADOW:
                return grass ? (r < 0.34 ? "minecraft:short_grass" : r < 0.43 ? flower(h) : null) : null;
            case VerdenTerrain.FOREST_BROTTUS:
            case VerdenTerrain.FOREST_GRON:
            case VerdenTerrain.FOREST_VERLAAF:
                return grass ? (r < 0.23 ? "minecraft:short_grass"
                        : r < 0.34 ? "minecraft:fern"
                        : r < 0.37 ? "minecraft:moss_carpet"
                        : r < 0.405 ? flower(h)
                        : r < 0.412 ? mushroom(h) : null) : null;
            case VerdenTerrain.FOREST_MORKE:
                return grass ? (r < 0.17 ? "minecraft:short_grass"
                        : r < 0.32 ? "minecraft:fern"
                        : r < 0.39 ? "minecraft:moss_carpet"
                        : r < 0.405 ? mushroom(h) : null) : null;
            case VerdenTerrain.FOREST_KARTOFFEL:
            case VerdenTerrain.TAIGA:
            case VerdenTerrain.SNOW_TAIGA:
                return grass ? (r < 0.19 ? "minecraft:short_grass"
                        : r < 0.34 ? "minecraft:fern"
                        : r < 0.37 ? "minecraft:moss_carpet" : null) : snowOrSparse(c, r);
            case VerdenTerrain.JUNGLE:
            case VerdenTerrain.SPARSE_JUNGLE:
                return grass ? (r < 0.27 ? "minecraft:short_grass"
                        : r < 0.43 ? "minecraft:fern"
                        : r < 0.445 ? "minecraft:blue_orchid" : null) : null;
            case VerdenTerrain.SWAMP:
                return grass ? (r < 0.24 ? "minecraft:short_grass"
                        : r < 0.34 ? "minecraft:fern"
                        : r < 0.37 ? "minecraft:moss_carpet"
                        : r < 0.39 ? "minecraft:blue_orchid" : null) : null;
            case VerdenTerrain.MANGROVE:
                return r < 0.16 ? "minecraft:fern" : r < 0.22 ? "minecraft:moss_carpet" : null;
            case VerdenTerrain.DESERT:
                return r < 0.035 ? "minecraft:dead_bush" : null;
            case VerdenTerrain.BADLANDS:
                return r < 0.045 ? "minecraft:dead_bush" : null;
            case VerdenTerrain.SNOW_PLAINS:
            case VerdenTerrain.ICE_SPIKES:
                return r < 0.24 ? "minecraft:snow" : null;
            case VerdenTerrain.MOUNTAIN:
                return snowOrSparse(c, r);
            default:
                return null;
        }
    }

    private static String snowOrSparse(Column c, double r) {
        if ("minecraft:snow_block".equals(c.topBlock)) return null;
        return r < 0.26 ? "minecraft:snow" : null;
    }

    private static String flower(long h) {
        return FLOWERS[(int) ((h >>> 40) % FLOWERS.length)];
    }

    private static String mushroom(long h) {
        return ((h >>> 36) & 1) == 0 ? "minecraft:brown_mushroom" : "minecraft:red_mushroom";
    }

    private static void aquaticOcean(Column c, int x, int z, double r, long h, Trees.Sink out) {
        int depth = c.water - c.surface;
        if (depth < 3) return;
        if (depth > 9 && r < 0.0035) {
            int height = 2 + (int) ((h >>> 32) & 3);
            for (int dy = 1; dy <= height && c.surface + dy < c.water; dy++)
                out.set(x, c.surface + dy, z, "minecraft:kelp");
        } else if (r < 0.028) {
            out.set(x, c.surface + 1, z, "minecraft:seagrass");
        }
    }

    private static void aquaticFreshwater(Column c, int x, int z, double r, long h, Trees.Sink out) {
        if (c.water <= c.surface || c.water + 1 >= VerdenTerrain.MAX_Y) return;
        if ((c.lake || c.biomeClass == VerdenTerrain.SWAMP || c.biomeClass == VerdenTerrain.MANGROVE)
                && r < (c.biomeClass == VerdenTerrain.MANGROVE ? 0.035 : 0.018)) {
            out.set(x, c.water + 1, z, "minecraft:lily_pad");
        }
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
