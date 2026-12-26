package io.github.lukvi.verdenworld.core;

/** Quando os soldados de Nagdaar fecham a ponte da Interseção. A frequência é regra de jogo. */
public final class BlockadePolicy {
    public static final int CYCLE_DAYS = 7;
    private static final int DAY_IN_CYCLE = 3;

    private BlockadePolicy() { }

    public static long day(long timeOfDay) { return Math.floorDiv(timeOfDay, 24000L); }

    /** O quarto dia de cada semana, ou um dia forçado por comando. */
    public static boolean active(long day, long forcedDay) {
        return day == forcedDay || Math.floorMod(day, (long) CYCLE_DAYS) == DAY_IN_CYCLE;
    }
}
