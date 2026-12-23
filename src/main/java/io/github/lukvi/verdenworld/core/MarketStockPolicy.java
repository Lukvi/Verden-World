package io.github.lukvi.verdenworld.core;

/** Limites seguros para o estoque regional persistente, sem overflow aritmético. */
public final class MarketStockPolicy {
    public static final int MAX_STOCK = 100_000;

    private MarketStockPolicy() { }

    public static int initial(int value) {
        return clamp(value);
    }

    public static int adjust(int current, int delta) {
        return clamp((long) current + delta);
    }

    private static int clamp(long value) {
        return (int) Math.max(0L, Math.min(MAX_STOCK, value));
    }
}
