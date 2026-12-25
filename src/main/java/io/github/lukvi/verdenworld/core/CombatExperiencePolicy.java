package io.github.lukvi.verdenworld.core;

/** Recompensa curta e limitada para derrotar inimigos hostis; é progressão de gameplay. */
public final class CombatExperiencePolicy {
    public static final int KILL_COOLDOWN_TICKS = 20;
    private static final int MINIMUM_EXPERIENCE = 2;
    private static final int MAXIMUM_EXPERIENCE = 10;

    private CombatExperiencePolicy() { }

    public static int experienceForHostile(float maximumHealth) {
        if (!Float.isFinite(maximumHealth) || maximumHealth <= 0.0F) return 0;
        int scaled = (int) Math.ceil(maximumHealth / 10.0D);
        return Math.max(MINIMUM_EXPERIENCE, Math.min(MAXIMUM_EXPERIENCE, scaled));
    }

    public static long cooldownUntil(long now) {
        if (now < 0L) now = 0L;
        return now > Long.MAX_VALUE - KILL_COOLDOWN_TICKS
                ? Long.MAX_VALUE : now + KILL_COOLDOWN_TICKS;
    }
}
