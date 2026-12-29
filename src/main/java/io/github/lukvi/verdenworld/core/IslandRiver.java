package io.github.lukvi.verdenworld.core;

/**
 * O rio de Karamarraw. Dos livros: uma linha de água, de temperatura amena, que corta a ilha em duas
 * partes e se transforma numa enorme cachoeira desaguando no mar. O traçado e as medidas são
 * adaptações de gameplay: corre do alto, ao sul, até o penhasco da costa norte, num vale aberto entre
 * terras altas. Coordenadas relativas ao centro da ilha.
 */
public final class IslandRiver {
    private IslandRiver() { }

    /** Altura da água, meia largura do leito e onde ele nasce, ao sul. */
    public static final int LEVEL = 81, HALF = 9, SOURCE_Z = 13_600;
    /** Até onde o relevo muda, de cada lado; comprimento do dique da nascente. */
    public static final int REACH = 330, DIKE = 220;
    /** Onde o promontório do norte acaba em penhasco: ali começa o mar de verdade. */
    public static final int MOUTH_Z = -8940;

    /** Distância até o meio do leito. Ele passa a oeste da clareira do centro. */
    public static double off(double dx, double dz) {
        return Math.abs(dx - x(dz));
    }

    public static double x(double dz) {
        return -520 + 55 * Math.sin(dz / 700.0) + 25 * Math.sin(dz / 190.0);
    }

    /** A lâmina d'água da cachoeira, logo ao norte do penhasco. */
    static boolean falls(double dz) {
        return dz < MOUTH_Z && dz >= MOUTH_Z - 4;
    }

    static boolean water(double off, double dz) {
        return off <= HALF && dz <= SOURCE_Z;
    }

    /** Terras altas dos dois lados e, dentro delas, o vale com o leito. */
    static double shape(double off, double dz, double h) {
        double end = 1 - smooth((dz - SOURCE_Z) / DIKE);
        double high = Math.max(h, h + (LEVEL + 9 - h) * (1 - smooth((off - 90) / (REACH - 90))));
        double valley;
        if (off <= HALF) valley = LEVEL - 4;
        else valley = LEVEL + 1 + (high - (LEVEL + 1)) * smooth((off - HALF - 3) / 70);
        // Depois da nascente o vale se fecha em terra alta.
        return dz <= SOURCE_Z ? valley : h + (Math.max(h, LEVEL + 2) - h) * end * (1 - smooth((off - 90) / 200));
    }

    private static double smooth(double v) {
        v = v < 0 ? 0 : v > 1 ? 1 : v;
        return v * v * (3 - 2 * v);
    }
}
