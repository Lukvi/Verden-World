package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Paisagem vista do convés: o porto que fica para trás, ilhas que passam e o porto que se aproxima.
 * O navio fica parado; é o cenário que anda de proa (-Z) para popa (+Z).
 */
public final class VoyageScenery {
    /** Uma caixa esticada: canto, tamanho e bloco, relativos ao ponto do cenário. */
    public record Box(double x, double y, double z, float w, float h, float d, String block) { }

    /** Quanto dura a saída do porto e a aproximação, em ticks. */
    public static final int HARBOR_TICKS = 600, ISLAND_TICKS = 900;
    private static final double FAR = 130;

    private VoyageScenery() { }

    public static List<Box> port() {
        List<Box> b = new ArrayList<>();
        // Cais, estacas, casas e farol, do lado de bombordo.
        for (int i = 0; i < 6; i++) {
            b.add(new Box(0, 0, i * 5 - 15, 5, 1, 5, "minecraft:spruce_planks"));
            b.add(new Box(0, -2, i * 5 - 14, 1, 2, 1, "minecraft:spruce_log"));
        }
        String[] walls = {"minecraft:white_terracotta", "minecraft:stone_bricks", "minecraft:oak_planks"};
        for (int i = 0; i < 4; i++) {
            double z = i * 9 - 16, x = -10 - (i % 2) * 3;
            b.add(new Box(x, 0, z, 6, 4 + i % 3, 6, walls[i % 3]));
            b.add(new Box(x - 0.5, 4 + i % 3, z - 0.5, 7, 1, 7, "minecraft:dark_oak_planks"));
            b.add(new Box(x + 1, 5 + i % 3, z + 1, 4, 1, 4, "minecraft:dark_oak_planks"));
        }
        b.add(new Box(-20, -1, -20, 20, 1, 40, "minecraft:grass_block"));
        for (int i = 0; i < 5; i++)
            b.add(new Box(-18, i * 3, 14, 4, 3, 4, i % 2 == 0 ? "minecraft:smooth_stone" : "minecraft:red_concrete"));
        b.add(new Box(-17, 15, 15, 2, 2, 2, "minecraft:sea_lantern"));
        return b;
    }

    public static List<Box> island(int variant) {
        List<Box> b = new ArrayList<>();
        b.add(new Box(-6, -1, -7, 12, 2, 14, "minecraft:sand"));
        b.add(new Box(-4, 1, -5, 8, 2, 9, "minecraft:grass_block"));
        if (variant % 2 == 0) {
            b.add(new Box(-2, 3, -2, 4, 4, 4, "minecraft:mossy_cobblestone"));
            b.add(new Box(-1, 7, -1, 2, 3, 2, "minecraft:stone"));
        } else {
            b.add(new Box(-0.5, 3, -0.5, 1, 6, 1, "minecraft:jungle_log"));
            b.add(new Box(-3, 8, -3, 6, 2, 6, "minecraft:jungle_leaves"));
        }
        return b;
    }

    /** Porto de partida: começa ao lado e some atrás. Null quando já passou. */
    public static double[] departure(int age) {
        if (age > HARBOR_TICKS) return null;
        double t = age / (double) HARBOR_TICKS;
        return new double[]{-16 - 14 * t, 0, FAR * t * t};
    }

    /** Porto de destino: surge à frente e para ao lado. Null enquanto está longe demais. */
    public static double[] arrival(int remaining) {
        if (remaining > HARBOR_TICKS) return null;
        double t = Math.max(0, remaining) / (double) HARBOR_TICKS;
        return new double[]{-16 - 14 * t, 0, -FAR * t * t};
    }

    /** Ilhas que cruzam o navio pelos dois lados, no meio da travessia. */
    public static double[] island(int age, int side) {
        int cycle = Math.floorMod(age + side * ISLAND_TICKS / 2, ISLAND_TICKS);
        return new double[]{side == 0 ? 34 : -44, 0, -FAR + 2 * FAR * cycle / ISLAND_TICKS};
    }
}
