package io.github.lukvi.verdenworld.core;

/** Normaliza valores de Aura antes de apresentá-los no HUD. */
public final class AuraHudPolicy {
    private AuraHudPolicy() { }

    public static int normalizeMaximum(int maximum) {
        return Math.max(1, maximum);
    }

    public static int normalizeCurrent(int current, int maximum) {
        return Math.max(0, Math.min(current, normalizeMaximum(maximum)));
    }

    public static int percentage(int current, int maximum) {
        int safeMaximum = normalizeMaximum(maximum);
        int safeCurrent = normalizeCurrent(current, safeMaximum);
        return (int) ((long) safeCurrent * 100L / safeMaximum);
    }

    /** Alerta visual discreto quando a reserva chega a um quarto ou menos. */
    public static boolean isLow(int current, int maximum) {
        return percentage(current, maximum) <= 25;
    }

    public static int filledSegments(int current, int maximum, int segmentCount) {
        if (segmentCount <= 0) return 0;
        int safeMaximum = normalizeMaximum(maximum);
        int safeCurrent = normalizeCurrent(current, safeMaximum);
        // int máximo × int máximo cabe em long; evita overflow e perda de frações.
        return (int) ((long) safeCurrent * (long) segmentCount / (long) safeMaximum);
    }
}
