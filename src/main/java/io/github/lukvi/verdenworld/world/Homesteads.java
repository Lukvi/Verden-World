package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/** A fazenda dos Campos Verderinos e o acampamento perdido da expedição nas Andens Spids. */
public final class Homesteads {
    private Homesteads() { }

    /** A fazenda fica no primeiro terreno seco perto do marco. */
    public static final int FARM_DX = -50, FARM_DZ = -150;

    private static final int FARM = 52, CAMP = 30;

    private static int hash(int x, int z, int salt) {
        long h = x * 341873128712L + z * 132897987541L + salt * 42317861L;
        h ^= h >>> 29;
        h *= 0x9E3779B97F4A7C15L;
        return (int) Math.floorMod(h >>> 33, 1000L);
    }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location farm = t.byId.get("campos_verderinos");
        if (farm != null) {
            int x = farm.x + FARM_DX, z = farm.z + FARM_DZ;
            if (maxX >= x - FARM && minX <= x + FARM && maxZ >= z - FARM && minZ <= z + FARM)
                farm(new Canvas(t, x, z, minX, minZ, maxX, maxZ, out));
        }
        Location peak = t.byId.get("andens_spids");
        if (peak != null && maxX >= peak.x - CAMP && minX <= peak.x + CAMP && maxZ >= peak.z - CAMP && minZ <= peak.z + CAMP)
            camp(new Canvas(t, peak.x, peak.z, minX, minZ, maxX, maxZ, out));
    }

    private static int top(Canvas c, int x, int z) {
        return c.terrain.sample(c.cx + x, c.cz + z).surface + 1;
    }

    private static void farm(Canvas c) {
        for (int x = -FARM; x <= FARM; x++)
            for (int z = -FARM; z <= FARM; z++) {
                if (!c.sees(x, z)) continue;
                var col = c.terrain.sample(c.cx + x, c.cz + z);
                if (col.hasWater()) continue;
                int g = col.surface + 1;
                for (int y = g; y <= g + 16; y++) c.set(x, y, z, "minecraft:air");
                int ax = Math.abs(x), az = Math.abs(z);
                c.set(x, g - 1, z, "minecraft:grass_block");
                if (ax <= 2 || az <= 2) { // estradas em cruz
                    if (ax <= 1 || az <= 1) c.set(x, g - 1, z, "minecraft:dirt_path");
                    else if (hash(x, z, 1) < 200) c.set(x, g, z, "minecraft:poppy");
                    continue;
                }
                if (ax > 44 || az > 44) { // cerca viva de flores
                    if (hash(x, z, 2) < 300) c.set(x, g, z, hash(x, z, 3) < 500 ? "minecraft:cornflower" : "minecraft:short_grass");
                    continue;
                }
                if (ax == 44 || az == 44 || ax == 5 || az == 5) {
                    c.set(x, g, z, "minecraft:oak_fence");
                    if ((x + z) % 11 == 0) c.set(x, g + 1, z, "minecraft:lantern");
                    continue;
                }
                if (ax < 5 || az < 5) continue;
                if (x < 0 && z < 0) continue; // quintal da casa e pomar
                if (x > 0 && z > 0) { // lavanda em fileiras
                    if (x % 3 != 0) c.set(x, g, z, "minecraft:allium");
                    else c.set(x, g - 1, z, "minecraft:coarse_dirt");
                } else if (Math.floorMod(x, 9) == 0) {
                    // Laje alagada: molha a terra sem escorrer.
                    c.set(x, g - 1, z, "minecraft:oak_slab[type=top,waterlogged=true]");
                } else {
                    c.set(x, g - 1, z, "minecraft:farmland[moisture=7]");
                    c.set(x, g, z, x > 0 ? "minecraft:wheat[age=7]" : hash(x / 9, 0, 4) < 500 ? "minecraft:carrots[age=7]"
                            : "minecraft:wheat[age=" + (6 + hash(x, z, 5) % 2) + "]");
                }
            }
        house(c, -20, -20);
        for (int x : new int[]{-38, -30, -11})
            for (int z : new int[]{-38, -11}) appleTree(c, x, z);
        appleTree(c, -38, -25);
        scarecrow(c, 23, -23);
        scarecrow(c, -23, 23);
        for (int[] h : new int[][]{{9, -9}, {11, -9}, {9, -11}, {-9, 9}, {-12, 10}}) {
            if (!c.near(h[0], h[1], 1)) continue;
            int g = top(c, h[0], h[1]);
            c.set(h[0], g, h[1], "minecraft:hay_block");
            if (h[0] == 9 && h[1] == -9) c.set(h[0], g + 1, h[1], "minecraft:hay_block");
        }
        for (int z = 14; z <= 30; z += 8) if (c.near(47, z, 1)) {
            int g = top(c, 47, z);
            c.set(47, g, z, "minecraft:oak_fence");
            c.set(47, g + 1, z, "minecraft:bee_nest[facing=west,honey_level=5]");
        }
        well(c, 8, 8);
    }

    private static void house(Canvas c, int cx, int cz) {
        if (!c.near(cx, cz, 10)) return;
        int g = top(c, cx, cz);
        for (int x = -6; x <= 6; x++)
            for (int z = -4; z <= 4; z++) {
                boolean wall = Math.abs(x) == 6 || Math.abs(z) == 4;
                for (int y = -4; y < 0; y++) c.set(cx + x, g + y, cz + z, "minecraft:cobblestone");
                for (int y = 0; y < 4; y++) {
                    boolean post = wall && (Math.abs(x) == 6 && Math.abs(z) == 4 || Math.abs(x) == 2 && Math.abs(z) == 4);
                    String id = post ? "minecraft:oak_log" : wall ? "minecraft:white_terracotta" : "minecraft:air";
                    if (wall && !post && (y == 1 || y == 2) && (Math.abs(x) == 4 || Math.abs(x) == 6 && Math.abs(z) < 2))
                        id = "minecraft:glass_pane";
                    c.set(cx + x, g + y, cz + z, id);
                }
            }
        for (int y = 0; y < 3; y++) c.set(cx, g + y, cz + 4, "minecraft:air");
        for (int i = 0; i <= 5; i++)
            for (int x = -7; x <= 7; x++)
                for (int side : new int[]{-1, 1}) {
                    c.set(cx + x, g + 4 + i, cz + side * (5 - i), "minecraft:hay_block[axis=x]");
                    if (Math.abs(x) == 6 && i < 5) for (int w = -(4 - i); w <= 4 - i; w++)
                        c.set(cx + x, g + 4 + i, cz + w, "minecraft:oak_planks");
                }
        c.set(cx, g + 3, cz, "minecraft:lantern");
        c.set(cx, g + 4, cz, "minecraft:oak_planks");
        c.set(cx - 4, g, cz - 2, "minecraft:chest[facing=south]" + CastleStructures.LOOT + "verden_world:chests/home_village");
        c.set(cx + 4, g, cz - 2, "minecraft:crafting_table");
        c.set(cx + 5, g, cz - 2, "minecraft:furnace[facing=south]");
    }

    private static void appleTree(Canvas c, int x, int z) {
        if (!c.near(x, z, 4)) return;
        int g = top(c, x, z);
        for (int y = 0; y < 5; y++) c.set(x, g + y, z, "minecraft:oak_log");
        for (int dx = -3; dx <= 3; dx++)
            for (int dy = -2; dy <= 2; dy++)
                for (int dz = -3; dz <= 3; dz++) {
                    if (dx * dx + dz * dz + dy * dy * 2 > 10 || dx == 0 && dz == 0 && dy < 1) continue;
                    c.set(x + dx, g + 5 + dy, z + dz, hash(x + dx + dy * 13, z + dz, 6) < 220
                            ? "minecraft:flowering_azalea_leaves" : "minecraft:oak_leaves");
                }
    }

    private static void scarecrow(Canvas c, int x, int z) {
        if (!c.near(x, z, 2)) return;
        int g = top(c, x, z);
        c.set(x, g - 1, z, "minecraft:dirt");
        c.set(x, g, z, "minecraft:oak_fence");
        c.set(x, g + 1, z, "minecraft:hay_block");
        c.set(x - 1, g + 1, z, "minecraft:oak_fence");
        c.set(x + 1, g + 1, z, "minecraft:oak_fence");
        c.set(x, g + 2, z, "minecraft:carved_pumpkin[facing=south]");
    }

    private static void well(Canvas c, int cx, int cz) {
        if (!c.near(cx, cz, 2)) return;
        int g = top(c, cx, cz);
        for (int x = -1; x <= 1; x++)
            for (int z = -1; z <= 1; z++) {
                for (int y = -3; y <= 0; y++)
                    c.set(cx + x, g + y, cz + z, x == 0 && z == 0 && y > -3 ? "minecraft:water" : "minecraft:cobblestone");
                if (x != 0 && z != 0) {
                    c.set(cx + x, g + 1, cz + z, "minecraft:oak_fence");
                    c.set(cx + x, g + 2, cz + z, "minecraft:oak_fence");
                }
                c.set(cx + x, g + 3, cz + z, "minecraft:spruce_slab");
            }
    }

    /** Acampamento abandonado na neve: barracas rasgadas, fogueira apagada, trenó e o marco da capitã. */
    private static void camp(Canvas c) {
        for (int[] tent : new int[][]{{-10, -4}, {8, -8}, {9, 9}}) tent(c, tent[0], tent[1]);
        if (c.near(0, 0, 3)) {
            int g = top(c, 0, 0);
            c.set(0, g, 0, "minecraft:campfire[lit=false]");
            c.set(2, top(c, 2, 0), 0, "minecraft:stripped_spruce_log[axis=z]");
            c.set(-2, top(c, -2, 1), 1, "minecraft:barrel[facing=up]");
        }
        // Marco de pedras com mastro e bandeira, visível de longe.
        if (c.near(0, -14, 6)) {
            int g = top(c, 0, -14);
            for (int x = -2; x <= 2; x++)
                for (int z = -2; z <= 2; z++)
                    for (int y = -4; y <= 3 - Math.max(Math.abs(x), Math.abs(z)); y++)
                        c.set(x, g + y, -14 + z, hash(x + y, z, 7) < 400 ? "minecraft:mossy_cobblestone" : "minecraft:cobblestone");
            for (int y = 4; y <= 14; y++) c.set(0, g + y, -14, "minecraft:spruce_fence");
            c.set(0, g + 15, -14, "minecraft:soul_lantern");
            for (int x = 1; x <= 6; x++)
                for (int y = 10; y <= 13; y++)
                    if (x < 5 || (x + y) % 2 == 0) c.set(x, g + y - x / 3, -14, y == 11 ? "minecraft:white_wool" : "minecraft:blue_wool");
        }
        if (c.near(-6, 10, 4)) {
            for (int x = -9; x <= -4; x++) {
                c.set(x, top(c, x, 9), 9, "minecraft:spruce_slab");
                c.set(x, top(c, x, 11), 11, "minecraft:spruce_slab");
            }
            c.set(-7, top(c, -7, 10), 10, "minecraft:chest[facing=south]" + CastleStructures.LOOT + "verden_world:chests/curios");
            c.set(-5, top(c, -5, 10), 10, "minecraft:barrel[facing=up]");
        }
    }

    private static void tent(Canvas c, int cx, int cz) {
        if (!c.near(cx, cz, 5)) return;
        int g = top(c, cx, cz);
        for (int z = -3; z <= 3; z++)
            for (int x = -3; x <= 3; x++)
                for (int y = -4; y < 0; y++) c.set(cx + x, g + y, cz + z, "minecraft:snow_block");
        for (int z = -3; z <= 3; z++)
            for (int i = 0; i <= 3; i++)
                for (int side : new int[]{-1, 1}) {
                    if (hash(cx + i * side, cz + z, 8) < 170) continue; // rasgos
                    c.set(cx + side * (3 - i), g + i, cz + z, Math.floorMod(z, 3) == 0 ? "minecraft:white_wool" : "minecraft:blue_wool");
                }
        for (int x = -2; x <= 2; x++) c.set(cx + x, g, cz - 3, "minecraft:snow_block");
        c.set(cx, g, cz - 1, "minecraft:barrel[facing=up]");
    }
}
