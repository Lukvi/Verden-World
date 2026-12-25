package io.github.lukvi.verdenworld.core;

import java.util.LinkedHashMap;
import java.util.Map;

/** Recargas independentes por receita, com migração do tick global legado. */
public final class WorkshopCooldownLedger {
    private static final int MAX_ENTRIES = 64;
    private final Map<String, Long> productionTicks = new LinkedHashMap<>();

    public boolean canProduce(String recipeKey, long worldTick, long legacyTick, long cooldownTicks) {
        if (recipeKey == null || recipeKey.isBlank() || recipeKey.length() > 128) return false;
        return WorkshopCooldownPolicy.canProduce(worldTick,
                productionTicks.getOrDefault(recipeKey, legacyTick), cooldownTicks);
    }

    public void markProduced(String recipeKey, long worldTick) {
        if (recipeKey == null || recipeKey.isBlank() || recipeKey.length() > 128) return;
        productionTicks.put(recipeKey, worldTick);
        while (productionTicks.size() > MAX_ENTRIES)
            productionTicks.remove(productionTicks.keySet().iterator().next());
    }

    public Map<String, Long> snapshot() { return Map.copyOf(productionTicks); }

    public void restore(Map<String, Long> saved) {
        productionTicks.clear();
        if (saved == null) return;
        saved.entrySet().stream()
                .filter(e -> e.getKey() != null && !e.getKey().isBlank()
                        && e.getKey().length() <= 128 && e.getValue() != null)
                .sorted(Map.Entry.comparingByKey()).limit(MAX_ENTRIES)
                .forEach(e -> productionTicks.put(e.getKey(), e.getValue()));
    }
}
