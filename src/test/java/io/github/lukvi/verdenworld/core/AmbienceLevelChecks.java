package io.github.lukvi.verdenworld.core;

public final class AmbienceLevelChecks {
    public static void main(String[] args) {
        check(AmbienceLevel.COMPLETOS.runs(2));
        check(AmbienceLevel.LEVES.runs(4) && !AmbienceLevel.LEVES.runs(2));
        check(!AmbienceLevel.DESLIGADOS.runs(0));
        check(AmbienceLevel.parse(" leves\n") == AmbienceLevel.LEVES);
        check(AmbienceLevel.parse("?") == AmbienceLevel.COMPLETOS);
        System.out.println("AmbienceLevelChecks: OK");
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
}
