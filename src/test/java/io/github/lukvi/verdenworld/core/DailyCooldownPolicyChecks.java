package io.github.lukvi.verdenworld.core;

public final class DailyCooldownPolicyChecks {
    public static void main(String[] args) {
        require(DailyCooldownPolicy.untilNextDay(0, 24000) == 24000,
                "tick zero expires at the first day boundary");
        require(DailyCooldownPolicy.untilNextDay(1, 24000) == 24000,
                "cooldown lasts through the remainder of the current day");
        require(DailyCooldownPolicy.untilNextDay(23999, 24000) == 24000,
                "last tick of day expires at the next boundary");
        require(DailyCooldownPolicy.untilNextDay(24000, 24000) == 48000,
                "exact day boundary expires at the following boundary");
        require(DailyCooldownPolicy.untilNextDay(24001, 24000) == 48000,
                "cooldown remains active during the next day");
        require(DailyCooldownPolicy.untilNextDay(Long.MAX_VALUE - 2, 24000) == Long.MAX_VALUE,
                "overflow saturates safely");
        expectInvalid(-1, 24000);
        expectInvalid(0, 0);
        expectInvalid(0, -1);
        System.out.println("DailyCooldownPolicyChecks: OK");
    }

    private static void expectInvalid(long tick, long dayLength) {
        try {
            DailyCooldownPolicy.untilNextDay(tick, dayLength);
            throw new AssertionError("invalid cooldown inputs must be rejected");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
