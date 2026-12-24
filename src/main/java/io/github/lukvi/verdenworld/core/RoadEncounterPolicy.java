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

    public static int chanceDenominator(boolean activeTravelEvent) {
        return activeTravelEvent ? 2 : 4;
    }
}
