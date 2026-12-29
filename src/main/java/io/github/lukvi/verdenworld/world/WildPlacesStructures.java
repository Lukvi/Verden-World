package io.github.lukvi.verdenworld.world;

import static io.github.lukvi.verdenworld.world.CastleStructures.LOOT;

/**
 * Lugares selvagens e de trabalho. Dos livros: Karamarraw é uma ilha de árvores colossais de troncos
 * retorcidos e raízes expostas, rochas escuras como muralhas, colinas imensas, um rio que vira
 * cachoeira e restos de marinheiros; as minas de Yettus têm cabanas rústicas e uma grande abertura no
 * coração do deserto. Medidas, posições e o interior da mina são adaptações de gameplay.
 */
final class WildPlacesStructures {
    private WildPlacesStructures() { }

    private static final String AIR = "minecraft:air";

    // ------------------------------------------------------------------ Karamarraw

    private static final String SAILOR = "verden_world:restos_marinheiro", SOLDIER = "verden_world:restos_soldado",
            OLD = "verden_world:ossada_antiga";

    /**
     * Onde se desembarca: a praia do mapa na costa norte, de frente para o continente. A linha da água
     * fica logo ao norte deste ponto, relativo ao centro da ilha.
     */
    static final int COVE_Z = -9046;

    static void karamarraw(Canvas c, int base) {
        waterfall(c, base);
        rockWalls(c);
        // Os enviados para cá: ossos, roupas e utensílios, sobretudo ao pé das árvores.
        int[][] camps = {{-24, 30}, {38, 12}, {-84, -20}, {14, 74}, {-96, 58}, {46, -30}, {60, 66}, {-86, 104},
                {52, -58}, {-110, -12}, {16, -130}, {-170, 140}, {120, 190}, {-200, -30}};
        for (int i = 0; i < camps.length; i++) remains(c, camps[i][0], camps[i][1], i);
        for (int gx = -22; gx <= 22; gx++)
            for (int gz = -22; gz <= 22; gz++) {
                int roll = CityStructures.mix(gx, gz);
                int x = gx * 17 + roll % 9 - 4, z = gz * 17 + (roll >> 4) % 9 - 4;
                double r = Math.hypot(x, z);
                // O Círculo de Razor, a clareira e a água da cachoeira ficam abertos.
                if (Math.hypot(x - 100, z) < 52 || r < 46 || r > 280 || Math.abs(x) < 30 && z < -20 && z > -112
                        || !c.near(x, z, 14)) continue;
                // Antes da árvore: na geração, o primeiro bloco colocado prevalece.
                if (roll % 5 == 0) {
                    bones(c, x - 2, z + 1, roll);
                    bones(c, x + 3, z - 2, roll >> 3);
                    bones(c, x + 1, z + 3, roll >> 6);
                }
                colossalTree(c, x, z, roll);
            }
    }

    private static void colossalTree(Canvas c, int x, int z, int roll) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        int height = 13 + (roll >> 8) % 11, leanX = (roll >> 12) % 3 - 1, leanZ = (roll >> 14) % 3 - 1;
        String log = (roll & 1) == 0 ? "minecraft:dark_oak_log[axis=y]" : "minecraft:mangrove_log[axis=y]";
        int tx = x, tz = z;
        for (int y = -2; y <= height; y++) {
            // O tronco se torce a cada poucos blocos.
            if (y > 2 && y % 5 == 0) { tx += leanX; tz += leanZ; }
            for (int dx = 0; dx <= 1; dx++)
                for (int dz = 0; dz <= 1; dz++) c.set(tx + dx, g + y, tz + dz, log);
        }
        for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            int reach = 2 + (roll >> (d[0] + d[1] + 3)) % 3;
            for (int i = 1; i <= reach; i++) {
                int rx = x + d[0] * (i + (d[0] > 0 ? 1 : 0)), rz = z + d[1] * (i + (d[1] > 0 ? 1 : 0));
                int under = c.ground(rx, rz);
                if (under != Integer.MIN_VALUE) c.set(rx, under, rz, "minecraft:mangrove_roots");
            }
        }
        int wide = 5 + (roll >> 6) % 3;
        for (int dx = -wide; dx <= wide; dx++)
            for (int dz = -wide; dz <= wide; dz++)
                for (int dy = -1; dy <= 3; dy++)
                    if (dx * dx + dz * dz + dy * dy * 4 <= wide * wide)
                        c.set(tx + dx, g + height + dy, tz + dz, "minecraft:dark_oak_leaves[persistent=true]");
    }

    private static void bones(Canvas c, int x, int z, int roll) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        int kind = Math.floorMod(roll >> 2, 8);
        c.set(x, g, z, kind < 3 ? SAILOR : kind < 5 ? SOLDIER : OLD);
    }

    /** A enseada do norte: rochas em volta da praia, o bote destroçado e o acampamento de quem não voltou. */
    static void cove(Canvas c) {
        // Muralhas de rocha dos dois lados, com a passagem para a mata no meio.
        for (int i = 0; i < 9; i++) {
            for (int side : new int[]{-1, 1}) {
                int x = side * (58 + (i % 3) * 5), z = COVE_Z + 6 + i * 11;
                if (c.near(x, z, 9)) rock(c, x, z, shoreY(c, x, z), 4 + i % 4, 8 + (i * 5) % 11);
            }
            int x = -52 + i * 13, z = COVE_Z + 112 + (i * 7) % 9;
            if (Math.abs(x) > 9 && c.near(x, z, 9)) rock(c, x, z, shoreY(c, x, z), 5, 7 + i % 6);
        }
        int z = COVE_Z + 24;
        int g = shoreY(c, 20, z);
        if (g != Integer.MIN_VALUE) {
            for (int i = -6; i <= 6; i++) {
                int half = 2 - Math.abs(i) / 3;
                if (i == 1 || i == 2) continue;
                for (int s = -half; s <= half; s++) c.set(20 + i, g - 1, z + s, "minecraft:spruce_planks");
                c.set(20 + i, g, z - half - 1, "minecraft:spruce_stairs[facing=south]");
                if (i % 3 != 0) c.set(20 + i, g, z + half + 1, "minecraft:spruce_stairs[facing=north]");
            }
            for (int i = 0; i < 7; i++) c.set(12 + i, g, z + 6, "minecraft:spruce_log[axis=x]");
            c.set(22, g, z, "minecraft:barrel[facing=up]");
            c.set(18, g, z, SAILOR);
        }
        int camp = shoreY(c, -10, z);
        if (camp != Integer.MIN_VALUE) {
            c.set(-10, camp, z, "minecraft:campfire[lit=false]");
            for (int dz = -2; dz <= 2; dz++) {
                for (int side : new int[]{-2, 2}) c.set(-18 + side, camp, z + dz, "minecraft:brown_wool");
                for (int side : new int[]{-1, 1}) c.set(-18 + side, camp + 1, z + dz, "minecraft:brown_wool");
                c.set(-18, camp + 2, z + dz, "minecraft:brown_wool");
            }
            c.set(-18, camp, z, "minecraft:chest[facing=east]" + LOOT + "verden_world:chests/curios");
        }
        int[][] beach = {{-6, 2}, {-13, -4}, {-4, -3}, {30, 3}, {9, -6}, {44, -2}, {-32, 4}, {3, 40}, {-24, 56}, {18, 72}};
        for (int i = 0; i < beach.length; i++) {
            int x = beach[i][0], at = z + beach[i][1], y = shoreY(c, x, at);
            if (y != Integer.MIN_VALUE) c.set(x, y, at, i % 2 == 0 ? SAILOR : SOLDIER);
        }
    }

    /** Parede de rocha negra ao norte, com o rio despencando num poço. */
    private static void waterfall(Canvas c, int base) {
        int water = base - 2;
        for (int x = -22; x <= 22; x++) {
            int edge = Math.abs(x);
            int top = base + 24 - edge * edge / 30 + Math.floorMod(x * 7, 3);
            for (int z = -96; z <= -76; z++) {
                int g = c.ground(x, z);
                if (g == Integer.MIN_VALUE) continue;
                boolean river = edge <= 3 && z >= -90;
                int cap = river ? base + 20 : top - Math.max(0, -86 - z);
                for (int y = Math.min(g, base) - 2; y <= cap; y++)
                    c.set(x, y, z, Math.floorMod(x + y * 3 + z, 6) == 0 ? "minecraft:blackstone" : "minecraft:deepslate");
                if (river) c.set(x, base + 21, z, "minecraft:water");
            }
            if (edge <= 3) for (int y = water; y <= base + 21; y++) c.set(x, y, -75, "minecraft:water");
        }
        for (int x = -16; x <= 16; x++)
            for (int z = -74; z <= -44; z++) {
                double d = Math.hypot(x, (z + 60) * 1.1);
                if (d > 17) continue;
                c.set(x, water - 2, z, "minecraft:gravel");
                for (int y = water - 1; y <= water; y++) c.set(x, y, z, d <= 14.5 ? "minecraft:water" : "minecraft:blackstone");
                int g = c.ground(x, z);
                for (int y = water + 1; y <= Math.max(base + 3, g); y++) c.set(x, y, z, AIR);
            }
    }

    /** Rochas imensas e escuras, erguidas como muralhas naturais em volta da clareira. */
    private static void rockWalls(Canvas c) {
        for (int i = 0; i < 22; i++) {
            double a = i * Math.PI / 11;
            // Passagens a norte, sul, leste e oeste.
            if (i == 5 || i == 0 || i == 11 || i >= 15 && i <= 18) continue;
            int x = (int) Math.round(54 * Math.cos(a)), z = (int) Math.round(54 * Math.sin(a));
            if (!c.near(x, z, 9)) continue;
            rock(c, x, z, c.ground(x, z), 4 + i % 3, 7 + (i * 5) % 8);
        }
    }

    /**
     * Chão da praia: o mapa marca esta faixa como mar, mas o terreno já está acima da água, então
     * {@link Canvas#ground} não serve aqui.
     */
    private static int shoreY(Canvas c, int x, int z) {
        var column = c.terrain.sample(c.cx + x, c.cz + z);
        return column.hasWater() ? Integer.MIN_VALUE : column.surface + 1;
    }

    private static void rock(Canvas c, int x, int z, int g, int radius, int height) {
        if (g == Integer.MIN_VALUE) return;
        for (int dx = -radius; dx <= radius; dx++)
            for (int dz = -radius; dz <= radius; dz++) {
                int top = height - (dx * dx + dz * dz) * height / (radius * radius + 3) + Math.floorMod(dx * 3 + dz, 3);
                for (int y = -3; y <= top; y++)
                    c.set(x + dx, g + y, z + dz, Math.floorMod(dx + y * 2 + dz * 3, 5) == 0
                            ? "minecraft:basalt[axis=y]" : "minecraft:blackstone");
            }
    }

    /** Onde alguém caiu: os restos, ossos soltos e o que trazia. */
    private static void remains(Canvas c, int x, int z, int i) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        c.set(x, g, z, i % 2 == 0 ? SAILOR : SOLDIER);
        c.set(x + 1, g, z, OLD);
        c.set(x - 1, g, z + 1, i % 3 == 0 ? SOLDIER : SAILOR);
        c.set(x, g, z - 1, "minecraft:skeleton_skull[rotation=" + (i * 3) % 16 + "]");
        if (i % 3 == 0) c.set(x + 2, g, z + 1, "minecraft:chest[facing=south]" + LOOT + "verden_world:chests/curios");
        else if (i % 3 == 1) c.set(x + 2, g, z, "minecraft:barrel[facing=up]");
    }

    // ------------------------------------------------------------------ Minas de Yettus

    static void yettus(Canvas c, int base) {
        galleries(c, base);
        // O corte na encosta que leva à boca da mina, na face da serra.
        c.fill(-6, base - 1, -53, 6, base - 1, -26, "minecraft:coarse_dirt");
        for (int x = -6; x <= 6; x++)
            for (int z = -53; z <= -26; z++) {
                if (!c.sees(x, z)) continue;
                int top = c.ground(x, z);
                for (int y = x == 0 ? base + 1 : base; y <= top; y++) c.set(x, y, z, AIR);
            }
        // Moldura de madeira na grande abertura.
        for (int x : new int[]{-6, 6}) c.fill(x, base, -54, x, base + 8, -54, "minecraft:stripped_dark_oak_log[axis=y]");
        c.fill(-7, base + 9, -54, 7, base + 9, -54, "minecraft:stripped_dark_oak_log[axis=x]");
        for (int x : new int[]{-5, 5}) c.set(x, base + 8, -54, "minecraft:lantern[hanging=true]");
        for (int z = -112; z <= 24; z++) c.set(0, base, z, "minecraft:rail[shape=north_south]");
        // Montes de rocha extraída e carros de minério junto à boca.
        for (int[] p : new int[][]{{-18, -30}, {17, -34}, {-24, -12}, {26, -16}}) heap(c, p[0], p[1], p[0] > 0);
        // Cabanas dos mineiros, poço e vigias de Flerin.
        for (int[] p : new int[][]{{-34, 12}, {-34, 30}, {-34, 48}, {34, 12}, {34, 30}, {34, 48}, {-54, 22}, {54, 40}})
            KingdomStructures.house(c, p[0], p[1], 5, 4, 3, KingdomStructures.EAST);
        for (int x : new int[]{-58, 58})
            for (int z : new int[]{-42, 66}) {
                int g = c.ground(x, z);
                if (g != Integer.MIN_VALUE) KingdomStructures.tower(c, x, z, g, 3, 11, "minecraft:smooth_sandstone");
            }
        int g = c.ground(0, 34);
        if (g != Integer.MIN_VALUE) {
            for (int x = -2; x <= 2; x++)
                for (int z = 32; z <= 36; z++)
                    if (Math.abs(x) == 2 || z == 32 || z == 36) c.set(x + 9, g, z, "minecraft:cut_sandstone");
                    else c.set(x + 9, g - 1, z, "minecraft:water");
        }
    }

    /** Túnel principal, duas galerias laterais e o salão do veio, escavados dentro da serra. */
    private static void galleries(Canvas c, int base) {
        room(c, base, -3, -112, 3, -52, 6);
        room(c, base, -30, -76, -4, -72, 4);
        room(c, base, 4, -96, 30, -92, 4);
        room(c, base, -10, -126, 10, -110, 7);
        for (int z = -58; z >= -106; z -= 8) {
            for (int x : new int[]{-3, 3}) c.fill(x, base, z, x, base + 4, z, "minecraft:spruce_log[axis=y]");
            c.fill(-2, base + 5, z, 2, base + 5, z, "minecraft:spruce_log[axis=x]");
            c.set(0, base + 4, z, "minecraft:lantern[hanging=true]");
        }
        for (int x : new int[]{-28, -16}) c.set(x, base + 3, -74, "minecraft:lantern[hanging=true]");
        for (int x : new int[]{16, 28}) c.set(x, base + 3, -94, "minecraft:lantern[hanging=true]");
        for (int x : new int[]{-8, 8}) for (int z : new int[]{-124, -112}) c.set(x, base, z, "minecraft:lantern");
        c.set(-29, base, -74, "minecraft:chest[facing=east]" + LOOT + "verden_world:chests/cellar");
        c.set(29, base, -94, "minecraft:barrel[facing=up]");
        c.set(9, base, -125, "minecraft:chest[facing=south]" + LOOT + "verden_world:chests/treasury");
        // Os veios nas paredes.
        String[] ores = {"minecraft:iron_ore", "minecraft:gold_ore", "minecraft:coal_ore", "minecraft:copper_ore",
                "minecraft:amethyst_block"};
        for (int x = -31; x <= 31; x++)
            for (int z = -127; z <= -58; z++)
                for (int y = base; y <= base + 7; y++) {
                    int roll = CityStructures.mix(x * 31 + y, z);
                    if (roll % 4 == 0 && !hollow(x, y - base, z) && (hollow(x + 1, y - base, z) || hollow(x - 1, y - base, z)
                            || hollow(x, y - base, z + 1) || hollow(x, y - base, z - 1)))
                        c.set(x, y, z, ores[(roll >> 3) % ores.length]);
                }
    }

    private static boolean hollow(int x, int y, int z) {
        return in(x, y, z, -3, -112, 3, -52, 6) || in(x, y, z, -30, -76, -4, -72, 4)
                || in(x, y, z, 4, -96, 30, -92, 4) || in(x, y, z, -10, -126, 10, -110, 7);
    }

    private static boolean in(int x, int y, int z, int x0, int z0, int x1, int z1, int height) {
        return x >= x0 && x <= x1 && z >= z0 && z <= z1 && y >= 0 && y < height;
    }

    /** Piso e vão livre. */
    private static void room(Canvas c, int base, int x0, int z0, int x1, int z1, int height) {
        c.fill(x0, base - 1, z0, x1, base - 1, z1, "minecraft:coarse_dirt");
        // O trilho e os esteios entram antes do vão: na geração, o primeiro bloco colocado prevalece.
        for (int x = x0; x <= x1; x++)
            for (int z = z0; z <= z1; z++)
                for (int y = base; y < base + height; y++) {
                    boolean rail = x == 0 && y == base && z <= 24 && z >= -112;
                    boolean post = x0 == -3 && (x == -3 || x == 3) && y <= base + 4 && z >= -106 && z <= -58 && (z + 58) % 8 == 0;
                    boolean beam = x0 == -3 && y == base + 5 && z >= -106 && z <= -58 && (z + 58) % 8 == 0;
                    boolean light = y == base + 4 && x == 0 && z >= -106 && z <= -58 && (z + 58) % 8 == 0;
                    if (!rail && !post && !beam && !light) c.set(x, y, z, AIR);
                }
    }

    private static void heap(Canvas c, int x, int z, boolean ore) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        for (int dx = -3; dx <= 3; dx++)
            for (int dz = -3; dz <= 3; dz++)
                for (int y = 0; y <= 3 - (Math.abs(dx) + Math.abs(dz)) / 2; y++)
                    c.set(x + dx, g + y, z + dz, ore && CityStructures.mix(x + dx + y, z + dz) % 4 == 0
                            ? "minecraft:raw_iron_block" : "minecraft:gravel");
    }
}
