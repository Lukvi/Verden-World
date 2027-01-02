package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * A Árvore Anciã, na campina ao sul da Interseção: tronco oco com escada em caracol, mirante de
 * tábuas sob a copa, baú no alto, raízes largas e lanternas penduradas. Acréscimo do mod.
 */
public final class AncientTree {
    private AncientTree() { }

    public static final int X = -172, Z = 415;
    /** Alturas a partir do chão: piso do mirante e fim do tronco. */
    public static final int DECK = 48, TOP = 58;
    private static final int REACH = 40;
    private static final String WOOD = "minecraft:oak_wood", PLANKS = "minecraft:spruce_planks",
            SLAB = "minecraft:spruce_slab[type=bottom]", FENCE = "minecraft:oak_fence";

    private record Cell(int x, int y, int z, String id) { }

    private static VerdenTerrain builtFor;
    private static Map<Long, List<Cell>> chunks;

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        if (maxX < X - REACH || minX > X + REACH || maxZ < Z - REACH || minZ > Z + REACH) return;
        var all = chunks(t);
        for (int cx = minX >> 4; cx <= maxX >> 4; cx++)
            for (int cz = minZ >> 4; cz <= maxZ >> 4; cz++)
                for (Cell c : all.getOrDefault(key(cx, cz), List.of()))
                    if (c.x >= minX && c.x <= maxX && c.z >= minZ && c.z <= maxZ) out.set(c.x, c.y, c.z, c.id);
    }

    private static long key(int cx, int cz) {
        return ((long) cx << 32) ^ (cz & 0xffffffffL);
    }

    private static synchronized Map<Long, List<Cell>> chunks(VerdenTerrain t) {
        if (builtFor == t) return chunks;
        var cells = new Builder(t);
        cells.build();
        var grouped = new HashMap<Long, List<Cell>>();
        for (Cell c : cells.map.values())
            grouped.computeIfAbsent(key(c.x >> 4, c.z >> 4), k -> new ArrayList<>()).add(c);
        chunks = grouped;
        builtFor = t;
        return grouped;
    }

    /** Monta a árvore inteira em coordenadas relativas ao pé do tronco. */
    private static final class Builder {
        final VerdenTerrain t;
        final int base;
        final Map<String, Cell> map = new LinkedHashMap<>();
        final Random random = new Random(1942);

        Builder(VerdenTerrain t) {
            this.t = t;
            this.base = t.surfaceY(X, Z) + 1;
        }

        void set(int x, int y, int z, String id) {
            map.put(x + "," + y + "," + z, new Cell(X + x, base + y, Z + z, id));
        }

        /** Só onde ainda não há nada da árvore. */
        void add(int x, int y, int z, String id) {
            map.putIfAbsent(x + "," + y + "," + z, new Cell(X + x, base + y, Z + z, id));
        }

        int ground(int x, int z) {
            return t.surfaceY(X + x, Z + z) + 1 - base;
        }

        void build() {
            trunk();
            stairs();
            deck();
            roots();
            crown();
            floorFlowers();
        }

        static double radius(int y) {
            return y < 9 ? 6.4 + (9 - y) * (9 - y) * 0.045 : 6.4 - Math.min(1.4, (y - 9) * 0.03);
        }

        void trunk() {
            for (int y = -4; y <= TOP; y++)
                for (int x = -11; x <= 11; x++)
                    for (int z = -11; z <= 11; z++) {
                        double d = Math.hypot(x, z), a = Math.atan2(x, z);
                        // Casca com sulcos verticais.
                        double edge = radius(y) + 0.55 * Math.sin(a * 9 + y * 0.07) + 0.35 * Math.sin(a * 4 - y * 0.2);
                        if (d > Math.max(5.4, edge)) continue;
                        if (d <= 3.6 && y >= 0) {
                            set(x, y, z, "minecraft:air");
                            continue;
                        }
                        int skin = Math.floorMod(x * 31 + y * 17 + z * 13, 23);
                        set(x, y, z, skin == 0 ? "minecraft:moss_block"
                                : Math.sin(a * 9 + y * 0.07) < -0.75 ? "minecraft:dark_oak_wood" : WOOD);
                    }
            for (int x = -3; x <= 3; x++)
                for (int z = -3; z <= 3; z++)
                    if (x * x + z * z <= 13) set(x, -1, z, PLANKS);
            // Porta ao sul, em arco.
            for (int x = -2; x <= 2; x++)
                for (int y = 0; y <= (Math.abs(x) == 2 ? 2 : 4); y++)
                    for (int z = 3; z <= 12; z++)
                        if (Math.abs(x) < 2 || z > 4) set(x, y, z, "minecraft:air");
            set(-2, 3, 10, "minecraft:lantern[hanging=false]");
            set(-2, 2, 10, FENCE);
            set(-2, 1, 10, FENCE);
            set(-2, 0, 10, FENCE);
            set(2, 3, 10, "minecraft:lantern[hanging=false]");
            set(2, 2, 10, FENCE);
            set(2, 1, 10, FENCE);
            set(2, 0, 10, FENCE);
            // Janelas que acompanham a subida, uma por volta e meia de lado.
            for (int i = 1; i < 6; i++) {
                int y = i * 8 - 2, side = i % 4;
                for (int r = 3; r <= 9; r++) {
                    int x = side == 1 ? r : side == 3 ? -r : 0, z = side == 0 ? r : side == 2 ? -r : 0;
                    set(x, y, z, "minecraft:air");
                    set(x, y + 1, z, "minecraft:air");
                }
            }
        }

        /** Meio bloco por passo, dezesseis passos por volta: sobe-se andando, sem pular. */
        void stairs() {
            for (int y = 0; y < DECK; y++) {
                set(0, y, 0, "minecraft:stripped_oak_wood");
                if (y % 6 == 3) set(0, y, 0, "minecraft:shroomlight");
            }
            for (int x = -3; x <= 3; x++)
                for (int z = -3; z <= 3; z++) {
                    if ((x == 0 && z == 0) || x * x + z * z > 13) continue;
                    int k = sector(x, z);
                    for (int turn = 0; turn < DECK / 8; turn++) {
                        int y = turn * 8 + k / 2;
                        set(x, y, z, k % 2 == 0 ? SLAB : PLANKS);
                    }
                }
        }

        static int sector(int x, int z) {
            double a = Math.atan2(x, z);
            if (a < 0) a += Math.PI * 2;
            return Math.min(15, (int) (a / (Math.PI / 8)));
        }

        void deck() {
            int y = DECK - 1;
            for (int x = -14; x <= 14; x++)
                for (int z = -14; z <= 14; z++) {
                    double d = Math.hypot(x, z);
                    if (d > 13.4) continue;
                    // Vão por onde a escada chega.
                    if (d <= 3.7 && (x != 0 || z != 0) && sector(x, z) >= 9) continue;
                    set(x, y, z, d > 12.4 ? "minecraft:stripped_spruce_log" : PLANKS);
                    for (int h = 1; h <= 4; h++) if (d > radius(DECK) + 0.8) set(x, y + h, z, "minecraft:air");
                    if (d > 12.2) {
                        set(x, DECK, z, FENCE);
                        if (Math.floorMod(Math.round(Math.atan2(x, z) * 12 / Math.PI), 3L) == 0 && (x + z) % 3 == 0) {
                            set(x, DECK + 1, z, FENCE);
                            set(x, DECK + 2, z, "minecraft:lantern[hanging=false]");
                        }
                    }
                }
            // Portas do tronco para o mirante, nos quatro lados.
            for (int r = 3; r <= 9; r++)
                for (int w = -1; w <= 1; w++)
                    for (int h = 0; h <= 3; h++) {
                        set(w, DECK + h, r, "minecraft:air");
                        set(w, DECK + h, -r, "minecraft:air");
                        set(r, DECK + h, w, "minecraft:air");
                        set(-r, DECK + h, w, "minecraft:air");
                    }
            // Mãos-francesas sob o piso.
            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI / 4 + Math.PI / 8;
                for (int s = 0; s <= 6; s++)
                    add((int) Math.round(Math.sin(a) * (6 + s)), DECK - 8 + s, (int) Math.round(Math.cos(a) * (6 + s)), WOOD);
            }
            set(-7, DECK, -7, "minecraft:chest[facing=south]" + CastleStructures.LOOT + "verden_world:chests/curios");
            set(7, DECK, -7, "minecraft:crafting_table");
            set(-8, DECK, -6, "minecraft:barrel[facing=up]");
            set(8, DECK, -6, "minecraft:campfire");
        }

        void roots() {
            for (int i = 0; i < 9; i++) {
                double a = (i + 0.5) * Math.PI * 2 / 9 + Math.PI;
                // Nenhuma raiz na frente da porta.
                if (Math.cos(a) > 0.85) continue;
                int length = 13 + random.nextInt(8);
                double twist = random.nextDouble() * 6;
                for (int s = 0; s <= length; s++) {
                    double bend = a + Math.sin(s * 0.3 + twist) * 0.22, d = 6 + s;
                    int x = (int) Math.round(Math.sin(bend) * d), z = (int) Math.round(Math.cos(bend) * d);
                    double k = s / (double) length;
                    int height = (int) Math.round((1 - k) * (1 - k) * 5);
                    int thick = s < length / 2 ? 1 : 0, floor = ground(x, z);
                    for (int dx = -thick; dx <= thick; dx++)
                        for (int dz = -thick; dz <= thick; dz++) {
                            int top = floor + height - (Math.abs(dx) + Math.abs(dz));
                            for (int y = floor - 2; y <= top; y++)
                                set(x + dx, y, z + dz, y == top && random.nextInt(4) == 0 ? "minecraft:moss_block" : WOOD);
                        }
                }
            }
        }

        void crown() {
            blob(0, TOP + 5, 0, 15, 9);
            blob(3, TOP + 13, -2, 9, 6);
            blob(-6, TOP + 10, 5, 8, 5);
            for (int i = 0; i < 11; i++) {
                double a = i * Math.PI * 2 / 11 + random.nextDouble() * 0.3;
                int from = 36 + (i % 3) * 4 + random.nextInt(3), length = 17 + random.nextInt(8);
                // Os galhos baixos sobem depressa para não atravessar o mirante.
                int rise = Math.max(12, DECK + 9 - from + (i % 3) * 3);
                int ex = 0, ey = from, ez = 0;
                for (int s = 5; s <= length; s++) {
                    double k = (s - 5) / (double) (length - 5);
                    ex = (int) Math.round(Math.sin(a) * s);
                    ez = (int) Math.round(Math.cos(a) * s);
                    ey = from + (int) Math.round(rise * Math.sqrt(k));
                    set(ex, ey, ez, WOOD);
                    set(ex, ey - 1, ez, WOOD);
                    if (k < 0.5) {
                        set(ex + 1, ey, ez, WOOD);
                        set(ex, ey, ez + 1, WOOD);
                    }
                }
                blob(ex, ey + 2, ez, 7 + random.nextInt(3), 5);
                if (i % 2 == 0) lamp(ex, ey - 2, ez, 2 + random.nextInt(4));
            }
        }

        void blob(int cx, int cy, int cz, int r, int h) {
            for (int x = -r; x <= r; x++)
                for (int y = -h; y <= h; y++)
                    for (int z = -r; z <= r; z++) {
                        double d = (x * x + z * z) / (double) (r * r) + y * y / (double) (h * h);
                        if (d > 1 || (d > 0.72 && random.nextInt(3) == 0) || (d < 0.3 && random.nextInt(4) != 0)) continue;
                        int px = cx + x, py = cy + y, pz = cz + z;
                        // Deixa o mirante livre para andar e olhar.
                        if (py >= DECK - 1 && py <= DECK + 5 && px * px + pz * pz <= 14 * 14) continue;
                        int kind = random.nextInt(20);
                        String leaf = kind < 11 ? "minecraft:oak_leaves" : kind < 17 ? "minecraft:dark_oak_leaves"
                                : kind < 19 ? "minecraft:azalea_leaves" : "minecraft:flowering_azalea_leaves";
                        add(px, py, pz, leaf + "[persistent=true]");
                    }
            if (r >= 10) for (int i = 0; i < 14; i++) {
                double a = i * Math.PI * 2 / 14;
                lamp(cx + (int) (Math.sin(a) * (r - 4)), cy - h + 2, cz + (int) (Math.cos(a) * (r - 4)), 1 + random.nextInt(3));
            }
        }

        /** Lanterna pendurada numa corrente, presa num nó de madeira no meio das folhas. */
        void lamp(int x, int y, int z, int chain) {
            if (y - chain <= DECK + 4 && x * x + z * z <= 14 * 14) return;
            set(x, y + 1, z, WOOD);
            for (int i = 0; i < chain; i++) set(x, y - i, z, "minecraft:chain");
            set(x, y - chain, z, "minecraft:lantern[hanging=true]");
        }

        void floorFlowers() {
            String[] plants = {"minecraft:short_grass", "minecraft:fern", "minecraft:short_grass", "minecraft:lily_of_the_valley",
                    "minecraft:azure_bluet", "minecraft:fern", "minecraft:allium", "minecraft:oxeye_daisy"};
            for (int x = -30; x <= 30; x++)
                for (int z = -30; z <= 30; z++) {
                    double d = Math.hypot(x, z);
                    if (d < 7 || d > 30 || random.nextInt(100) > 45 - d) continue;
                    // Caminho livre até a porta.
                    if (Math.abs(x) <= 1 && z > 0) continue;
                    add(x, ground(x, z), z, plants[random.nextInt(plants.length)]);
                }
        }
    }
}
