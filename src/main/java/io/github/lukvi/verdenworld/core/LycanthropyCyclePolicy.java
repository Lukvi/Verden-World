package io.github.lukvi.verdenworld.core;

/**
 * Calendário de transformação da licantropia.
 *
 * A lua cheia no dia 14 de cada mês de 28 dias é uma convenção de gameplay;
 * a dependência da lua cheia para a transformação vem da referência narrativa.
 */
public final class LycanthropyCyclePolicy {
    public static final int FULL_MOON_DAY = 14;

    /**
     * Somente jogadores e aldeões podem carregar a infecção persistente.
     * A proteção de residentes especiais evita transformar NPCs identificados.
     */
    public static boolean canBeInfected(boolean player, boolean villager, boolean protectedResident) {
        return (player || villager) && !protectedResident;
    }

    /** Reaplica os bônus perto do fim para manter coerente a forma persistente. */
    public static boolean shouldRefreshTransformationEffect(boolean transformed, int remainingTicks) {
        return transformed && remainingTicks <= 100;
    }

    private LycanthropyCyclePolicy() { }

    /** Primeiro dia de lua cheia estritamente posterior ao dia da infecção. */
    public static long nextFullMoonDay(long infectedDay) {
        long day = Math.max(1L, infectedDay);
        int dayOfMonth = (int) Math.floorMod(day - 1L, VerdenCalendar.DAYS_PER_MONTH) + 1;
        int daysToMoon = dayOfMonth < FULL_MOON_DAY
                ? FULL_MOON_DAY - dayOfMonth
                : VerdenCalendar.DAYS_PER_MONTH - dayOfMonth + FULL_MOON_DAY;
        return day > Long.MAX_VALUE - daysToMoon ? Long.MAX_VALUE : day + daysToMoon;
    }

    /** Dias restantes a partir do dia atual; zero quando a lua cheia já chegou. */
    public static long daysUntilFullMoon(long infectedDay, long currentDay) {
        long infection = Math.max(1L, infectedDay);
        long current = Math.max(infection, Math.max(1L, currentDay));
        return Math.max(0L, nextFullMoonDay(infection) - current);
    }

    public static boolean isDue(long infectedDay, long currentDay) {
        return Math.max(1L, currentDay) >= nextFullMoonDay(infectedDay);
    }
}
