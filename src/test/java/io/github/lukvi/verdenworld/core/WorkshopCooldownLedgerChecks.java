package io.github.lukvi.verdenworld.core;

import java.util.Map;

public final class WorkshopCooldownLedgerChecks {
    public static void main(String[] args) {
        WorkshopCooldownLedger ledger = new WorkshopCooldownLedger();
        require(ledger.canProduce("carpenter:crate", 0L, Long.MIN_VALUE, 1800L), "new recipe is ready");
        ledger.markProduced("carpenter:crate", 0L);
        require(!ledger.canProduce("carpenter:crate", 1799L, Long.MIN_VALUE, 1800L), "same recipe observes its own cooldown");
        require(ledger.canProduce("carpenter:stool", 1200L, Long.MIN_VALUE, 1600L), "another recipe is not blocked by crate production");
        ledger.markProduced("carpenter:stool", 1200L);
        require(ledger.canProduce("carpenter:crate", 1800L, Long.MIN_VALUE, 1800L), "crate becomes ready at its own boundary");
        require(!ledger.canProduce("carpenter:stool", 2799L, Long.MIN_VALUE, 1600L), "stool cooldown remains independent");
        require(!ledger.canProduce("carpenter:table", 1000L, 500L, 2400L), "legacy cooldown is used for unmigrated recipes");
        require(ledger.canProduce("carpenter:crate", 1800L, 500L, 1800L), "per-recipe timestamp takes precedence");
        WorkshopCooldownLedger restored = new WorkshopCooldownLedger();
        restored.restore(ledger.snapshot());
        require(!restored.canProduce("carpenter:stool", 2799L, Long.MIN_VALUE, 1600L), "cooldowns survive serialization round-trip");
        restored.restore(Map.of("bad".repeat(60), 1L, "valid", 25L));
        require(restored.canProduce("valid", 26L, Long.MIN_VALUE, 1L), "valid key restored after its cooldown boundary");
        require(!restored.canProduce("bad".repeat(60), 100L, Long.MIN_VALUE, 1L), "oversized recipe keys are rejected");
        System.out.println("WorkshopCooldownLedgerChecks: OK");
    }
    private static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
