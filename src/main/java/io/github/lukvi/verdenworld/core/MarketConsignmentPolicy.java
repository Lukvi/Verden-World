package io.github.lukvi.verdenworld.core;

/** Limites para consignação física de produtos de oficinas ao estoque regional. */
public final class MarketConsignmentPolicy {
    public static final int MAX_UNITS_PER_ITEM_PER_CYCLE = 8;

    private MarketConsignmentPolicy() { }

    public static int transferCount(int availableItems, int currentStock, int maximumStock) {
        if (availableItems <= 0 || maximumStock <= 0) return 0;
        int capacity = Math.max(0, maximumStock - Math.max(0, currentStock));
        return Math.min(MAX_UNITS_PER_ITEM_PER_CYCLE, Math.min(availableItems, capacity));
    }
}
