package io.github.lukvi.verdenworld.core;

public final class GuardianPolicyChecks {
    public static void main(String[] args) {
        check(GuardianPolicy.phase(1.0F) == 1 && GuardianPolicy.phase(0.5F) == 2 && GuardianPolicy.phase(0.1F) == 3);
        for (int phase = 1; phase <= 3; phase++) {
            String element = GuardianPolicy.weakness(phase);
            check(SpellCombos.element(element.equals("ice") ? "frost" : element).equals(element));
        }
        check(GuardianPolicy.damageScale(true) < 1.0F && GuardianPolicy.damageScale(false) > 1.0F);
        check(GuardianPolicy.attackCooldown(3) < GuardianPolicy.attackCooldown(1));
        check(SpellFocus.bonus("seal_blade", "fire") > 1.0F);
        System.out.println("GuardianPolicyChecks ok");
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
}
