package io.github.lukvi.verdenworld.core;

/** Limites para consignação física de produtos de oficinas ao estoque regional. */
public final class MarketConsignmentPolicy {
    public static final int MAX_UNITS_PER_ITEM_PER_CYCLE = 8;

    private MarketConsignmentPolicy() { }

    /** Exige identificação explícita para não consumir baús comuns do jogador. */
    public static boolean isConsignmentContainer(String customName) {
        if (customName == null || customName.isBlank()) return false;
        String normalized = java.text.Normalizer.normalize(customName.trim(),
                java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(java.util.Locale.ROOT);
        return normalized.equals("consignacao") || normalized.equals("consignacao de verden");
    }

    /** Normaliza a chave regional antes de consultar eventos e cotações. */
    public static String normalizeRegion(String region) {
        if (region == null || region.isBlank()) return null;
        return region.trim().toLowerCase(java.util.Locale.ROOT);
    }

    public static int transferCount(int availableItems, int currentStock, int maximumStock) {
        return transferCount(availableItems, currentStock, maximumStock, MAX_UNITS_PER_ITEM_PER_CYCLE);
    }

    /** Limita o total transferido para a região/produto durante o ciclo atual. */
    public static int transferCount(int availableItems, int currentStock, int maximumStock,
                                    int remainingCycleBudget) {
        if (availableItems <= 0 || maximumStock <= 0 || remainingCycleBudget <= 0) return 0;
        int capacity = Math.max(0, maximumStock - Math.max(0, currentStock));
        return Math.min(remainingCycleBudget, Math.min(availableItems, capacity));
    }
}
