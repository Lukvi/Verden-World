package io.github.lukvi.verdenworld.core;

/** Regras defensivas para aplicar a vida calculada pela ficha ao atributo do jogador. */
public final class CharacterHealthPolicy {
    public static final double MINIMUM_HEALTH = 1.0;
    /** Limite superior aceito pelo atributo vanilla de vida máxima. */
    public static final double MAXIMUM_HEALTH = 1024.0;

    private CharacterHealthPolicy() { }

    public static double clampMaximumHealth(double requested) {
        if (!Double.isFinite(requested)) return MINIMUM_HEALTH;
        return Math.max(MINIMUM_HEALTH, Math.min(MAXIMUM_HEALTH, requested));
    }

    /**
     * Preserva a proporção de vida atual quando a ficha altera a vida máxima.
     * Entradas corrompidas ou não finitas nunca propagam NaN para o jogador.
     */
    public static float preserveHealthRatio(float currentHealth, double previousMaximum,
                                            double newMaximum) {
        if (!Double.isFinite(newMaximum) || newMaximum <= 0.0) return 0.0F;
        double safeCurrent = Float.isFinite(currentHealth) ? Math.max(0.0, currentHealth) : 0.0;
        if (!Double.isFinite(previousMaximum) || previousMaximum <= 0.0) {
            return (float) Math.min(safeCurrent, newMaximum);
        }
        double ratio = Math.max(0.0, Math.min(1.0, safeCurrent / previousMaximum));
        return (float) Math.max(0.0, Math.min(newMaximum, ratio * newMaximum));
    }
}
