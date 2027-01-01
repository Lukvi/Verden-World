package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Margem norte do Lago Ois: o lago congelado que acende com a lua, cristais de gelo com luz por
 * dentro, um cais, uma cabana acesa e pinheiros carregados de neve. A aurora fica ao fundo.
 */
public final class FrozenShore {
    private FrozenShore() { }

    public static final int REACH = 96;
    private static final int ICE = 78;

    private static VerdenTerrain cachedFor;
    private static int[] cached;

    /** {x, z} do primeiro ponto seco ao norte do marco do lago, ou null. */
    public static synchronized int[] spot(VerdenTerrain t) {
        if (cachedFor == t) return cached;
        Location at = t.byId.get("lago_ois");
        cached = null;
        if (at != null) for (int z = at.z; z > at.z - 12000; z -= 8)
            if (!t.sample(at.x, z).hasWater()) { cached = new int[]{at.x, z}; break; }
        cachedFor = t;
        return cached;
    }

    private static int hash(int x, int z, int salt) {
        long h = x * 341873128712L + z * 132897987541L + salt * 42317861L;
        h ^= h >>> 29;
        h *= 0x9E3779B97F4A7C15L;
        return (int) Math.floorMod(h >>> 33, 1000L);
    }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int[] s = spot(t);
        if (s == null || maxX < s[0] - REACH || minX > s[0] + REACH || maxZ < s[1] - REACH || minZ > s[1] + REACH)
            return;
        Canvas c = new Canvas(t, s[0], s[1], minX, minZ, maxX, maxZ, out);
        lake(c);
        // Cristais: {x, z, altura}; os maiores ao fundo para emoldurar a vista do gelo.
        for (int[] k : new int[][]{{-34, 30, 13}, {38, 24, 10}, {-18, 58, 7}, {24, 52, 15}, {56, 46, 8}, {-52, 14, 9}})
            crystals(c, k[0], k[1], k[2]);
        pines(c);
        pier(c);
        cabin(c, -13, -17);
    }

    private static void lake(Canvas c) {
        for (int x = -REACH; x <= REACH; x++)
            for (int z = -REACH; z <= REACH; z++) {
                if (!c.sees(x, z)) continue;
                var col = c.terrain.sample(c.cx + x, c.cz + z);
                double r = Math.sqrt(x * x + z * z);
                if (!col.hasWater()) {
                    if (r < REACH) for (int y = col.surface + 1; y <= col.surface + 14; y++) c.set(x, y, z, "minecraft:air");
                    if (r < REACH && hash(x, z, 1) < 420) c.set(x, col.surface + 1, z, "minecraft:snow[layers=1]");
                    continue;
                }
                if (r > ICE + hash(x, z, 2) * 0.012) continue;
                int w = col.water;
                // Rachaduras em curvas largas e placas mais claras.
                double crack = Math.abs(Math.sin(x / 9.0 + Math.sin(z / 13.0) * 2.4) + Math.sin(z / 11.0 - x / 27.0));
                String ice = crack < 0.07 ? "minecraft:blue_ice"
                        : Math.sin(x / 21.0) * Math.cos(z / 17.0) > 0.45 ? "minecraft:ice" : "minecraft:packed_ice";
                c.set(x, w, z, ice);
                // Luzes presas sob o gelo claro.
                if (hash(x, z, 3) < 18) {
                    c.set(x, w, z, "minecraft:ice");
                    c.set(x, w - 1, z, "minecraft:sea_lantern");
                }
            }
    }

    /** Agulhas de gelo inclinadas em torno de um miolo de luz. */
    private static void crystals(Canvas c, int cx, int cz, int height) {
        if (!c.near(cx, cz, 10)) return;
        int base = c.terrain.sample(c.cx + cx, c.cz + cz).water;
        if (base < 0) return;
        int[][] spikes = {{0, 0, 0, 0, 10}, {3, 1, 1, 0, 6}, {-3, -1, -1, 0, 7}, {1, -3, 0, -1, 5}, {-1, 3, 0, 1, 4}};
        for (int[] p : spikes) {
            int h = Math.max(3, height * p[4] / 10);
            for (int y = 0; y <= h; y++) {
                double f = y / (double) h;
                int x = cx + p[0] + (int) Math.round(p[2] * f * h * 0.3), z = cz + p[1] + (int) Math.round(p[3] * f * h * 0.3);
                c.set(x, base + y, z, y % 4 == 1 ? "minecraft:sea_lantern" : f > 0.7 ? "minecraft:ice" : "minecraft:blue_ice");
                if (f < 0.4) for (int[] n : new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}})
                    c.set(x + n[0], base + y, z + n[1], "minecraft:packed_ice");
            }
        }
    }

    private static void pines(Canvas c) {
        for (int gx = -REACH; gx <= REACH; gx += 9)
            for (int gz = -REACH; gz <= REACH; gz += 9) {
                int x = gx + hash(gx, gz, 4) % 6 - 3, z = gz + hash(gx, gz, 5) % 6 - 3;
                if (x * x + z * z > (REACH - 5) * (REACH - 5) || hash(gx, gz, 6) > 620) continue;
                // Espaço livre para a cabana, o cais e a vista.
                if (Math.abs(x + 13) < 12 && Math.abs(z + 17) < 12 || Math.abs(x) < 7 && z > -14) continue;
                if (!c.near(x, z, 4)) continue;
                var col = c.terrain.sample(c.cx + x, c.cz + z);
                if (col.hasWater()) continue;
                pine(c, x, col.surface + 1, z, 9 + hash(gx, gz, 7) % 8);
            }
    }

    private static void pine(Canvas c, int x, int base, int z, int height) {
        for (int y = 0; y < height - 1; y++) c.set(x, base + y, z, "minecraft:spruce_log");
        for (int y = 2; y <= height; y++) {
            int r = y == height ? 0 : Math.min(3, (height - y) / 3 + ((height - y) % 2));
            for (int dx = -r; dx <= r; dx++)
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dz * dz > r * r + 1 || dx == 0 && dz == 0 && y < height - 1) continue;
                    c.set(x + dx, base + y, z + dz, "minecraft:spruce_leaves");
                    if (dx * dx + dz * dz >= r * r - 1) c.set(x + dx, base + y + 1, z + dz, "minecraft:snow[layers=2]");
                }
        }
    }

    /** Passarela da margem até o meio do gelo, com postes de lanterna. */
    private static void pier(Canvas c) {
        int level = c.terrain.sample(c.cx, c.cz + 40).water;
        if (level < 0) return;
        for (int z = -4; z <= 30; z++) {
            for (int x = -2; x <= 2; x++) {
                c.set(x, level + 1, z, "minecraft:spruce_planks");
                for (int y = level + 2; y <= level + 5; y++) c.set(x, y, z, "minecraft:air");
            }
            if (Math.floorMod(z, 8) == 6)
                for (int x : new int[]{-2, 2}) {
                    c.set(x, level + 2, z, "minecraft:spruce_fence");
                    c.set(x, level + 3, z, "minecraft:spruce_fence");
                    c.set(x, level + 4, z, "minecraft:lantern");
                }
        }
    }

    /** Cabana de troncos, janelas acesas voltadas para o lago e chaminé com fumaça. */
    private static void cabin(Canvas c, int cx, int cz) {
        if (!c.near(cx, cz, 10)) return;
        int g = c.terrain.sample(c.cx + cx, c.cz + cz).surface + 1;
        for (int x = -5; x <= 5; x++)
            for (int z = -4; z <= 4; z++) {
                boolean wall = Math.abs(x) == 5 || Math.abs(z) == 4, corner = Math.abs(x) == 5 && Math.abs(z) == 4;
                for (int y = -3; y < 0; y++) c.set(cx + x, g + y, cz + z, "minecraft:cobblestone");
                for (int y = 0; y < 4; y++) {
                    String id = corner ? "minecraft:stripped_spruce_log" : wall ? "minecraft:spruce_planks" : "minecraft:air";
                    if (wall && !corner && (y == 1 || y == 2) && (Math.abs(x) == 2 || Math.abs(x) == 3 || x == -5 && Math.abs(z) < 2))
                        id = "minecraft:orange_stained_glass";
                    c.set(cx + x, g + y, cz + z, id);
                }
            }
        for (int y = 0; y < 3; y++) c.set(cx, g + y, cz + 4, "minecraft:air");
        c.set(cx - 2, g + 2, cz, "minecraft:lantern");
        c.set(cx + 2, g + 2, cz, "minecraft:lantern");
        c.set(cx - 2, g + 1, cz, "minecraft:spruce_fence");
        c.set(cx + 2, g + 1, cz, "minecraft:spruce_fence");
        // Telhado de duas águas com neve.
        for (int i = 0; i <= 5; i++)
            for (int x = -6; x <= 6; x++)
                for (int side : new int[]{-1, 1}) {
                    int z = side * (5 - i);
                    c.set(cx + x, g + 4 + i, cz + z, "minecraft:dark_oak_planks");
                    c.set(cx + x, g + 5 + i, cz + z, "minecraft:snow_block");
                    if (Math.abs(x) == 5 && i < 5) for (int w = -(4 - i); w <= 4 - i; w++)
                        c.set(cx + x, g + 4 + i, cz + w, "minecraft:spruce_planks");
                }
        for (int y = 0; y <= 11; y++) c.set(cx + 4, g + y, cz - 2, "minecraft:bricks");
        c.set(cx + 4, g + 12, cz - 2, "minecraft:campfire[lit=true]");
    }
}
