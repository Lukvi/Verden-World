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
            case "geerd": {
                // Vila de encosta: ondulação leve por dentro, morros em volta.
                double r = Math.hypot(dx, dz);
                return h + 2.0 * wave(dx, dz, 120) * fade(r, 30, 200)
                        + 16.0 * Math.abs(wave(dx + 90, dz - 40, 230)) * smooth((r - 190) / 90) * (1 - smooth((r - 520) / 160));
            }
            case "hyjnottir":
            case "suttbahr":
            case "oerr":
            case "juttok": {
                double r = Math.hypot(dx, dz);
                return h + 3.0 * wave(dx, dz, 110) * fade(r, 30, 320);
            }
            case "hejury": {
                // Campos de cultivo levemente ondulados.
                double r = Math.hypot(dx, dz);
                return h + 2.0 * wave(dx, dz, 140) * fade(r, 40, 320);
            }
            case "verfaeg":
            case "hjam": {
                // Dunas em volta do povoado.
                double r = Math.hypot(dx, dz);
                return h + 9.0 * Math.abs(wave(dx, dz, 90)) * smooth((r - 165) / 60) * (1 - smooth((r - 520) / 140));
            }
            case "okse":
                return bay(dx, -dz, h);
            case "villaes":
                // Enseada a sudoeste, na direção das águas mais próximas do mapa.
                return bay((dx + dz) * -0.7071, (dz - dx) * 0.7071, h);
            default:
                return h;
        }
    }

    /** Distância do centro onde a praia de um povoado costeiro começa. */
    public static final int SHORE = 130;

    /**
     * Praia e enseada de Okse e Villaes: {@code d} cresce em direção à água e {@code side} corre ao
     * longo da costa. O terreno desce do casario até o fundo raso, com contorno irregular.
     */
    private static double bay(double side, double d, double h) {
        double edge = SHORE + 9 * Math.sin(side / 47.0) + 5 * Math.sin(side / 19.0);
        double down = smooth((d - edge) / 44);
        double along = 1 - smooth((Math.abs(side) - 110) / 90);
        double far = 1 - smooth((d - 330) / 90);
        double k = down * along * far;
        return h + (57 - h) * k;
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
