package io.github.lukvi.verdenworld.core;

/**
 * A ilha de Karamarraw. Dos livros: uma ilha de praia pequena e areia clara cercada de rochas, com um
 * rio que a corta em duas partes e despenca numa enorme cachoeira no mar. Raio, largura do mar e o
 * traçado do rio são adaptações de gameplay; o mapa não desenha a ilha. Coordenadas relativas ao centro.
 */
public final class Karamarraw {
    private Karamarraw() { }

    /** Além disso o terreno é o do mapa. */
    public static final int REACH = 1050;
    private static final int SEA_WIDTH = 320, SHORE_SLOPE = 240, FLOOR = 50;
    /** Água do rio, meia largura do leito e onde ele nasce, ao sul. */
    public static final int RIVER_LEVEL = 86, RIVER_HALF = 6, SOURCE_Z = 205;

    /** Distância do centro até a linha da praia na direção de (dx, dz). */
    public static double coast(double dx, double dz) {
        double a = Math.atan2(dz, dx);
        return 400 + 26 * Math.sin(3 * a + 1) + 13 * Math.sin(7 * a);
    }

    /** Um no lado norte, onde a ilha termina em penhasco; zero onde desce até a areia. */
    public static double cliff(double dx, double dz) {
        return smooth((-dz / Math.max(1, Math.hypot(dx, dz)) - 0.82) / 0.12);
    }

    public static double riverX(double dz) {
        return -44 + 16 * Math.sin(dz / 70.0);
    }

    /** Se a coluna é mar em volta da ilha. */
    public static boolean sea(double dx, double dz, double height) {
        double r = Math.hypot(dx, dz);
        return r >= coast(dx, dz) && r < REACH && height < VerdenTerrain.SEA;
    }

    /** Leito do rio, inclusive a queda no penhasco. */
    public static boolean river(double dx, double dz) {
        return dz <= SOURCE_Z && Math.abs(dx - riverX(dz)) <= RIVER_HALF
                && Math.hypot(dx, dz) < coast(dx, dz) + 3;
    }

    /** Altura final, dado o terreno com as colinas. */
    public static double shape(double dx, double dz, double h) {
        double r = Math.hypot(dx, dz), coast = coast(dx, dz), cliff = cliff(dx, dz);
        if (r >= coast) {
            double out = r - coast;
            // Fundo do mar: raso junto à praia, fundo de imediato sob o penhasco.
            double floor = FLOOR + (62 - FLOOR) * (1 - smooth(out / 34)) * (1 - cliff);
            return floor + (h - floor) * smooth((out - SEA_WIDTH) / SHORE_SLOPE);
        }
        double down = smooth((r - (coast - 185)) / 155) * (1 - cliff);
        h += (VerdenTerrain.SEA + 1 - h) * down;
        if (dz <= SOURCE_Z + 20 && r > 0) {
            double off = Math.abs(dx - riverX(dz));
            double fade = 1 - smooth((dz - SOURCE_Z) / 20);
            // As margens seguram a água; ao sul o leito se fecha na nascente.
            if (off <= RIVER_HALF) h = Math.min(h, h + (RIVER_LEVEL - 4 - h) * fade);
            else if (off < RIVER_HALF + 26)
                h += (RIVER_LEVEL + 2 - h) * (1 - smooth((off - RIVER_HALF - 4) / 22)) * fade;
        }
        if (dz > SOURCE_Z && dz < SOURCE_Z + 14 && Math.abs(dx - riverX(dz)) < RIVER_HALF + 5)
            h = Math.max(h, RIVER_LEVEL + 1); // o dique da nascente
        return h;
    }

    private static double smooth(double v) {
        v = v < 0 ? 0 : v > 1 ? 1 : v;
        return v * v * (3 - 2 * v);
    }
}
