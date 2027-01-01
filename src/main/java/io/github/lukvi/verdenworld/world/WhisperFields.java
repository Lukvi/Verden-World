package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Campos Sussurrantes: três braços de flores giram em torno de uma árvore prateada carregada de
 * lanternas, num círculo de menires, com um caminho em espiral e dois moinhos. À noite a flor
 * sussurrante acende e a espiral inteira aparece do alto.
 */
public final class WhisperFields {
    private WhisperFields() { }

    public static final int REACH = 84;
    /** Raio dos braços de flores. */
    public static final int SPIRAL = 72;

    public enum Band { GOLD, PURPLE, GLOW, WHITE, MEADOW, PATH }

    /** Que faixa da espiral cai neste ponto (relativo ao centro). */
    public static Band band(int dx, int dz) {
        double r = Math.sqrt((double) dx * dx + (double) dz * dz);
        double phase = Math.atan2(dz, dx) * 3 / (2 * Math.PI) - r / 30.0;
        phase -= Math.floor(phase);
        if (phase < 0.26) return Band.GOLD;
        if (phase < 0.42) return Band.PURPLE;
        if (phase < 0.56) return Band.GLOW;
        if (phase < 0.66) return Band.WHITE;
        if (phase > 0.78 && phase < 0.88) return Band.PATH;
        return Band.MEADOW;
    }

    private static int hash(int x, int z, int salt) {
        long h = x * 341873128712L + z * 132897987541L + salt * 42317861L;
        h ^= h >>> 29;
        h *= 0x9E3779B97F4A7C15L;
        return (int) Math.floorMod(h >>> 33, 1000L);
    }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location at = t.byId.get("campos_sussurrantes");
        if (at == null || maxX < at.x - REACH || minX > at.x + REACH || maxZ < at.z - REACH || minZ > at.z + REACH)
            return;
        Canvas c = new Canvas(t, at.x, at.z, minX, minZ, maxX, maxZ, out);
        meadow(c);
        tree(c);
        for (int i = 0; i < 12; i++) {
            double a = (i + 0.5) * Math.PI / 6;
            menhir(c, (int) Math.round(Math.cos(a) * 21), (int) Math.round(Math.sin(a) * 21), 5 + (i * 5) % 4);
        }
        windmill(c, -64, -46);
        windmill(c, 58, -58);
    }

    private static void meadow(Canvas c) {
        for (int x = -REACH; x <= REACH; x++)
            for (int z = -REACH; z <= REACH; z++) {
                if (!c.sees(x, z)) continue;
                int d2 = x * x + z * z;
                if (d2 > REACH * REACH) continue;
                int g = c.ground(x, z);
                if (g == Integer.MIN_VALUE) continue;
                // Clareira: nenhuma árvore de mata atravessa o desenho.
                for (int y = g; y <= g + 24; y++) c.set(x, y, z, "minecraft:air");
                if (d2 < 9 * 9 || d2 > SPIRAL * SPIRAL - hash(x, z, 1) * 2) {
                    if (d2 >= 81 && hash(x, z, 2) < 160) c.set(x, g, z, "minecraft:short_grass");
                    continue;
                }
                int h = hash(x, z, 3);
                switch (band(x, z)) {
                    case PATH -> c.set(x, g - 1, z, h < 700 ? "minecraft:dirt_path" : "minecraft:gravel");
                    case GOLD -> { if (h < 780) c.set(x, g, z, "verden_world:capim_dourado"); }
                    case PURPLE -> { if (h < 620) c.set(x, g, z, "minecraft:allium"); }
                    case GLOW -> c.set(x, g, z, h < 420 ? "verden_world:flor_sussurrante" : "minecraft:short_grass");
                    case WHITE -> { if (h < 520) c.set(x, g, z, h < 260 ? "minecraft:lily_of_the_valley" : "minecraft:oxeye_daisy"); }
                    default -> { if (h < 240) c.set(x, g, z, h < 200 ? "minecraft:short_grass" : "minecraft:cornflower"); }
                }
            }
    }

    /** A árvore: raízes largas, tronco claro, galhos abertos, copa prateada e sinos de luz. */
    private static void tree(Canvas c) {
        if (!c.near(0, 0, 22)) return;
        int base = c.terrain.sample(c.cx, c.cz).surface + 1;
        String wood = "minecraft:birch_wood";
        for (int x = -6; x <= 6; x++)
            for (int z = -6; z <= 6; z++) {
                double r = Math.sqrt(x * x + z * z);
                int g = c.terrain.sample(c.cx + x, c.cz + z).surface + 1;
                if (r < 2.6) for (int y = g - 2; y <= base + 12; y++) c.set(x, y, z, wood);
                else {
                    // Raízes: oito cristas que descem do tronco.
                    double ridge = Math.cos(Math.atan2(z, x) * 8);
                    if (ridge > 0.72 && r < 6.5)
                        for (int y = g - 1; y <= g + (int) ((6.5 - r) * 0.9) - 1; y++) c.set(x, y, z, wood);
                }
            }
        int[][] tips = {{13, 15, 3}, {-12, 16, 5}, {4, 17, 13}, {-5, 15, -13}, {10, 18, -9}, {-9, 19, -6}, {0, 23, 1}};
        for (int i = 0; i < tips.length; i++) {
            int[] tip = tips[i];
            for (int k = 1; k <= 16; k++) {
                double f = k / 16.0;
                int x = (int) Math.round(tip[0] * f), z = (int) Math.round(tip[2] * f);
                int y = base + 10 + (int) Math.round((tip[1] - 10) * Math.sqrt(f));
                c.set(x, y, z, wood);
                if (k < 9) c.set(x, y - 1, z, wood);
            }
            cloud(c, tip[0], base + tip[1] + 1, tip[2], i == tips.length - 1 ? 9 : 7);
        }
        // Sinos de vento: correntes de alturas diferentes com lanternas azuis e douradas.
        for (int i = 0; i < 26; i++) {
            double a = i * 2.399963, r = 5 + (i % 7) * 1.5;
            int x = (int) Math.round(Math.cos(a) * r), z = (int) Math.round(Math.sin(a) * r);
            int top = base + 14 + i % 3, length = 2 + (i * 5) % 6;
            c.set(x, top + 1, z, "verden_world:folhas_prateadas");
            for (int k = 0; k < length; k++) c.set(x, top - k, z, "minecraft:chain[axis=y]");
            c.set(x, top - length, z, i % 3 == 0 ? "minecraft:lantern[hanging=true]" : "minecraft:soul_lantern[hanging=true]");
        }
    }

    private static void cloud(Canvas c, int cx, int cy, int cz, int r) {
        for (int x = -r; x <= r; x++)
            for (int y = -2; y <= 4; y++)
                for (int z = -r; z <= r; z++) {
                    double d = (x * x + z * z) / (double) (r * r) + (y * y) / (y < 0 ? 5.0 : 18.0);
                    if (d > 1 || d > 0.68 && hash(cx + x + y * 31, cz + z, 4) < 360) continue;
                    c.set(cx + x, cy + y, cz + z, "verden_world:folhas_prateadas");
                }
    }

    /** Pedra de pé, mais fina no alto, com um cristal na ponta. */
    private static void menhir(Canvas c, int x, int z, int height) {
        if (!c.near(x, z, 2)) return;
        int g = c.terrain.sample(c.cx + x, c.cz + z).surface + 1;
        for (int dx = 0; dx <= 1; dx++)
            for (int dz = 0; dz <= 1; dz++)
                for (int y = g - 2; y < g + height - (dx + dz); y++)
                    c.set(x + dx, y, z + dz, hash(x + dx + y * 13, z + dz, 5) < 300
                            ? "minecraft:mossy_cobblestone" : "minecraft:andesite");
        c.set(x, g + height, z, "minecraft:amethyst_cluster[facing=up]");
    }

    /** Moinho: base de pedra, corpo de madeira, telhado e quatro pás brancas voltadas para o sul. */
    private static void windmill(Canvas c, int cx, int cz) {
        if (!c.near(cx, cz, 16)) return;
        int g = c.terrain.sample(c.cx + cx, c.cz + cz).surface + 1;
        for (int x = -5; x <= 5; x++)
            for (int z = -5; z <= 5; z++) {
                int taxi = Math.abs(x) + Math.abs(z), cheb = Math.max(Math.abs(x), Math.abs(z));
                for (int y = -3; y <= 15; y++) {
                    int r = y < 4 ? 4 : y < 12 ? 3 : Math.max(0, 15 - y);
                    if (cheb > r || taxi > r + 2) continue;
                    boolean shell = cheb == r || taxi == r + 2;
                    String id = y < 4 ? "minecraft:cobblestone" : y < 12 ? (shell ? "minecraft:spruce_planks" : "minecraft:air")
                            : "minecraft:dark_oak_planks";
                    c.set(cx + x, g + y, cz + z, y < 4 && !shell && y >= 0 ? "minecraft:air" : id);
                }
            }
        for (int y = 0; y <= 1; y++) c.set(cx, g + y, cz + 4, "minecraft:air");
        c.set(cx, g + 7, cz + 3, "minecraft:glass_pane");
        int hub = g + 11;
        c.set(cx, hub, cz + 4, "minecraft:stripped_spruce_log[axis=z]");
        c.set(cx, hub, cz + 5, "minecraft:stripped_spruce_log[axis=z]");
        for (int[] d : new int[][]{{1, 1}, {-1, 1}, {1, -1}, {-1, -1}})
            for (int i = 1; i <= 9; i++) {
                c.set(cx + d[0] * i, hub + d[1] * i, cz + 5, "minecraft:stripped_oak_wood");
                // O pano fica de um lado só de cada pá, como num cata-vento.
                if (i >= 3) for (int w = 1; w <= 2; w++)
                    c.set(cx + d[0] * i - d[0] * d[1] * w, hub + d[1] * i, cz + 5, "minecraft:white_wool");
            }
    }
}
