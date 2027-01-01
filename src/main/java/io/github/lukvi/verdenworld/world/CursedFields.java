package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Campos Malditos: mato alto, árvores retorcidas, plantas venenosas e o posto dos ladrões que
 * cobram pedágio na única trilha.
 */
public final class CursedFields {
    private CursedFields() { }

    public static final int REACH = 80;
    /** Onde o cobrador fica, relativo ao marco. */
    public static final int TOLL_X = 3, TOLL_Z = 0;

    private static int hash(int x, int z, int salt) {
        long h = x * 341873128712L + z * 132897987541L + salt * 42317861L;
        h ^= h >>> 29;
        h *= 0x9E3779B97F4A7C15L;
        return (int) Math.floorMod(h >>> 33, 1000L);
    }

    /** A trilha serpenteia de oeste a leste. */
    public static int trail(int x) {
        return (int) Math.round(Math.sin(x / 17.0) * 7 * Math.min(1.0, Math.max(0, Math.abs(x) - 8) / 12.0));
    }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location at = t.byId.get("campos_malditos");
        if (at == null || maxX < at.x - REACH || minX > at.x + REACH || maxZ < at.z - REACH || minZ > at.z + REACH)
            return;
        Canvas c = new Canvas(t, at.x, at.z, minX, minZ, maxX, maxZ, out);
        wilds(c);
        for (int gx = -REACH; gx <= REACH; gx += 17)
            for (int gz = -REACH; gz <= REACH; gz += 17) {
                int x = gx + hash(gx, gz, 4) % 9 - 4, z = gz + hash(gx, gz, 5) % 9 - 4;
                if (x * x + z * z > 72 * 72 || x * x + z * z < 24 * 24 || Math.abs(z - trail(x)) < 8) continue;
                deadTree(c, x, z, 8 + hash(gx, gz, 6) % 6);
            }
        gate(c);
        tower(c, -9, -10);
        tent(c, -14, 11);
        tent(c, 2, 14);
        camp(c);
    }

    private static int top(Canvas c, int x, int z) {
        return c.terrain.sample(c.cx + x, c.cz + z).surface + 1;
    }

    private static void wilds(Canvas c) {
        for (int x = -REACH; x <= REACH; x++)
            for (int z = -REACH; z <= REACH; z++) {
                if (!c.sees(x, z) || x * x + z * z > (REACH - hash(x, z, 1) % 8) * (REACH - hash(x, z, 1) % 8)) continue;
                if (c.terrain.sample(c.cx + x, c.cz + z).hasWater()) continue;
                int g = top(c, x, z);
                for (int y = g; y <= g + 18; y++) c.set(x, y, z, "minecraft:air");
                int off = Math.abs(z - trail(x)), h = hash(x, z, 2);
                if (off <= 1) {
                    c.set(x, g - 1, z, h < 600 ? "minecraft:coarse_dirt" : "minecraft:dirt_path");
                    continue;
                }
                if (Math.abs(x) < 20 && Math.abs(z) < 20) {
                    c.set(x, g - 1, z, h < 350 ? "minecraft:coarse_dirt" : "minecraft:grass_block");
                    continue;
                }
                double patch = Math.sin(x / 11.0) + Math.cos(z / 9.0) + Math.sin((x + z) / 15.0);
                if (patch > 1.4 && off > 4) { // canteiro venenoso
                    c.set(x, g - 1, z, "minecraft:podzol");
                    if (h < 260) c.set(x, g, z, "minecraft:wither_rose");
                    else if (h < 420) c.set(x, g, z, "minecraft:red_mushroom");
                } else if (h < 300) {
                    c.set(x, g, z, "minecraft:tall_grass[half=lower]");
                    c.set(x, g + 1, z, "minecraft:tall_grass[half=upper]");
                } else if (h < 400) {
                    c.set(x, g, z, "minecraft:large_fern[half=lower]");
                    c.set(x, g + 1, z, "minecraft:large_fern[half=upper]");
                } else if (h < 720) {
                    c.set(x, g, z, h < 600 ? "minecraft:short_grass" : "minecraft:fern");
                }
            }
    }

    /** Tronco torto, galhos nus e tufos escuros com teias. */
    private static void deadTree(Canvas c, int x, int z, int height) {
        if (!c.near(x, z, 9)) return;
        int g = top(c, x, z), lx = hash(x, z, 7) % 3 - 1, lz = hash(x, z, 8) % 3 - 1;
        for (int y = -1; y <= height; y++) {
            int sx = x + lx * Math.max(0, y) / 4, sz = z + lz * Math.max(0, y) / 4;
            c.set(sx, g + y, sz, "minecraft:dark_oak_wood");
            if (y < 2) for (int[] n : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}})
                c.set(x + n[0], g + y - 1, z + n[1], "minecraft:dark_oak_wood");
        }
        int tx = x + lx * height / 4, tz = z + lz * height / 4;
        int[][] arms = {{1, 0}, {-1, 1}, {0, -1}, {-1, -1}};
        for (int i = 0; i < arms.length; i++) {
            int from = height - 3 + i % 3, length = 3 + hash(x + i, z, 9) % 3;
            int ex = tx, ey = g + from, ez = tz;
            for (int k = 1; k <= length; k++) {
                ex = tx + arms[i][0] * k;
                ez = tz + arms[i][1] * k;
                ey = g + from + (k + 1) / 2;
                c.set(ex, ey, ez, "minecraft:dark_oak_wood");
            }
            if (i % 2 == 0) {
                for (int dx = -2; dx <= 2; dx++)
                    for (int dz = -2; dz <= 2; dz++)
                        for (int dy = 0; dy <= 1; dy++)
                            if (dx * dx + dz * dz + dy * 3 < 6 && hash(ex + dx, ez + dz + dy, 10) < 750)
                                c.set(ex + dx, ey + 1 + dy, ez + dz, "minecraft:dark_oak_leaves");
            } else c.set(ex, ey - 1, ez, "minecraft:cobweb");
        }
    }

    /** Cancela sobre a trilha: paliçada pontiaguda, passagem estreita e caveiras de aviso. */
    private static void gate(Canvas c) {
        for (int z = -14; z <= 14; z++) {
            if (!c.near(0, z, 2)) continue;
            int g = top(c, 0, z);
            if (Math.abs(z) <= 2) {
                if (Math.abs(z) == 2) {
                    for (int y = 0; y <= 5; y++) c.set(0, g + y, z, "minecraft:stripped_dark_oak_log");
                    c.set(0, g + 6, z, "minecraft:skeleton_skull[rotation=4]");
                    c.set(1, g + 3, z, "minecraft:wall_torch[facing=east]");
                    c.set(-1, g + 3, z, "minecraft:wall_torch[facing=west]");
                } else c.set(0, g + 5, z, "minecraft:dark_oak_fence");
                continue;
            }
            int height = 3 + hash(0, z, 11) % 2;
            for (int y = 0; y < height; y++) c.set(0, g + y, z, "minecraft:spruce_log");
            c.set(0, g + height, z, "minecraft:spruce_fence");
        }
        if (c.near(3, -4, 1)) c.set(3, top(c, 3, -4), -4, "minecraft:barrel[facing=up]");
        if (c.near(3, 4, 1)) {
            int g = top(c, 3, 4);
            c.set(3, g, 4, "minecraft:spruce_fence");
            c.set(3, g + 1, 4, "minecraft:lantern");
        }
    }

    private static void tower(Canvas c, int cx, int cz) {
        if (!c.near(cx, cz, 5)) return;
        int g = top(c, cx, cz);
        for (int[] p : new int[][]{{-2, -2}, {2, -2}, {-2, 2}, {2, 2}})
            for (int y = -1; y <= 11; y++) c.set(cx + p[0], g + y, cz + p[1], "minecraft:spruce_log");
        for (int x = -3; x <= 3; x++)
            for (int z = -3; z <= 3; z++) {
                c.set(cx + x, g + 8, cz + z, "minecraft:spruce_planks");
                if (Math.abs(x) == 3 || Math.abs(z) == 3) c.set(cx + x, g + 9, cz + z, "minecraft:spruce_fence");
                if (Math.abs(x) + Math.abs(z) <= 5) c.set(cx + x, g + 12, cz + z, "minecraft:dark_oak_slab");
                if (Math.abs(x) + Math.abs(z) <= 2) c.set(cx + x, g + 13, cz + z, "minecraft:dark_oak_slab");
            }
        c.set(cx, g + 11, cz, "minecraft:lantern[hanging=true]");
        for (int y = 0; y <= 8; y++) c.set(cx, g + y, cz + 2, "minecraft:ladder[facing=south]");
        for (int y = 0; y <= 8; y++) c.set(cx, g + y, cz + 1, "minecraft:spruce_log");
    }

    private static void tent(Canvas c, int cx, int cz) {
        if (!c.near(cx, cz, 5)) return;
        int g = top(c, cx, cz);
        for (int z = -3; z <= 3; z++) {
            for (int i = 0; i <= 3; i++)
                for (int side : new int[]{-1, 1})
                    c.set(cx + side * (3 - i), g + i, cz + z,
                            Math.floorMod(z, 3) == 0 ? "minecraft:gray_wool" : "minecraft:brown_wool");
            if (z == -3) for (int y = 0; y < 3; y++) for (int x = -2 + y; x <= 2 - y; x++)
                c.set(cx + x, g + y, cz + z, "minecraft:brown_wool");
        }
        c.set(cx, g, cz - 1, "minecraft:barrel[facing=up]");
    }

    private static void camp(Canvas c) {
        if (!c.near(-7, 5, 5)) return;
        int g = top(c, -7, 5);
        c.set(-7, g, 5, "minecraft:campfire[lit=true]");
        for (int[] p : new int[][]{{-10, 5}, {-7, 8}, {-7, 2}, {-4, 6}})
            c.set(p[0], top(c, p[0], p[1]), p[1], "minecraft:stripped_spruce_log[axis=x]");
        c.set(-11, top(c, -11, 2), 2, "minecraft:hay_block");
        c.set(-12, top(c, -12, 2), 2, "minecraft:barrel[facing=up]");
    }
}
