package io.github.lukvi.verdenworld.core;

public final class WorkshopCooldownPolicyChecks {
    public static void main(String[] args) {
        require(WorkshopCooldownPolicy.canProduce(0L, Long.MIN_VALUE, 1200L),
                "first production is available");
        require(!WorkshopCooldownPolicy.canProduce(1199L, 0L, 1200L),
                "cooldown remains active before its boundary");
        require(WorkshopCooldownPolicy.canProduce(1200L, 0L, 1200L),
                "production is available at the exact boundary");
        require(WorkshopCooldownPolicy.canProduce(1500L, 0L, 1200L),
                "production is available after the cooldown");
        require(WorkshopCooldownPolicy.canProduce(10L, 1500L, 1200L),
                "world clock rollback starts a fresh timeline");
        require(!WorkshopCooldownPolicy.canProduce(100L, 0L, 0L),
                "zero cooldown is rejected");
        require(!WorkshopCooldownPolicy.canProduce(100L, 0L, -1L),
                "negative cooldown is rejected");
        require(!WorkshopCooldownPolicy.canProduce(Long.MAX_VALUE, Long.MAX_VALUE - 5L, 10L),
                "cooldown addition cannot overflow");
        require(WorkshopCooldownPolicy.canProduce(Long.MIN_VALUE, Long.MIN_VALUE, 1L),
                "minimum tick sentinel is treated as first production");
        System.out.println("WorkshopCooldownPolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
