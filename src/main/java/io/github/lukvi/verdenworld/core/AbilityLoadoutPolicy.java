package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Normalização do conjunto de habilidades equipadas; regra de interface/gameplay, não canônica. */
public final class AbilityLoadoutPolicy {
    private AbilityLoadoutPolicy() { }

    public record Result(boolean valid, List<String> slots) {
        public Result {
            slots = List.copyOf(slots);
        }
    }

    /**
     * Equipa uma habilidade em um único espaço. Se ela já estiver equipada,
     * move-a para o novo espaço em vez de ocupar duas teclas com o mesmo feitiço.
     */
    public static Result equip(List<String> current, String abilityId, int slot, int slotCount) {
        if (slotCount <= 0 || slot < 0 || slot >= slotCount
                || abilityId == null || abilityId.isBlank()) {
            return new Result(false, List.of());
        }

        List<String> updated = new ArrayList<>(slotCount);
        for (int index = 0; index < slotCount; index++) {
            String existing = current != null && index < current.size() ? current.get(index) : "";
            updated.add(existing == null ? "" : existing);
        }

        // Saneia também barras antigas que já tenham sido salvas com duplicatas.
        Set<String> seen = new HashSet<>();
        for (int index = 0; index < slotCount; index++) {
            String existing = updated.get(index);
            if (!existing.isBlank() && !seen.add(existing)) updated.set(index, "");
        }
        for (int index = 0; index < slotCount; index++) {
            if (index != slot && abilityId.equals(updated.get(index))) updated.set(index, "");
        }
        updated.set(slot, abilityId);
        return new Result(true, updated);
    }
}
