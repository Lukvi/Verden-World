package io.github.lukvi.verdenworld.core;

/**
 * Quantos habitantes ambientes existem e onde aparecem. A população acompanha o jogador pela
 * cidade inteira, em vez de ficar toda no centro. Os números são decisões de gameplay.
 */
public final class PopulationPolicy {
    /** Raio em volta do jogador onde se conta a população "ao redor". */
    public static final int LOCAL_RADIUS = 64;
    /** Não aparece ninguém colado no jogador. */
    public static final int MIN_SPAWN_DISTANCE = 14;
    public static final int MAX_SPAWN_DISTANCE = 60;

    private PopulationPolicy() { }

    private static boolean mountain(String kind) { return "cidade-montanha".equals(kind); }

    /** Distância do centro até onde a localidade tem moradores. */
    public static int extent(boolean capital, String kind) {
        return capital ? 380 : mountain(kind) ? 240 : 130;
    }

    public static int localCap(boolean capital, String kind) {
        return capital ? 26 : mountain(kind) ? 20 : 14;
    }

    /** Teto de habitantes carregados na localidade, para não pesar no jogo. */
    public static int totalCap(boolean capital, String kind) {
        return capital ? 90 : mountain(kind) ? 48 : 30;
    }

    public static int batch(boolean capital, String kind) {
        return capital ? 3 : mountain(kind) ? 2 : 1;
    }

    /** Ponto candidato num anel em volta do jogador: {x, z} relativos a ele. */
    public static int[] ringOffset(long seed) {
        long mixed = (seed ^ (seed >>> 31)) * 0x9E3779B97F4A7C15L;
        mixed ^= mixed >>> 29;
        double angle = Math.floorMod(mixed, 360L) * Math.PI / 180.0;
        int distance = MIN_SPAWN_DISTANCE
                + (int) Math.floorMod(mixed >>> 16, (long) (MAX_SPAWN_DISTANCE - MIN_SPAWN_DISTANCE + 1));
        return new int[]{(int) Math.round(Math.cos(angle) * distance), (int) Math.round(Math.sin(angle) * distance)};
    }

    /** Um quarto dos moradores fica em casa em cada turno de três horas, para as casas terem gente. */
    public static boolean staysHome(int identityHash, int minuteOfDay) {
        return Math.floorMod(identityHash + Math.floorMod(minuteOfDay, 1440) / 180, 4) == 0;
    }
}
