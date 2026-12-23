package io.github.lukvi.verdenworld.core;

/** Cálculos de prazo para efeitos que devem expirar na próxima virada de dia. */
public final class DailyCooldownPolicy {
    private DailyCooldownPolicy() { }

    public static long untilNextDay(long worldTick, long ticksPerDay) {
        if (worldTick < 0L) throw new IllegalArgumentException("worldTick must not be negative");
        if (ticksPerDay <= 0L) throw new IllegalArgumentException("ticksPerDay must be positive");
        long remainder = worldTick % ticksPerDay;
        long remaining = ticksPerDay - remainder;
        return worldTick > Long.MAX_VALUE - remaining ? Long.MAX_VALUE : worldTick + remaining;
    }
}
