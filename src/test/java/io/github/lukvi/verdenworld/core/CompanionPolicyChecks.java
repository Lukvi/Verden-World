package io.github.lukvi.verdenworld.core;

public final class CompanionPolicyChecks {
    public static void main(String[] args) {
        require(CompanionPolicy.ALL.size() == 3, "três candidatos");
        for (var companion : CompanionPolicy.ALL)
            for (int pick = -3; pick < 6; pick++) {
                require(companion.day().contains(CompanionPolicy.idle(companion, 1000, false, pick)), "fala de dia");
                require(companion.night().contains(CompanionPolicy.idle(companion, 15000, false, pick)), "fala de noite");
                require(companion.rain().contains(CompanionPolicy.idle(companion, 15000, true, pick)), "fala na chuva");
            }
        System.out.println("CompanionPolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
