package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Planeja o carregamento de inventários sem sobrescrever itens que já estavam no veículo.
 * É independente do Minecraft para permitir testes determinísticos.
 */
public final class CargoSlotPlanner {
    public record Allocation(int slot, String itemId, int quantity) { }

    private CargoSlotPlanner() { }

    public static List<Allocation> plan(List<String> preferredItems,
                                        Map<String, Integer> availableStock,
                                        boolean[] occupiedSlots,
                                        int maxPerStack) {
        if (preferredItems == null || availableStock == null || occupiedSlots == null
                || maxPerStack <= 0 || occupiedSlots.length == 0) return List.of();

        List<Allocation> allocations = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int nextSlot = 0;
        for (String itemId : preferredItems) {
            if (itemId == null || itemId.isBlank() || !seen.add(itemId)) continue;
            int available = Math.max(0, availableStock.getOrDefault(itemId, 0));
            if (available == 0) continue;
            while (nextSlot < occupiedSlots.length && occupiedSlots[nextSlot]) nextSlot++;
            if (nextSlot >= occupiedSlots.length) break;
            int quantity = Math.min(maxPerStack, available);
            allocations.add(new Allocation(nextSlot, itemId, quantity));
            occupiedSlots[nextSlot] = true;
            nextSlot++;
        }
        return List.copyOf(allocations);
    }
}
