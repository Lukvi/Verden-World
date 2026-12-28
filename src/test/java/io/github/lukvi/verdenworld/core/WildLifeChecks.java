package io.github.lukvi.verdenworld.core;

public final class WildLifeChecks {
    public static void main(String[] args) {
        check(WildLife.active(WildLife.Kind.BUTTERFLY, 6000, false));
        check(!WildLife.active(WildLife.Kind.BUTTERFLY, 6000, true));
        check(!WildLife.active(WildLife.Kind.SONGBIRD, 18000, false));
        check(WildLife.active(WildLife.Kind.GULL, 6000, true));
        check(WildLife.Variant.byIndex(-1) == WildLife.Variant.PEIXE_RUBRO);
        check(WildLife.active(WildLife.Kind.FROG, 18000, false));
        check(!WildLife.active(WildLife.Kind.FROG, 6000, false));
        check(WildLife.active(WildLife.Kind.FISH, 18000, true));
        System.out.println("WildLifeChecks: OK");
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
}
