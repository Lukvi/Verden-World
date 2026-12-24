package io.github.lukvi.verdenworld.core;

public final class CombatExperiencePolicyChecks {
    public static void main(String[] args) {
        check(CombatExperiencePolicy.experienceForHostile(20.0F) == 2, "inimigo comum");
        check(CombatExperiencePolicy.experienceForHostile(31.0F) == 4, "escalonamento por vida");
        check(CombatExperiencePolicy.experienceForHostile(500.0F) == 10, "teto por abate");
        check(CombatExperiencePolicy.experienceForHostile(0.0F) == 0, "vida zero");
        check(CombatExperiencePolicy.experienceForHostile(Float.NaN) == 0, "NaN");
        check(CombatExperiencePolicy.cooldownUntil(100L) == 120L, "recarga");
        check(CombatExperiencePolicy.cooldownUntil(Long.MAX_VALUE - 2L) == Long.MAX_VALUE,
                "saturação de tick");
        System.out.println("CombatExperiencePolicyChecks: OK");
    }

    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
    }
}
