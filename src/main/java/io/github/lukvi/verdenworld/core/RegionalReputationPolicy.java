package io.github.lukvi.verdenworld.core;

/**
 * Reputação regional conquistada ao apoiar comunidades.
 * Limiares e descontos são regras de gameplay, não cânone dos livros.
 */
public final class RegionalReputationPolicy {
    public static final int MAX_REPUTATION = 100;
    public static final int REQUEST_REWARD = 5;
    public static final int DISCOUNT_STEP = 25;

    private RegionalReputationPolicy() { }

    public static int increase(int current, int amount) {
        if (amount <= 0) return clamp(current);
        return (int) Math.min(MAX_REPUTATION, (long) clamp(current) + amount);
    }

    public static int discount(int reputation) {
        return clamp(reputation) / DISCOUNT_STEP;
    }

    public static int purchasePrice(int basePrice, int reputation) {
        if (basePrice <= 0) return 1;
        return Math.max(1, basePrice - discount(reputation));
    }

    private static int clamp(int reputation) {
        return Math.max(0, Math.min(MAX_REPUTATION, reputation));
    }
}
