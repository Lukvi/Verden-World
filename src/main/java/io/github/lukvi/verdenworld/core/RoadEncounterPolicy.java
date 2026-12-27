package io.github.lukvi.verdenworld.core;

/**
 * Filtros para encontros de estrada. Evita materializar viajantes para
 * espectadores ou durante tempestades; não define rotas canônicas.
 */
public final class RoadEncounterPolicy {
    private RoadEncounterPolicy() { }

    public static boolean shouldRoll(boolean spectator, boolean thunderstorm) {
        return !spectator && !thunderstorm;
    }

    public static boolean shouldSpawn(boolean travelerNearby, boolean nearSettlement) {
        return !travelerNearby && !nearSettlement;
    }

    public enum Kind { TRAVELER, PLEA, CARAVAN, AMBUSH }

    /** Sorteia o encontro com {@code roll} de 0 a 99. De noite há mais emboscadas; em paz, nenhuma. */
    public static Kind pick(int roll, boolean night, boolean peaceful) {
        int ambush = peaceful ? 0 : night ? 35 : 15;
        if (roll < ambush) return Kind.AMBUSH;
        if (roll < ambush + 20) return Kind.PLEA;
        if (roll < ambush + 40) return Kind.CARAVAN;
        return Kind.TRAVELER;
    }

    public static int chanceDenominator(boolean activeTravelEvent) {
        return activeTravelEvent ? 2 : 4;
    }
}
