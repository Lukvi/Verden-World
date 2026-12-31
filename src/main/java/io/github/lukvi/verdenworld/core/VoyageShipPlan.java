package io.github.lukvi.verdenworld.core;

import java.util.Map;
import java.util.TreeMap;

/**
 * O navio da travessia, bloco a bloco. Proa em -Z, popa em +Z; y = 0 é o convés, um bloco acima
 * da água (y = -1). O porão fica abaixo da linha d'água.
 */
public final class VoyageShipPlan {
    public record Pos(int x, int y, int z) implements Comparable<Pos> {
        public int compareTo(Pos o) {
            return y != o.y ? y - o.y : z != o.z ? z - o.z : x - o.x;
        }
    }

    /** Onde o jogador embarca, e os lugares que respondem ao toque. */
    public static final Pos SPAWN = new Pos(0, 1, 4);
    public static final Pos HELM = new Pos(0, 5, 14);
    public static final Pos CHART = new Pos(-2, 1, 15);
    public static final Pos BELL = new Pos(1, 15, -6);
    public static final Pos GALLEY = new Pos(-3, -3, 9);
    public static final Pos HAMMOCK = new Pos(3, -3, 9);
    public static final Pos SAIL_WINCH = new Pos(2, 1, -6);
    public static final Pos PUMP = new Pos(0, -3, -6);
    public static final Pos CARGO = new Pos(-3, -3, -2);

    private static final int BOW = -18, STERN = 17;

    private VoyageShipPlan() { }

    /** Meia largura do casco em cada fatia: afina na proa. */
    static int half(int z) {
        if (z < -13) return Math.max(0, 5 - (-13 - z));
        return z > 14 ? 4 : 5;
    }

    public static Map<Pos, String> blocks() {
        Map<Pos, String> m = new TreeMap<>();
        for (int z = BOW; z <= STERN; z++) {
            int w = half(z);
            for (int x = -w; x <= w; x++) {
                boolean side = Math.abs(x) == w || z == STERN || z == BOW
                        || Math.abs(x) > half(z - 1) || Math.abs(x) > half(z + 1);
                for (int y = -4; y <= -1; y++)
                    m.put(new Pos(x, y, z), side ? "minecraft:spruce_planks"
                            : y == -4 ? "minecraft:dark_oak_planks" : "minecraft:air");
                m.put(new Pos(x, 0, z), side ? "minecraft:stripped_dark_oak_wood" : "minecraft:oak_planks");
                for (int y = 1; y <= 18; y++) m.put(new Pos(x, y, z), "minecraft:air");
                if (side) m.put(new Pos(x, 1, z), "minecraft:dark_oak_fence");
            }
        }
        cabin(m);
        mast(m, -6, 17, 4);
        mast(m, 7, 13, 3);
        nest(m);
        hold(m);
        // Gurupés e lanternas.
        for (int z = BOW - 4; z <= BOW; z++) m.put(new Pos(0, 1, z), "minecraft:stripped_spruce_log[axis=z]");
        for (int[] l : new int[][]{{-5, -12}, {5, -12}, {-5, 2}, {5, 2}, {-4, 17}, {4, 17}})
            m.put(new Pos(l[0], l[1] > 14 ? 6 : 2, l[1]), "minecraft:lantern");
        m.put(SAIL_WINCH, "minecraft:grindstone[face=floor]");
        for (int[] c : new int[][]{{-4, 3}, {-4, 4}, {4, -10}, {4, -9}, {-3, -11}})
            m.put(new Pos(c[0], 1, c[1]), "minecraft:barrel[facing=up]");
        return m;
    }

    /** Cabine do capitão na popa, com o leme no teto. */
    private static void cabin(Map<Pos, String> m) {
        for (int z = 11; z <= STERN; z++) {
            int w = half(z);
            for (int x = -w; x <= w; x++) {
                boolean wall = Math.abs(x) == w || z == 11 || z == STERN;
                boolean window = wall && Math.abs(x) == w && (z == 13 || z == 15) || z == STERN && Math.abs(x) == 2;
                for (int y = 1; y <= 3; y++)
                    if (wall) m.put(new Pos(x, y, z), window && y == 2 ? "minecraft:glass"
                            : Math.abs(x) == w && (z == 11 || z == STERN) ? "minecraft:stripped_dark_oak_log"
                            : "minecraft:spruce_planks");
                m.put(new Pos(x, 4, z), "minecraft:dark_oak_planks");
                if (wall) m.put(new Pos(x, 5, z), "minecraft:dark_oak_fence");
            }
        }
        for (int x = 0; x <= 0; x++) for (int y = 1; y <= 2; y++) m.put(new Pos(x, y, 11), "minecraft:air");
        // Escada para o tombadilho.
        for (int y = 1; y <= 4; y++) m.put(new Pos(3, y, 10), "minecraft:ladder[facing=north]");
        m.put(new Pos(3, 5, 11), "minecraft:air");
        m.put(CHART, "minecraft:cartography_table");
        m.put(new Pos(-3, 1, 16), "minecraft:bookshelf");
        m.put(new Pos(-2, 1, 16), "minecraft:bookshelf");
        m.put(new Pos(2, 1, 15), "minecraft:red_wool");
        m.put(new Pos(2, 1, 16), "minecraft:white_wool");
        m.put(new Pos(0, 3, 14), "minecraft:lantern[hanging=true]");
        m.put(HELM, "minecraft:dark_oak_trapdoor[facing=south,open=true,half=bottom]");
    }

    private static void mast(Map<Pos, String> m, int z, int height, int sail) {
        for (int y = -3; y <= height; y++) m.put(new Pos(0, y, z), "minecraft:stripped_spruce_log");
        for (int[] yard : new int[][]{{height - 1, sail}, {height - 7, sail + 1}}) {
            for (int x = -yard[1]; x <= yard[1]; x++)
                if (x != 0) m.put(new Pos(x, yard[0], z), "minecraft:stripped_dark_oak_log[axis=x]");
            // A vela enfuna um bloco à frente do mastro.
            for (int y = yard[0] - 1; y >= Math.max(4, yard[0] - 5); y--)
                for (int x = -yard[1] + 1; x <= yard[1] - 1; x++)
                    m.put(new Pos(x, y, z - 1), "minecraft:white_wool");
        }
        for (int i = 1; i <= 3; i++) m.put(new Pos(0, height, z + i), "minecraft:red_wool");
    }

    /** Cesto da gávea, com escada pelo mastro e o sino de vigia. */
    private static void nest(Map<Pos, String> m) {
        for (int x = -2; x <= 2; x++)
            for (int z = -8; z <= -4; z++) {
                if (x == 0 && z == -6) continue;
                m.put(new Pos(x, 14, z), "minecraft:spruce_slab[type=top]");
                if (Math.abs(x) == 2 || z == -8 || z == -4) m.put(new Pos(x, 15, z), "minecraft:spruce_fence");
            }
        for (int y = 1; y <= 14; y++) m.put(new Pos(0, y, -5), "minecraft:ladder[facing=south]");
        m.put(BELL, "minecraft:bell[attachment=floor]");
    }

    private static void hold(Map<Pos, String> m) {
        // Alçapão aberto no convés e escada para descer.
        for (int y = -3; y <= 0; y++) m.put(new Pos(0, y, 1), "minecraft:ladder[facing=south]");
        for (int y = -3; y <= -1; y++) m.put(new Pos(0, y, 0), "minecraft:spruce_planks");
        m.put(PUMP, "minecraft:cauldron");
        m.put(CARGO, "minecraft:barrel[facing=up]");
        for (int[] c : new int[][]{{-4, -2}, {-4, -3}, {-4, -1}, {4, -3}, {4, -2}, {3, -11}, {-3, -10}})
            m.put(new Pos(c[0], -3, c[1]), "minecraft:barrel[facing=up]");
        for (int[] c : new int[][]{{-4, -2}, {4, -3}}) m.put(new Pos(c[0], -2, c[1]), "minecraft:hay_block");
        m.put(GALLEY, "minecraft:smoker[facing=east]");
        m.put(new Pos(-4, -3, 9), "minecraft:crafting_table");
        m.put(HAMMOCK, "minecraft:white_wool");
        m.put(new Pos(3, -3, 10), "minecraft:white_wool");
        m.put(new Pos(3, -3, 7), "minecraft:white_wool");
        for (int z : new int[]{-12, -2, 5, 12}) m.put(new Pos(2, -1, z), "minecraft:lantern[hanging=true]");
    }
}
