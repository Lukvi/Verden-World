package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * O marco do Deserto Yettus: um oásis entre as dunas, colunas de arenito meio soterradas e o pouso
 * das caravanas. Substitui o terreno só em volta do lago, com margens que descem suaves das dunas.
 */
public final class YettusDesert {
    private YettusDesert() { }

    public static final int REACH = 56;
    /** Semieixos do lago. */
    private static final double RX = 17, RZ = 12;

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location at = t.byId.get("deserto_yettus");
        if (at == null || maxX < at.x - REACH || minX > at.x + REACH || maxZ < at.z - REACH || minZ > at.z + REACH)
            return;
        Canvas c = new Canvas(t, at.x, at.z, minX, minZ, maxX, maxZ, out);
        int level = level(t, at.x, at.z);
        oasis(c, level);
        for (int[] p : new int[][]{{-21, -4, 9, 1, 0}, {-16, 11, 7, 1, 1}, {-7, 16, 10, 0, 1}, {9, 16, 8, 0, 1},
                {19, 7, 11, -1, 1}, {22, -5, 7, -1, 0}, {13, -15, 9, -1, -1}, {-14, -14, 8, 1, -1},
                {-25, 7, 6, 1, 1}, {1, -18, 6, 0, -1}, {26, 12, 8, -1, 0}})
            palm(c, p[0], ground(c, level, p[0], p[1]), p[1], p[2], p[3], p[4]);
        colonnade(c);
        camp(c);
        obelisk(c, -36, 18);
    }

    /** Altura da lâmina d'água: um pouco abaixo da média das dunas em volta. */
    public static int level(VerdenTerrain t, int cx, int cz) {
        int sum = 0, n = 0;
        for (int x = -18; x <= 18; x += 9)
            for (int z = -12; z <= 12; z += 6) {
                sum += t.sample(cx + x, cz + z).surface;
                n++;
            }
        return sum / n - 1;
    }

    /** Distância do centro do lago: 1 é a beira; a margem ondula para não parecer compasso. */
    private static double ring(int x, int z) {
        double a = Math.atan2(z, x);
        double wave = 1 + 0.11 * Math.sin(3 * a + 1.3) + 0.06 * Math.sin(5 * a);
        return Math.sqrt(x * x / (RX * RX) + z * z / (RZ * RZ)) / wave;
    }

    private static int hash(int x, int z, int salt) {
        long h = x * 341873128712L + z * 132897987541L + salt * 42317861L;
        h ^= h >>> 29;
        h *= 0x9E3779B97F4A7C15L;
        return (int) Math.floorMod(h >>> 33, 1000L);
    }

    /** Altura do chão depois de escavado: lago, margem em rampa ou a duna original. */
    private static int ground(Canvas c, int level, int x, int z) {
        double r = ring(x, z);
        int surface = c.terrain.sample(c.cx + x, c.cz + z).surface;
        if (r < 1) return level;
        if (r >= 1.9) return surface;
        double k = (r - 1) / 0.9;
        return (int) Math.round(level + (surface - level) * k * k * (3 - 2 * k));
    }

    private static void oasis(Canvas c, int level) {
        for (int x = -36; x <= 36; x++)
            for (int z = -28; z <= 28; z++) {
                double r = ring(x, z);
                if (r >= 1.9 || !c.sees(x, z)) continue;
                int surface = c.terrain.sample(c.cx + x, c.cz + z).surface;
                int top = ground(c, level, x, z);
                for (int y = top + 1; y <= Math.max(surface, top) + 6; y++) c.set(x, y, z, "minecraft:air");
                if (r < 1) {
                    int depth = r < 0.45 ? 4 : r < 0.75 ? 3 : r < 0.9 ? 2 : 1;
                    for (int y = level - depth + 1; y <= level; y++) c.set(x, y, z, "minecraft:water");
                    c.set(x, level - depth, z, hash(x, z, 1) < 250 ? "minecraft:clay" : "minecraft:sand");
                    c.set(x, level - depth - 1, z, "minecraft:sandstone");
                    if (depth >= 2 && hash(x, z, 2) < 130) c.set(x, level - depth + 1, z, "minecraft:seagrass");
                    else if (r > 0.62 && r < 0.93 && hash(x, z, 3) < 70) c.set(x, level + 1, z, "minecraft:lily_pad");
                    continue;
                }
                // Fundação até o terreno antigo, para a margem não ficar oca nem a água vazar.
                for (int y = Math.min(surface, top) - 2; y < top; y++) c.set(x, y, z, "minecraft:sandstone");
                boolean green = r < 1.35 + hash(x >> 2, z >> 2, 4) / 4000.0;
                // Praia clara junto ao verde, que se mistura à areia vermelha das dunas.
                boolean beach = r < 1.5 + hash(x, z, 6) / 4000.0;
                c.set(x, top, z, green ? "minecraft:grass_block" : beach ? "minecraft:sand"
                        : c.terrain.sample(c.cx + x, c.cz + z).topBlock);
                if (!green) continue;
                int h = hash(x, z, 5);
                if (r < 1.09 && h < 300)
                    for (int i = 1; i <= 1 + h % 3; i++) c.set(x, top + i, z, "minecraft:sugar_cane");
                else if (h < 190) c.set(x, top + 1, z, "minecraft:short_grass");
                else if (h < 250) c.set(x, top + 1, z, "minecraft:fern");
                else if (h < 285) c.set(x, top + 1, z, h % 2 == 0 ? "minecraft:poppy" : "minecraft:azure_bluet");
                else if (h < 297) c.set(x, top + 1, z, "minecraft:flowering_azalea");
            }
    }

    /** Tamareira: tronco que se curva para o lado da água e coroa de folhas caídas com cachos. */
    private static void palm(Canvas c, int x, int base, int z, int height, int lx, int lz) {
        if (!c.near(x, z, 9)) return;
        int tx = x, tz = z;
        for (int i = 0; i <= height; i++) {
            if (i == height / 2 || i == height - 2) {
                // Degrau em dois blocos para o tronco não ficar solto na diagonal.
                c.set(tx + lx, base + i, tz, "minecraft:jungle_wood");
                tx += lx;
                c.set(tx, base + i, tz + lz, "minecraft:jungle_wood");
                tz += lz;
            }
            c.set(tx, base + i, tz, "minecraft:jungle_wood");
        }
        int y = base + height;
        c.set(tx, y + 1, tz, "minecraft:jungle_leaves");
        c.set(tx, y + 2, tz, "minecraft:jungle_leaves");
        for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}}) {
            int len = d[0] != 0 && d[1] != 0 ? 3 : 5;
            for (int i = 1; i <= len; i++) {
                int droop = i <= 2 ? 1 : i <= 3 ? 0 : i == len ? -2 : -1;
                c.set(tx + d[0] * i, y + droop, tz + d[1] * i, "minecraft:jungle_leaves");
                // Liga os degraus da folha para ela não ficar em pontilhado.
                if (i == 3 || i == 4) c.set(tx + d[0] * i, y + droop + 1, tz + d[1] * i, "minecraft:jungle_leaves");
            }
        }
        for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}})
            c.set(tx + d[0], y - 1, tz + d[1], "minecraft:stripped_acacia_wood");
    }

    /** Um templo caído ao norte: duas fileiras de colunas, algumas quebradas, e o arco de entrada. */
    private static void colonnade(Canvas c) {
        int[] heights = {8, 8, 4, 8, 2, 6};
        for (int i = 0; i < 6; i++)
            for (int row = 0; row < 2; row++) {
                int x = -20 + i * 8, z = row == 0 ? -30 : -40;
                int height = heights[(i + row * 3) % 6];
                if (!c.near(x, z, 10)) continue;
                int g = c.terrain.sample(c.cx + x, c.cz + z).surface;
                for (int dx = -1; dx <= 1; dx++)
                    for (int dz = -1; dz <= 1; dz++)
                        for (int y = g - 2; y <= g + 1; y++) c.set(x + dx, y, z + dz, "minecraft:smooth_sandstone");
                for (int y = g + 2; y <= g + 1 + height; y++)
                    c.set(x, y, z, y == g + 5 ? "minecraft:chiseled_sandstone" : "minecraft:cut_sandstone");
                if (height == 8) {
                    for (int dx = -1; dx <= 1; dx++)
                        for (int dz = -1; dz <= 1; dz++) c.set(x + dx, g + 10, z + dz, "minecraft:smooth_sandstone");
                    c.set(x, g + 11, z, "minecraft:chiseled_red_sandstone");
                } else {
                    // Tambores caídos ao pé da coluna partida.
                    for (int k = 2; k <= 4; k++)
                        c.set(x + k, c.terrain.sample(c.cx + x + k, c.cz + z + 2).surface + 1, z + 2,
                                "minecraft:cut_sandstone");
                }
            }
        if (!c.near(0, -22, 8)) return;
        int g = c.terrain.sample(c.cx, c.cz - 22).surface;
        for (int x : new int[]{-5, -4, 4, 5})
            for (int y = g - 2; y <= g + 8; y++)
                c.set(x, y, -22, y % 4 == 0 ? "minecraft:chiseled_sandstone" : "minecraft:cut_sandstone");
        for (int x = -6; x <= 6; x++) {
            c.set(x, g + 9, -22, "minecraft:smooth_sandstone");
            if (Math.abs(x) <= 4) c.set(x, g + 10, -22, "minecraft:cut_red_sandstone");
            if (Math.abs(x) == 3) c.set(x, g + 8, -22, "minecraft:cut_sandstone");
        }
        c.set(0, g + 11, -22, "minecraft:gold_block");
        c.set(0, g + 8, -22, "minecraft:chain[axis=y]");
        c.set(0, g + 7, -22, "minecraft:lantern[hanging=true]");
    }

    /** Pouso das caravanas ao sul: três tendas listradas, tapetes, fogueira e cargas. */
    private static void camp(Canvas c) {
        tent(c, -12, 30, "minecraft:red_wool", "minecraft:white_wool");
        tent(c, 14, 31, "minecraft:blue_wool", "minecraft:white_wool");
        tent(c, 32, 24, "minecraft:orange_wool", "minecraft:yellow_wool");
        if (!c.near(1, 30, 8)) return;
        int g = c.terrain.sample(c.cx + 1, c.cz + 30).surface;
        c.set(1, g + 1, 30, "minecraft:campfire");
        for (int[] d : new int[][]{{3, 0}, {-3, 0}, {0, 3}}) {
            int y = c.terrain.sample(c.cx + 1 + d[0], c.cz + 30 + d[1]).surface;
            c.set(1 + d[0], y + 1, 30 + d[1], "minecraft:stripped_acacia_log[axis=" + (d[0] == 0 ? "x" : "z") + "]");
        }
        for (int[] load : new int[][]{{6, 33}, {7, 33}, {6, 34}, {-5, 35}}) {
            int y = c.terrain.sample(c.cx + load[0], c.cz + load[1]).surface;
            c.set(load[0], y + 1, load[1], "minecraft:barrel[facing=up]");
        }
        for (int[] post : new int[][]{{-4, 26}, {7, 26}, {22, 30}, {-20, 27}}) {
            int y = c.terrain.sample(c.cx + post[0], c.cz + post[1]).surface;
            for (int h = 1; h <= 3; h++) c.set(post[0], y + h, post[1], "minecraft:spruce_fence");
            c.set(post[0], y + 4, post[1], "minecraft:lantern");
        }
    }

    private static void tent(Canvas c, int x, int z, String a, String b) {
        if (!c.near(x, z, 6)) return;
        int g = c.terrain.sample(c.cx + x, c.cz + z).surface;
        for (int dx = -4; dx <= 4; dx++)
            for (int dz = -3; dz <= 3; dz++) {
                for (int y = g - 3; y <= g; y++)
                    c.set(x + dx, y, z + dz, y == g ? "minecraft:smooth_sandstone" : "minecraft:sandstone");
                for (int y = g + 1; y <= g + 7; y++) c.set(x + dx, y, z + dz, "minecraft:air");
                String cloth = Math.floorMod(dx, 4) < 2 ? a : b;
                c.set(x + dx, g + 6 - Math.abs(dz), z + dz, cloth);
                if (Math.abs(dx) <= 3 && Math.abs(dz) <= 2)
                    c.set(x + dx, g + 1, z + dz, (dx + dz) % 2 == 0 ? "minecraft:red_carpet" : "minecraft:orange_carpet");
            }
        for (int dx : new int[]{-4, 4})
            for (int dz : new int[]{-3, 3})
                for (int y = g + 1; y <= g + 2; y++) c.set(x + dx, y, z + dz, "minecraft:spruce_fence");
        c.set(x + 3, g + 1, z + 2, "minecraft:decorated_pot");
        c.set(x, g + 5, z, "minecraft:lantern[hanging=true]");
    }

    private static void obelisk(Canvas c, int x, int z) {
        if (!c.near(x, z, 4)) return;
        int g = c.terrain.sample(c.cx + x, c.cz + z).surface;
        for (int dx = -2; dx <= 2; dx++)
            for (int dz = -2; dz <= 2; dz++)
                for (int y = g - 2; y <= g + 1; y++) c.set(x + dx, y, z + dz, "minecraft:smooth_sandstone");
        for (int y = g + 2; y <= g + 15; y++) {
            int r = y <= g + 7 ? 1 : 0;
            for (int dx = -r; dx <= r; dx++)
                for (int dz = -r; dz <= r; dz++)
                    c.set(x + dx, y, z + dz, y % 5 == 0 ? "minecraft:chiseled_sandstone" : "minecraft:cut_sandstone");
        }
        c.set(x, g + 16, z, "minecraft:gold_block");
    }
}
