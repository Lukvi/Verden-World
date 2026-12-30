package io.github.lukvi.verdenworld.core;

/** Floresta Verlaaf: flora luminosa, círculos druídicos com árvore anciã e pontes. Sem emenda entre chunks. */
public final class VerlaafFlora {
    private VerlaafFlora() { }

    private static final int CELL = 80, BRIDGE = 48, REACH = 24;
    private static final String LEAF = "minecraft:dark_oak_leaves[persistent=true]",
            LEAF2 = "minecraft:oak_leaves[persistent=true]", BLOOM = "verden_world:folhas_lilas[persistent=true]";

    private record Window(int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        void set(int x, int y, int z, String id) {
            if (x >= minX && x <= maxX && z >= minZ && z <= maxZ && y < VerdenTerrain.MAX_Y) out.set(x, y, z, id);
        }
    }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Window w = new Window(minX, minZ, maxX, maxZ, out);
        Column c = new Column();
        for (int gx = Math.floorDiv(minX - REACH, CELL); gx <= Math.floorDiv(maxX + REACH, CELL); gx++)
            for (int gz = Math.floorDiv(minZ - REACH, CELL); gz <= Math.floorDiv(maxZ + REACH, CELL); gz++) {
                int[] site = site(t, gx, gz, c);
                if (site == null) continue;
                circle(t, w, c, site[0], site[1]);
                greatTree(t, w, c, site[0] + 15, site[1] - 3, Trees.mix(gx, gz, 77));
            }
        for (int gx = Math.floorDiv(minX - 12, BRIDGE); gx <= Math.floorDiv(maxX + 12, BRIDGE); gx++)
            for (int gz = Math.floorDiv(minZ - 12, BRIDGE); gz <= Math.floorDiv(maxZ + 12, BRIDGE); gz++)
                bridge(t, w, c, gx * BRIDGE + 20, gz * BRIDGE);
        mushrooms(t, w, c);
        flora(t, w, c);
    }

    /** Centro do círculo da célula, ou null se ali não há chão plano de floresta. */
    private static int[] site(VerdenTerrain t, int gx, int gz, Column c) {
        long h = Trees.mix(gx, gz, 5557);
        if ((h & 1) != 0) return null;
        int x = gx * CELL + 20 + (int) ((h >>> 8) & 31), z = gz * CELL + 20 + (int) ((h >>> 20) & 31);
        if (!ground(t, x, z, c)) return null;
        int base = c.surface;
        for (int[] d : new int[][] {{6, 0}, {-6, 0}, {0, 6}, {0, -6}, {15, -3}})
            if (!ground(t, x + d[0], z + d[1], c) || Math.abs(c.surface - base) > 2) return null;
        return new int[] {x, z};
    }

    /** Verdadeiro onde as árvores comuns não devem nascer. */
    static boolean clearing(VerdenTerrain t, int x, int z, Column c) {
        for (int gx = Math.floorDiv(x - 20, CELL); gx <= Math.floorDiv(x + 20, CELL); gx++)
            for (int gz = Math.floorDiv(z - 20, CELL); gz <= Math.floorDiv(z + 20, CELL); gz++) {
                int[] s = site(t, gx, gz, c);
                if (s != null && (Math.hypot(x - s[0], z - s[1]) < 10 || Math.hypot(x - s[0] - 15, z - s[1] + 3) < 8))
                    return true;
            }
        return false;
    }

    private static void circle(VerdenTerrain t, Window w, Column c, int cx, int cz) {
        int[][] stones = {{6, 0, 4}, {3, 5, 3}, {-3, 5, 2}, {-6, 0, 3}, {-3, -5, 4}, {3, -5, 2}};
        for (int dx = -6; dx <= 6; dx++)
            for (int dz = -6; dz <= 6; dz++) {
                double r = Math.hypot(dx, dz);
                if (r > 6.2 || !ground(t, cx + dx, cz + dz, c)) continue;
                int y = c.surface + 1;
                int height = 0;
                for (int[] s : stones) if (s[0] == dx && s[1] == dz) height = s[2];
                if (height > 0) {
                    for (int i = 0; i < height - 1; i++) w.set(cx + dx, y + i, cz + dz, "verden_world:monolito_runico");
                    w.set(cx + dx, y + height - 1, cz + dz, "verden_world:pedra_runica");
                } else if (dx == 0 && dz == 0) {
                    w.set(cx, y, cz, "verden_world:altar_druida");
                    w.set(cx, y + 1, cz, "verden_world:cristal_verlaaf");
                } else {
                    w.set(cx + dx, y, cz + dz, r > 4.2 && r < 5.0 ? "verden_world:runa_chao" : "verden_world:chao_musgoso");
                }
            }
    }

    private static void greatTree(VerdenTerrain t, Window w, Column c, int x, int z, long seed) {
        if (!ground(t, x, z, c)) return;
        int y = c.surface + 1;
        String bark = "minecraft:dark_oak_wood";
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] d : dirs)
            for (int i = 2; i <= 4; i++)
                if (ground(t, x + d[0] * i, z + d[1] * i, c))
                    w.set(x + d[0] * i + (i == 4 ? d[1] : 0), c.surface + (i == 2 ? 2 : 1), z + d[1] * i + (i == 4 ? d[0] : 0), bark);
        // Tronco torto: grosso na base, afinando para cima.
        for (int dy = -2; dy < 13; dy++) {
            int ox = (int) Math.round(1.3 * Math.sin(Math.max(0, dy) / 2.6)), oz = (int) Math.round(.8 * Math.cos(dy / 3.1)) - 1;
            int low = dy < 3 ? -1 : 0;
            for (int i = low; i <= 1; i++)
                for (int j = low; j <= 1; j++) w.set(x + ox + i, y + dy, z + oz + j, bark);
        }
        int[][] ends = {{-6, 12, 1}, {4, 14, -4}, {3, 11, 5}, {-1, 16, -1}};
        for (int b = 0; b < ends.length; b++) {
            int[] e = ends[b];
            for (int s = 1; s <= 10; s++)
                w.set(x + Math.round(e[0] * s / 10.0F), y + 9 + Math.round((e[1] - 9) * s / 10.0F),
                        z + Math.round(e[2] * s / 10.0F), bark);
            clump(w, x + e[0], y + e[1] + 1, z + e[2], seed + b);
            for (int k = 0; k < 6; k++) {
                long h = Trees.mix(x + b * 31 + k, z, seed);
                int vx = x + e[0] + (int) ((h >>> 8) % 7 & 7) - 3, vz = z + e[2] + (int) ((h >>> 16) & 3);
                int length = 2 + (int) ((h >>> 24) & 3);
                // O cipó começa logo abaixo da folha que o segura.
                w.set(vx, y + e[1], vz, LEAF);
                for (int i = 1; i <= length; i++) w.set(vx, y + e[1] - i, vz, "verden_world:cipo_verlaaf");
                if ((k & 1) == 0) w.set(vx, y + e[1] - length - 1, vz, "verden_world:orbe_verlaaf");
            }
        }
    }

    private static void clump(Window w, int cx, int cy, int cz, long seed) {
        for (int dx = -4; dx <= 4; dx++)
            for (int dy = -2; dy <= 2; dy++)
                for (int dz = -4; dz <= 4; dz++) {
                    double d = dx * dx / 14.0 + dy * dy / 5.0 + dz * dz / 14.0;
                    long h = Trees.mix(cx + dx, cz + dz, seed * 31 + dy);
                    if (d >= 1 || d > .6 && (h & 3) == 0) continue;
                    boolean bloom = ((h >>> 8) & 15) < (dy > 0 ? 9 : 1);
                    w.set(cx + dx, cy + dy, cz + dz, bloom ? BLOOM : ((h >>> 16) & 1) == 0 ? LEAF : LEAF2);
                }
    }

    /** Ponte arqueada onde um riacho estreito cruza a célula. */
    private static void bridge(VerdenTerrain t, Window w, Column c, int x, int z0) {
        int start = -1, length = 0, level = 0;
        for (int z = z0; z < z0 + BRIDGE; z++) {
            t.sample(x + 1, z, c);
            if (c.biomeClass == VerdenTerrain.FOREST_VERLAAF && c.hasWater() && !c.lake && !c.sea) {
                if (start < 0) start = z;
                length++;
                level = c.water;
            } else if (start >= 0) break;
        }
        if (length < 2 || length > 11 || !dry(t, x + 1, start - 2, c)) return;
        int bank = c.surface;
        if (!dry(t, x + 1, start + length + 1, c) || Math.abs(c.surface - bank) > 3) return;
        int y = Math.max(Math.max(bank, c.surface), level) + 1;
        for (int i = -2; i <= length + 1; i++) {
            boolean end = i == -2 || i == length + 1, high = i >= 1 && i <= length - 2;
            String deck = "minecraft:dark_oak_slab" + (end ? "" : high ? "[type=top]" : "[type=double]");
            for (int dx = 0; dx <= 2; dx++) w.set(x + dx, y, start + i, deck);
            if (!end) {
                w.set(x, y + 1, start + i, "minecraft:dark_oak_fence[north=true,south=true]");
                w.set(x + 2, y + 1, start + i, "minecraft:dark_oak_fence[north=true,south=true]");
            }
        }
        for (int[] post : new int[][] {{0, -2}, {2, length + 1}}) {
            w.set(x + post[0], y + 1, start + post[1], "minecraft:dark_oak_fence");
            w.set(x + post[0], y + 2, start + post[1], "minecraft:dark_oak_fence");
            w.set(x + post[0], y + 3, start + post[1], "verden_world:orbe_verlaaf");
        }
    }

    /** Cogumelos-luar gigantes, com o chapéu em dois andares. */
    private static void mushrooms(VerdenTerrain t, Window w, Column c) {
        for (int gx = Math.floorDiv(w.minX() - 3, 40); gx <= Math.floorDiv(w.maxX() + 3, 40); gx++)
            for (int gz = Math.floorDiv(w.minZ() - 3, 40); gz <= Math.floorDiv(w.maxZ() + 3, 40); gz++) {
                long h = Trees.mix(gx, gz, 1213);
                if (((h >>> 4) & 1) != 0) continue;
                int x = gx * 40 + 6 + (int) ((h >>> 8) & 27), z = gz * 40 + 6 + (int) ((h >>> 20) & 27);
                if (!ground(t, x, z, c) || clearing(t, x, z, new Column())) continue;
                int y = c.surface + 1, height = 3 + (int) ((h >>> 32) & 1);
                for (int i = 0; i < height; i++) w.set(x, y + i, z, "minecraft:mushroom_stem");
                for (int dx = -2; dx <= 2; dx++)
                    for (int dz = -2; dz <= 2; dz++) {
                        if (Math.abs(dx) + Math.abs(dz) < 4) w.set(x + dx, y + height, z + dz, "verden_world:chapeu_luar");
                        if (Math.abs(dx) < 2 && Math.abs(dz) < 2) w.set(x + dx, y + height + 1, z + dz, "verden_world:chapeu_luar");
                    }
            }
    }

    private static boolean dry(VerdenTerrain t, int x, int z, Column c) {
        t.sample(x, z, c);
        return c.biomeClass == VerdenTerrain.FOREST_VERLAAF && !c.hasWater() && c.flat <= 0.02;
    }

    private static void flora(VerdenTerrain t, Window w, Column c) {
        for (int x = w.minX(); x <= w.maxX(); x++)
            for (int z = w.minZ(); z <= w.maxZ(); z++) {
                long h = Trees.mix(x, z, 9311);
                int roll = (int) ((h >>> 16) & 0x3FF);
                if (roll >= 90) continue;
                t.sample(x, z, c);
                if (c.biomeClass != VerdenTerrain.FOREST_VERLAAF || c.flat > 0.02 || c.sea) continue;
                if (c.hasWater()) {
                    if (roll < 40) w.set(x, c.water + 1, z, "minecraft:lily_pad");
                    continue;
                }
                if (!"minecraft:grass_block".equals(c.topBlock)) continue;
                String id = roll < 16 ? "verden_world:lirio_verlaaf" : roll < 26 ? "verden_world:cogumelo_luar"
                        : roll < 48 ? "verden_world:junco_verlaaf" : roll < 88 ? "minecraft:fern" : null;
                if (id != null) w.set(x, c.surface + 1, z, id);
            }
    }

    private static boolean ground(VerdenTerrain t, int x, int z, Column c) {
        t.sample(x, z, c);
        return c.biomeClass == VerdenTerrain.FOREST_VERLAAF && "minecraft:grass_block".equals(c.topBlock)
                && !c.sea && !c.river && !c.lake && !c.hasWater() && c.flat <= 0.02;
    }
}
