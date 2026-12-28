package io.github.lukvi.verdenworld.core;

public final class BossPolicyChecks {
    public static void main(String[] args) {
        check(!BossPolicy.coreExposed(0) && BossPolicy.coreExposed(BossPolicy.CORE_CYCLE - 1));
        check(!BossPolicy.coreExposed(BossPolicy.CORE_CYCLE));
        check(BossPolicy.razorAwakens(0.5F) && !BossPolicy.razorAwakens(0.51F));
        check(BossPolicy.amalgamWeakness(1).equals("fire") && BossPolicy.amalgamWeakness(3).equals("ice"));
        check(SpellCombos.element("light").equals("light"));
        check(SpellFocus.bonus("razor_hat", "shadow") > 1.0F && SpellFocus.bonus("casthiel_seal", "light") > 1.0F);
        System.out.println("BossPolicyChecks ok");
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
}
