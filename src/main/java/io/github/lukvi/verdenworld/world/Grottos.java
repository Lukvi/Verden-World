package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * As quatro cavernas do mapa: um morro de pedra com a boca voltada para o sul e um salão próprio —
 * gelo aceso na Gelada, a ossada da grande serpente na Órme, jardim luminoso na Fulys e geodo na
 * Frajorn. Os temas são adaptação; o mapa só dá os nomes.
 */
public final class Grottos {
    private Grottos() { }

    private static final int OUTER = 24, INNER = 17, REACH = 36;

    private record Style(String id, String rock, String rock2, String cap, String lining, String lining2,
                         String light, String loot) { }

    private static final Style[] STYLES = {
            new Style("caverna_gelada", "stone", "packed_ice", "snow_block", "packed_ice", "blue_ice",
                    "sea_lantern", "curios"),
            new Style("caverna_orme", "stone", "andesite", "grass_block", "stone", "mossy_cobblestone",
                    "shroomlight", "dungeon"),
            new Style("caverna_fulys", "stone", "mossy_cobblestone", "moss_block", "moss_block", "stone",
                    "ochre_froglight", "cellar"),
            new Style("caverna_frajorn", "deepslate", "tuff", "grass_block", "calcite", "amethyst_block",
                    "pearlescent_froglight", "treasury")};

    private static int hash(int x, int y, int z, int salt) {
        long h = x * 341873128712L + z * 132897987541L + y * 78367L + salt * 42317861L;
        h ^= h >>> 29;
        h *= 0x9E3779B97F4A7C15L;
        return (int) Math.floorMod(h >>> 33, 1000L);
    }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (Style s : STYLES) {
            Location at = t.byId.get(s.id);
            if (at == null || maxX < at.x - REACH || minX > at.x + REACH || maxZ < at.z - REACH || minZ > at.z + REACH)
                continue;
            cave(new Canvas(t, at.x, at.z, minX, minZ, maxX, maxZ, out), s);
        }
    }

    private static String mc(String name) {
        return "minecraft:" + name;
    }

    private static void cave(Canvas c, Style s) {
        int floor = c.terrain.sample(c.cx, c.cz).surface;
        for (int x = -REACH; x <= REACH; x++)
            for (int z = -REACH; z <= REACH; z++) {
                if (!c.sees(x, z)) continue;
                int ground = c.terrain.sample(c.cx + x, c.cz + z).surface;
                double lump = 1 + 0.14 * Math.sin(x / 4.0 + z / 7.0) + 0.10 * Math.cos(z / 3.5 - x / 6.0);
                double r = Math.sqrt(x * x + z * z) / lump;
                int mound = r < OUTER ? (int) Math.round(20 * Math.sqrt(1 - (r * r) / (OUTER * OUTER))) : 0;
                double ri = Math.sqrt(x * x + z * z) / INNER;
                int hall = ri < 1 ? (int) Math.round(11 * Math.sqrt(1 - ri * ri)) : 0;
                // A boca: um corredor que se alarga para fora.
                int half = 4 + Math.max(0, z - 14) / 3;
                int door = z > 6 && Math.abs(x) <= half ? 8 - (x * x) / (half + 2) : 0;
                int open = Math.max(hall, door);
                if (mound > 0) for (int y = Math.min(ground, floor) - 3; y <= floor + mound; y++) {
                    if (y > floor && y <= floor + open) {
                        c.set(x, y, z, "minecraft:air");
                        continue;
                    }
                    boolean skin = y >= floor + mound - 1 && y > floor + 2;
                    boolean wall = open > 0 && y <= floor + open + 2;
                    String rock = skin ? s.cap : wall ? (hash(x, y, z, 1) < 320 ? s.lining2 : s.lining)
                            : hash(x / 3, y / 3, z / 3, 2) < 300 ? s.rock2 : s.rock;
                    c.set(x, y, z, mc(rock));
                }
                // Limpa árvores na frente da boca e em volta do morro.
                else if (z > 10 && Math.abs(x) <= half + 3) for (int y = ground + 1; y <= ground + 14; y++)
                    c.set(x, y, z, "minecraft:air");
                if (open == 0) continue;
                c.set(x, floor, z, mc(hash(x, 0, z, 3) < 250 ? s.lining2 : s.lining));
                if (hall >= 5) {
                    int h = hash(x, 1, z, 4);
                    if (h < 16) c.set(x, floor + hall + 1, z, mc(s.light));
                    else if (h < 75) { // estalactites
                        String spike = s.id.endsWith("gelada") ? "ice" : s.rock;
                        for (int i = 0; i < 1 + h % 3; i++) c.set(x, floor + hall - i, z, mc(spike));
                    }
                }
            }
        // Duas luzes marcando a entrada.
        for (int x : new int[]{-6, 6}) {
            int g = c.terrain.sample(c.cx + x, c.cz + 24).surface + 1;
            for (int y = 0; y < 3; y++) c.set(x, g + y, 24, "minecraft:cobblestone_wall");
            c.set(x, g + 3, 24, mc(s.light));
        }
        switch (s.id) {
            case "caverna_gelada" -> ice(c, floor);
            case "caverna_orme" -> serpent(c, floor);
            case "caverna_fulys" -> garden(c, floor);
            default -> geode(c, floor);
        }
        c.set(0, floor + 1, -13, "minecraft:chest[facing=south]" + CastleStructures.LOOT + "verden_world:chests/" + s.loot);
    }

    private static void ice(Canvas c, int floor) {
        for (int x = -12; x <= 12; x++)
            for (int z = -12; z <= 12; z++)
                if (x * x + z * z < 110 && hash(x, 2, z, 5) < 130) {
                    c.set(x, floor, z, "minecraft:ice");
                    c.set(x, floor - 1, z, "minecraft:sea_lantern");
                }
        for (int[] k : new int[][]{{0, -2, 9}, {-9, 2, 6}, {8, -6, 7}, {9, 5, 4}, {-7, -9, 5}})
            for (int y = 1; y <= k[2]; y++) {
                c.set(k[0], floor + y, k[1], y % 3 == 2 ? "minecraft:sea_lantern" : "minecraft:blue_ice");
                if (y <= k[2] / 2) for (int[] n : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}})
                    c.set(k[0] + n[0], floor + y, k[1] + n[1], "minecraft:packed_ice");
            }
    }

    /** Espiral de vértebras e costelas em volta do salão, com o crânio de frente para a entrada. */
    private static void serpent(Canvas c, int floor) {
        for (int i = 0; i <= 150; i++) {
            double a = Math.PI / 2 + i * 0.052, r = 12 - i * 0.045;
            int x = (int) Math.round(Math.cos(a) * r), z = (int) Math.round(Math.sin(a) * r);
            c.set(x, floor + 1, z, "minecraft:bone_block");
            if (i % 9 == 0 && i < 132) {
                int ox = (int) Math.round(Math.cos(a)), oz = (int) Math.round(Math.sin(a));
                for (int side : new int[]{-1, 1}) {
                    c.set(x + side * ox, floor + 1, z + side * oz, "minecraft:bone_block");
                    c.set(x + side * ox * 2, floor + 2, z + side * oz * 2, "minecraft:bone_block");
                    c.set(x + side * ox * 2, floor + 3, z + side * oz * 2, "minecraft:bone_block");
                    c.set(x + side * ox, floor + 4, z + side * oz, "minecraft:bone_block");
                }
                c.set(x, floor + 4, z, "minecraft:bone_block");
            }
        }
        for (int x = -2; x <= 2; x++)
            for (int y = 1; y <= 4; y++)
                for (int z = 9; z <= 13; z++) {
                    if (y == 4 && (Math.abs(x) == 2 || z == 13) || y == 2 && z == 13 && Math.abs(x) < 2) continue;
                    c.set(x, floor + y, z, "minecraft:bone_block");
                }
        c.set(-1, floor + 3, 13, "minecraft:shroomlight");
        c.set(1, floor + 3, 13, "minecraft:shroomlight");
        for (int x = -3; x <= 3; x++)
            for (int z = -3; z <= 3; z++)
                if (x * x + z * z <= 9) c.set(x, floor + 1, z, hash(x, 3, z, 6) < 300 ? "minecraft:raw_gold_block" : "minecraft:gravel");
    }

    private static void garden(Canvas c, int floor) {
        for (int x = -12; x <= 12; x++)
            for (int z = -12; z <= 12; z++) {
                double r = Math.sqrt(x * x + z * z);
                if (r < 6) { // lagoa funda com luz no leito
                    c.set(x, floor, z, "minecraft:water");
                    c.set(x, floor - 1, z, hash(x, 4, z, 7) < 120 ? "minecraft:ochre_froglight" : "minecraft:clay");
                    if (hash(x, 5, z, 8) < 130) c.set(x, floor + 1, z, "minecraft:lily_pad");
                } else if (r < 7.2) c.set(x, floor, z, "minecraft:moss_block");
                else if (r < 12 && hash(x, 6, z, 9) < 260)
                    c.set(x, floor + 1, z, hash(x, 7, z, 10) < 120 ? "minecraft:flowering_azalea" : "minecraft:moss_carpet");
                if (r < 14 && hash(x, 8, z, 11) < 55) {
                    int top = (int) Math.round(11 * Math.sqrt(1 - (r * r) / (INNER * INNER)));
                    int length = 2 + hash(x, 9, z, 12) % 4;
                    for (int i = 0; i < length; i++)
                        c.set(x, floor + top - i, z, i == length - 1 ? "minecraft:cave_vines[berries=true]"
                                : "minecraft:cave_vines_plant[berries=true]");
                }
            }
    }

    private static void geode(Canvas c, int floor) {
        for (int[] k : new int[][]{{0, -1, 10, 3}, {-9, -4, 6, 2}, {8, -7, 7, 2}, {10, 4, 5, 1}, {-10, 6, 4, 1}})
            for (int y = 1; y <= k[2]; y++) {
                int r = Math.max(0, k[3] - y * (k[3] + 1) / k[2]);
                for (int x = -r; x <= r; x++)
                    for (int z = -r; z <= r; z++)
                        if (Math.abs(x) + Math.abs(z) <= r)
                            c.set(k[0] + x, floor + y, k[1] + z, y % 4 == 3 && x == 0 && z == 0
                                    ? "minecraft:pearlescent_froglight" : "minecraft:amethyst_block");
                c.set(k[0], floor + k[2] + 1, k[1], "minecraft:amethyst_cluster[facing=up]");
            }
        for (int x = -14; x <= 14; x++)
            for (int z = -14; z <= 14; z++)
                if (x * x + z * z < 196 && hash(x, 10, z, 13) < 60) {
                    c.set(x, floor, z, "minecraft:amethyst_block");
                    c.set(x, floor + 1, z, "minecraft:amethyst_cluster[facing=up]");
                }
    }
}
