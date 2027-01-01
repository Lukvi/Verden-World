package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * A natureza em volta do grande lago, como no Prelúdio: água clara com plantas à vista, árvores
 * tomando o caminho e a árvore de tronco acinzentado e folhagem avermelhada onde a dupla descansa.
 * Quem coloca os blocos só ocupa ar (ou capim) sobre terra, e água no caso das plantas submersas:
 * nada aqui corta tronco, cobre rua ou flutua.
 */
public final class IntersectionGarden {
    private IntersectionGarden() { }

    static final int REACH = 110;
    private static final int WATER = 74;
    private static final String LEAVES = "verden_world:folhas_rubras";

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        if (maxX < -REACH || minX > REACH || maxZ < -REACH || minZ > REACH) return;
        Trees.Sink o = (x, y, z, id) -> {
            if (x >= minX && x <= maxX && z >= minZ && z <= maxZ) out.set(x, y, z, id);
        };
        int[] redTree = redTreeSpot(t);
        if (redTree != null) redTree(o, redTree[0], t.surfaceY(redTree[0], redTree[1]) + 1, redTree[1]);
        for (int[] tree : trees(t)) {
            if (tree[0] + 8 < minX || tree[0] - 8 > maxX || tree[1] + 8 < minZ || tree[1] - 8 > maxZ) continue;
            int y = t.surfaceY(tree[0], tree[1]) + 1;
            if (tree[2] == 0) willow(o, tree[0], y, tree[1]);
            else birch(o, tree[0], y, tree[1]);
        }
        Column c = new Column();
        for (int x = Math.max(minX, -REACH); x <= Math.min(maxX, REACH); x++)
            for (int z = Math.max(minZ, -REACH); z <= Math.min(maxZ, REACH); z++) {
                if (x * x + z * z > REACH * REACH) continue;
                t.sample(x, z, c);
                if (c.sea) continue;
                if (c.hasWater()) water(t, o, x, z, c.surface);
                else meadow(t, o, x, z, c.surface);
            }
    }

    private static VerdenTerrain treesOf;
    private static java.util.List<int[]> trees;

    /**
     * {x, z, tipo}: salgueiros (0) a poucos passos da água e bétulas claras (1) mais afastadas, numa
     * grade embaralhada para não parecer pomar. Calculado uma vez por terreno.
     */
    static synchronized java.util.List<int[]> trees(VerdenTerrain t) {
        if (treesOf == t) return trees;
        var found = new java.util.ArrayList<int[]>();
        int[] red = redTreeSpot(t);
        for (int gx = -100; gx <= 100; gx += 17)
            for (int gz = -100; gz <= 100; gz += 17) {
                int x = gx + hash(gx, gz, 11) % 11 - 5, z = gz + hash(gx, gz, 12) % 11 - 5;
                if (x * x + z * z > 104 * 104 || Math.abs(z) < 15) continue;
                if (red != null && Math.abs(x - red[0]) < 20 && Math.abs(z - red[1]) < 18) continue;
                boolean stall = false;
                for (int[] s : IntersectionStructures.STALLS) stall |= Math.abs(x - s[0]) < 13 && Math.abs(z - s[1]) < 12;
                if (stall || !dry(t, x, z) || !dry(t, x - 2, z) || !dry(t, x + 2, z) || !dry(t, x, z - 2)
                        || !dry(t, x, z + 2)) continue;
                boolean nearWater = !dry(t, x + 10, z) || !dry(t, x - 10, z) || !dry(t, x, z + 10) || !dry(t, x, z - 10);
                if (nearWater) found.add(new int[]{x, z, 0});
                else if (hash(x, z, 13) < 420) found.add(new int[]{x, z, 1});
            }
        trees = found;
        treesOf = t;
        return found;
    }

    /** Primeiro ponto da margem oeste com chão firme para a árvore inteira. */
    static int[] redTreeSpot(VerdenTerrain t) {
        for (int[] p : new int[][]{{-56, 20}, {-62, 16}, {-68, 20}, {-72, 14}, {58, 26}})
            if (dry(t, p[0], p[1]) && dry(t, p[0] - 4, p[1] + 4) && dry(t, p[0] + 4, p[1] - 4)) return p;
        return null;
    }

    private static boolean dry(VerdenTerrain t, int x, int z) {
        Column c = t.sample(x, z);
        return !c.sea && !c.hasWater();
    }

    /** Número estável de 0 a 999 por coluna. */
    private static int hash(int x, int z, int salt) {
        long h = x * 341873128712L + z * 132897987541L + salt * 42317861L;
        h ^= h >>> 29;
        h *= 0x9E3779B97F4A7C15L;
        return (int) Math.floorMod(h >>> 33, 1000L);
    }

    /** Lírios à tona perto da margem e plantas no fundo, deixando o meio espelhado. */
    private static void water(VerdenTerrain t, Trees.Sink o, int x, int z, int bed) {
        boolean shallow = !wetAround(t, x, z, 6);
        if (shallow && hash(x, z, 1) < (hash(x >> 3, z >> 3, 2) < 450 ? 260 : 25) && Math.abs(z) > 7)
            o.set(x, WATER + 1, z, "minecraft:lily_pad");
        int h = hash(x, z, 3);
        if (bed >= WATER - 1) return;
        if (h < 180) o.set(x, bed + 1, z, "minecraft:seagrass");
        else if (h < 188) o.set(x, bed + 1, z, "minecraft:sea_pickle[pickles=2,waterlogged=true]");
    }

    /** Se há água em todas as quatro direções a esta distância (ou seja, longe da margem). */
    private static boolean wetAround(VerdenTerrain t, int x, int z, int d) {
        return !dry(t, x + d, z) && !dry(t, x - d, z) && !dry(t, x, z + d) && !dry(t, x, z - d);
    }

    /** Juncos na beira d'água, canteiros de flores em manchas e capim entre eles. */
    private static void meadow(VerdenTerrain t, Trees.Sink o, int x, int z, int surface) {
        // A estrada da ponte e as duas bancas ficam livres.
        if (Math.abs(z) <= 6) return;
        for (int[] s : IntersectionStructures.STALLS)
            if (Math.abs(x - s[0]) <= 9 && Math.abs(z - s[1]) <= 7) return;
        int y = surface + 1, h = hash(x, z, 4);
        boolean bank = !dry(t, x + 1, z) || !dry(t, x - 1, z) || !dry(t, x, z + 1) || !dry(t, x, z - 1);
        if (bank && surface == WATER && h < 380) {
            for (int i = 0; i <= h % 3; i++) o.set(x, y + i, z, "minecraft:sugar_cane");
            return;
        }
        // Canteiros redondos de uma cor só, com centro sorteado em cada quadra de 11 blocos.
        int gx = Math.floorDiv(x, 11), gz = Math.floorDiv(z, 11);
        int patch = hash(gx, gz, 5);
        int dx = x - (gx * 11 + 3 + patch % 5), dz = z - (gz * 11 + 3 + patch / 7 % 5);
        if (patch < 520 && dx * dx + dz * dz <= 13 && h < 720 - 40 * (dx * dx + dz * dz)) {
            String[] flowers = {"minecraft:cornflower", "minecraft:oxeye_daisy", "minecraft:allium",
                    "minecraft:lily_of_the_valley", "minecraft:azure_bluet", "minecraft:poppy"};
            o.set(x, y, z, flowers[patch % flowers.length]);
        } else if (h < 300) o.set(x, y, z, "minecraft:short_grass");
        else if (h < 340) o.set(x, y, z, "minecraft:fern");
        else if (h < 346) {
            o.set(x, y, z, "minecraft:flowering_azalea");
        }
    }

    /** Salgueiro: tronco curto, copa larga e cortinas de folhas quase até o chão. */
    private static void willow(Trees.Sink o, int x, int y, int z) {
        for (int i = 0; i <= 5; i++) o.set(x, y + i, z, "minecraft:oak_wood");
        for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            o.set(x + d[0], y, z + d[1], "minecraft:oak_wood");
            o.set(x + d[0], y + 5, z + d[1], "minecraft:oak_wood");
            o.set(x + 2 * d[0], y + 6, z + 2 * d[1], "minecraft:oak_wood");
        }
        for (int dx = -5; dx <= 5; dx++)
            for (int dz = -5; dz <= 5; dz++) {
                double r = Math.sqrt(dx * dx + dz * dz);
                if (r > 5.3) continue;
                int top = y + 8 - (int) (r * r / 9);
                for (int ly = top - 1; ly <= top; ly++) o.set(x + dx, ly, z + dz, "minecraft:oak_leaves");
                int h = hash(x + dx, z + dz, 6);
                if (r > 2.8 && h < 460)
                    for (int i = 2; i <= 2 + h % 5 && top - i > y; i++) o.set(x + dx, top - i, z + dz, "minecraft:oak_leaves");
            }
    }

    /** Bétula esguia, de copa clara, para quebrar o verde. */
    private static void birch(Trees.Sink o, int x, int y, int z) {
        int height = 7 + hash(x, z, 14) % 4;
        for (int i = 0; i < height; i++) o.set(x, y + i, z, "minecraft:birch_log");
        for (int dy = -3; dy <= 2; dy++) {
            int r = dy >= 1 ? 1 : 2;
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                if (Math.abs(dx) + Math.abs(dz) > r + (dy < 0 ? 1 : 0)) continue;
                if (dx == 0 && dz == 0 && dy < 0) continue;
                if (hash(x + dx + dy * 17, z + dz, 15) < 140) continue;
                o.set(x + dx, y + height - 1 + dy, z + dz, "minecraft:birch_leaves");
            }
        }
    }

    /** A árvore do Prelúdio: tronco cinzento e inclinado, galhos abertos e copa vermelha em nuvens. */
    private static void redTree(Trees.Sink o, int x, int y, int z) {
        String wood = "minecraft:acacia_wood";
        for (int i = 0; i <= 8; i++) {
            int lean = i > 5 ? 1 : 0;
            o.set(x + lean, y + i, z, wood);
            if (i < 6) {
                o.set(x + 1, y + i, z, wood);
                if (i < 3) o.set(x, y + i, z + 1, wood);
            }
        }
        for (int[] root : new int[][]{{-1, 0}, {-2, 0}, {0, -1}, {2, 0}, {3, 1}, {0, 2}, {1, 1}, {-1, 1}}) o.set(x + root[0], y, z + root[1], wood);
        // {x, altura, z} da ponta de cada galho; cada um ganha sua nuvem de folhas.
        int[][] tips = {{-6, 9, -1}, {7, 10, 1}, {0, 9, 6}, {2, 11, -6}, {-3, 12, 4}, {1, 13, 0}};
        for (int[] tip : tips) {
            for (int i = 1; i <= 6; i++) {
                double k = i / 6.0;
                o.set(x + 1 + (int) Math.round((tip[0] - 1) * k), y + 6 + (int) Math.round((tip[1] - 6) * k),
                        z + (int) Math.round(tip[2] * k), wood);
            }
            for (int dx = -4; dx <= 4; dx++) for (int dy = -1; dy <= 2; dy++) for (int dz = -4; dz <= 4; dz++) {
                double d = (dx * dx + dz * dz) / 15.0 + (dy * dy) / (dy < 0 ? 1.6 : 4.5);
                int lx = x + tip[0] + dx, ly = y + tip[1] + 1 + dy, lz = z + tip[2] + dz;
                if (d > 1 || d > 0.7 && hash(lx + ly * 31, lz, 7) < 330) continue;
                o.set(lx, ly, lz, LEAVES);
                if (dy == -1 && d > 0.4 && hash(lx, lz, 8) < 160) {
                    o.set(lx, ly - 1, lz, LEAVES);
                    if (hash(lx, lz, 9) < 400) o.set(lx, ly - 2, lz, LEAVES);
                }
            }
        }
    }
}
