package io.github.lukvi.verdenworld.core;

/**
 * Ciclo de permanência dos viajantes criados por encontros de estrada.
 * Regra de gameplay; não estabelece rotas ou costumes canônicos.
 */
public final class TravelerDeparturePolicy {
    public static final long DEFAULT_LIFETIME_TICKS = 48_000L;

    private TravelerDeparturePolicy() { }

    public static long departureTick(long now, long lifetimeTicks) {
        if (lifetimeTicks <= 0L) return now;
        if (now > Long.MAX_VALUE - lifetimeTicks) return Long.MAX_VALUE;
        return now + lifetimeTicks;
    }

    public static boolean shouldDepart(long now, long departureTick,
                                       boolean playerNearby, boolean leashed, boolean hasPassengers) {
        return departureTick != Long.MAX_VALUE && now >= departureTick
                && !playerNearby && !leashed && !hasPassengers;
    }
}
