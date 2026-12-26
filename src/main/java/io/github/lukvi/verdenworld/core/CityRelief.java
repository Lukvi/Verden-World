package io.github.lukvi.verdenworld.core;

/**
 * Relevo das capitais, aplicado sobre o platô de cada uma. Dos livros: o Castelo do Crepúsculo fica
 * sobre uma colina acima de Jord; Nagdaar é uma capital de ruas íngremes em torno da fortaleza;
 * Veroogh ocupa um vale cercado de montanhas; um rio artificial corta Flerin rumo ao leste.
 * Alturas, larguras e traçados são adaptações de gameplay.
 */
public final class CityRelief {
    /** Meia largura da água e do cais do rio de Flerin. */
    public static final int RIVER_HALF = 7, QUAY = 4;
    /** O rio entra pelo oeste, atravessa a cidade e segue para o leste. */
    public static final int RIVER_FROM = -900, RIVER_TO = 28000;

    private CityRelief() { }

    /** Linha central do rio de Flerin, relativa ao centro da cidade. */
    public static double riverZ(double dx) {
        return -155 + 7 * Math.sin(dx / 130.0) + 3 * Math.sin(dx / 47.0);
    }

    /** Altura do terreno em (dx, dz) a partir do centro da localidade, dado o platô h. */
    public static double apply(String id, double dx, double dz, double h) {
        switch (id) {
            case "jord": {
                // Colina do castelo, com encosta longa sobre a cidade e leve ondulação.
                h += 40 * ramp(Math.hypot(dx - 45, dz + 55), 112, 360);
                return h + 3.0 * wave(dx, dz, 150) * fade(Math.hypot(dx, dz), 120, 640);
            }
            case "nagdaar": {
                h += 42 * ramp(Math.hypot(dx, dz), 112, 430);
                // Lombadas que deixam as ruas íngremes.
                return h + 8.0 * wave(dx, dz, 105) * fade(Math.hypot(dx, dz), 120, 640);
            }
            case "veroogh": {
                double r = Math.hypot(dx, dz);
                h += 20 * ramp(Math.hypot(dx - 8, dz + 45), 100, 280);
                if (r > 640) {
                    double rise = smooth((r - 640) / 330) * (1 - smooth((r - 1250) / 500));
                    h += rise * (70 + 34 * wave(dx, dz, 260) + 16 * wave(dx + 400, dz - 250, 90));
                }
                return h;
            }
            default:
                return h;
        }
    }

    private static double ramp(double distance, double top, double foot) {
        return 1 - smooth((distance - top) / (foot - top));
    }

    /** Zero junto ao castelo e fora da cidade, um no casario. */
    private static double fade(double distance, double from, double to) {
        return smooth((distance - from) / 70) * (1 - smooth((distance - to) / 120));
    }

    private static double wave(double x, double z, double length) {
        double k = 2 * Math.PI / length;
        return 0.6 * Math.sin(x * k * 0.83 + z * k * 0.31) * Math.cos(z * k * 0.74 - x * k * 0.22)
                + 0.4 * Math.sin((x + z) * k * 0.57 + 1.7);
    }

    private static double smooth(double v) {
        v = v < 0 ? 0 : v > 1 ? 1 : v;
        return v * v * (3 - 2 * v);
    }
}
