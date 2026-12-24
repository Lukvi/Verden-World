package io.github.lukvi.verdenworld.core;

/** Empacotamento compacto e seguro dos contadores de recarga exibidos no HUD. */
public final class AbilityCooldownHudPolicy {
    private AbilityCooldownHudPolicy() { }

    public static int secondsFromTicks(long ticks) {
        if (ticks <= 0L) return 0;
        long seconds = ticks / 20L + (ticks % 20L == 0L ? 0L : 1L);
        return (int) Math.min(255L, seconds);
    }

    public static int packSeconds(int[] seconds) {
        if (seconds == null) return 0;
        int packed = 0;
        for (int slot = 0; slot < Math.min(4, seconds.length); slot++) {
            int value = Math.max(0, Math.min(255, seconds[slot]));
            packed |= value << (slot * 8);
        }
        return packed;
    }

    public static int secondsAt(int packed, int slot) {
        if (slot < 0 || slot >= 4) return 0;
        return (packed >>> (slot * 8)) & 0xFF;
    }
}
