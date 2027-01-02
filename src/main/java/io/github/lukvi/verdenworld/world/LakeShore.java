package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * A beira do Lago Ged em toda a volta: lírios e plantas na água rasa, capim alto e flores na
 * margem, salgueiros debruçados e, na ponta norte, um trapiche de pescador com um barco a remo.
 */
public final class LakeShore {
    private LakeShore() { }

    /** Caixa em volta do marco que contém o lago inteiro (o marco fica perto da margem norte). */
    private static final int SIDE = 1800, NORTH = 700, SOUTH = 2700;

    private static VerdenTerrain cachedFor;
    private static int[] cached;

    /** {x, z} do primeiro ponto seco ao norte do marco, onde fica o trapiche; ou null. */
    public static synchronized int[] dock(VerdenTerrain t) {
        if (cachedFor == t) return cached;
        Location at = t.byId.get("lago_ged");
        cached = null;
        if (at != null) for (int z = at.z; z > at.z - 2000; z -= 2)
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

    private static boolean inBox(Location at, int minX, int minZ, int maxX, int maxZ, int pad) {
        return at != null && maxX >= at.x - SIDE - pad && minX <= at.x + SIDE + pad
                && maxZ >= at.z - NORTH - pad && minZ <= at.z + SOUTH + pad;
    }

    private static boolean lakeAround(VerdenTerrain t, int x, int z, int d) {
        return t.sample(x + d, z).lake || t.sample(x - d, z).lake || t.sample(x, z + d).lake || t.sample(x, z - d).lake;
    }

    private static boolean dryAround(VerdenTerrain t, int x, int z, int d) {
        return !t.sample(x + d, z).hasWater() || !t.sample(x - d, z).hasWater()
                || !t.sample(x, z + d).hasWater() || !t.sample(x, z - d).hasWater();
    }

    /** Vegetação; quem coloca só ocupa ar ou capim sobre terra, ou água no caso das submersas. */
    public static void plants(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location at = t.byId.get("lago_ged");
        if (!inBox(at, minX, minZ, maxX, maxZ, 8)) return;
        Trees.Sink o = (x, y, z, id) -> {
            if (x >= minX && x <= maxX && z >= minZ && z <= maxZ) out.set(x, y, z, id);
        };
        int[] dock = dock(t);
        trees(t, at, minX, minZ, maxX, maxZ, dock, o);
        Column c = new Column();
        for (int x = minX; x <= maxX; x++)
            for (int z = minZ; z <= maxZ; z++) {
                if (dock != null && Math.abs(x - dock[0]) <= 6 && z > dock[1] - 8 && z < dock[1] + 26) continue;
                t.sample(x, z, c);
                if (c.sea || c.river) continue;
                if (c.lake) water(t, o, x, z, c.surface, c.water);
                else if (!c.hasWater() && lakeAround(t, x, z, 18)) bank(t, o, x, z, c.surface);
            }
    }

    private static void water(VerdenTerrain t, Trees.Sink o, int x, int z, int bed, int level) {
        if (bed >= level - 1 || !dryAround(t, x, z, 14)) return;
        int h = hash(x, z, 1);
        if (!dryAround(t, x, z, 5) && hash(x >> 3, z >> 3, 2) < 300 && hash(x, z, 3) < 220)
            o.set(x, level + 1, z, "minecraft:lily_pad");
        if (h < 60 && level - bed >= 2 && level - bed <= 4) {
            o.set(x, bed + 1, z, "minecraft:tall_seagrass[half=lower]");
            o.set(x, bed + 2, z, "minecraft:tall_seagrass[half=upper]");
        } else if (h < 220) o.set(x, bed + 1, z, "minecraft:seagrass");
    }

    private static void bank(VerdenTerrain t, Trees.Sink o, int x, int z, int surface) {
        int y = surface + 1, h = hash(x, z, 4);
        if (lakeAround(t, x, z, 3)) { // tufos altos na linha d'água
            if (hash(x >> 2, z >> 2, 5) < 450 && h < 550) {
                String plant = h < 300 ? "minecraft:tall_grass" : "minecraft:large_fern";
                o.set(x, y, z, plant + "[half=lower]");
                o.set(x, y + 1, z, plant + "[half=upper]");
            }
            return;
        }
        // Manchas redondas de uma cor só.
        int gx = Math.floorDiv(x, 13), gz = Math.floorDiv(z, 13), patch = hash(gx, gz, 6);
        int dx = x - (gx * 13 + 4 + patch % 5), dz = z - (gz * 13 + 4 + patch / 7 % 5);
        if (patch < 600 && dx * dx + dz * dz <= 14 && h < 700 - 40 * (dx * dx + dz * dz)) {
            String[] flowers = {"minecraft:cornflower", "minecraft:oxeye_daisy", "minecraft:allium", "minecraft:poppy",
                    "minecraft:azure_bluet"};
            o.set(x, y, z, flowers[patch % flowers.length]);
        } else if (h < 260) o.set(x, y, z, "minecraft:short_grass");
        else if (h < 290) o.set(x, y, z, "minecraft:fern");
    }

    /** Salgueiros junto à água e bétulas um pouco atrás, numa grade embaralhada. */
    private static void trees(VerdenTerrain t, Location at, int minX, int minZ, int maxX, int maxZ, int[] dock,
                              Trees.Sink o) {
        int step = 17;
        for (int gx = Math.floorDiv(minX - 10, step); gx <= Math.floorDiv(maxX + 10, step); gx++)
            for (int gz = Math.floorDiv(minZ - 10, step); gz <= Math.floorDiv(maxZ + 10, step); gz++) {
                int x = gx * step + hash(gx, gz, 11) % 11, z = gz * step + hash(gx, gz, 12) % 11;
                if (x + 8 < minX || x - 8 > maxX || z + 8 < minZ || z - 8 > maxZ || hash(gx, gz, 13) > 760) continue;
                // O trapiche e a vista dele para o lago ficam livres.
                if (dock != null && Math.abs(x - dock[0]) < 18 && Math.abs(z - dock[1]) < 30) continue;
                Column c = t.sample(x, z);
                if (c.sea || c.hasWater() || c.river || !lakeAround(t, x, z, 22) || lakeAround(t, x, z, 2)) continue;
                if (lakeAround(t, x, z, 8)) IntersectionGarden.willow(o, x, c.surface + 1, z);
                else IntersectionGarden.birch(o, x, c.surface + 1, z);
            }
    }

    /** Trapiche, barco a remo, fogueira e banco, na margem norte. */
    public static void dockside(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int[] d = dock(t);
        if (d == null || maxX < d[0] - 16 || minX > d[0] + 16 || maxZ < d[1] - 16 || minZ > d[1] + 30) return;
        Canvas c = new Canvas(t, d[0], d[1], minX, minZ, maxX, maxZ, out);
        int level = t.sample(d[0], d[1] + 20).water;
        if (level < 0) return;
        int deck = level + 1;
        for (int z = -3; z <= 18; z++)
            for (int x = -1; x <= 1; x++) {
                c.set(x, deck, z, "minecraft:spruce_planks");
                for (int y = deck + 1; y <= deck + 4; y++) c.set(x, y, z, "minecraft:air");
                if (Math.abs(x) == 1 && Math.floorMod(z, 6) == 0)
                    for (int y = level - 5; y < deck; y++) c.set(x, y, z, "minecraft:spruce_log");
            }
        for (int x : new int[]{-1, 1}) {
            c.set(x, deck + 1, 18, "minecraft:spruce_fence");
            c.set(x, deck + 2, 18, "minecraft:lantern");
        }
        c.set(1, deck + 1, 8, "minecraft:barrel[facing=up]");
        rowboat(c, 4, level, 13);
        int g = t.sample(d[0] - 7, d[1] - 5).surface + 1;
        c.set(-7, g, -5, "minecraft:campfire[lit=true]");
        for (int z = -6; z <= -4; z++) c.set(-10, t.sample(d[0] - 10, d[1] + z).surface + 1, z,
                "minecraft:spruce_stairs[facing=west]");
        c.set(-7, t.sample(d[0] - 7, d[1] - 9).surface + 1, -9, "minecraft:barrel[facing=up]");
    }

    /** Casco raso de tábuas, banco no meio e remos apoiados. */
    private static void rowboat(Canvas c, int cx, int level, int cz) {
        for (int z = -3; z <= 3; z++) {
            int half = Math.abs(z) == 3 ? 0 : 1;
            for (int x = -half; x <= half; x++) c.set(cx + x, level, cz + z, "minecraft:oak_planks");
            if (half == 0) {
                c.set(cx, level + 1, cz + z, "minecraft:oak_slab");
                continue;
            }
            c.set(cx - 2, level + 1, cz + z, "minecraft:oak_trapdoor[facing=west,half=bottom,open=true]");
            c.set(cx + 2, level + 1, cz + z, "minecraft:oak_trapdoor[facing=east,half=bottom,open=true]");
        }
        c.set(cx, level + 1, cz, "minecraft:oak_slab");
        c.set(cx - 2, level + 1, cz, "minecraft:lever[face=floor,facing=west]");
        c.set(cx + 2, level + 1, cz, "minecraft:lever[face=floor,facing=east]");
    }
}
