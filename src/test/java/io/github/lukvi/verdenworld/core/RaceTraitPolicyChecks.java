package io.github.lukvi.verdenworld.core;

public final class RaceTraitPolicyChecks {
    public static void main(String[] args) {
        check(RaceTraitPolicy.traitFor("Elfo Noturno") == RaceTraitPolicy.Trait.ELF_EARS);
        check(RaceTraitPolicy.traitFor("Tauren") == RaceTraitPolicy.Trait.TAUREN_HORNS);
        check(RaceTraitPolicy.traitFor("Pandarino") == RaceTraitPolicy.Trait.PANDA);
        check(RaceTraitPolicy.traitFor("Humano") == RaceTraitPolicy.Trait.NONE);
        check(RaceTraitPolicy.traitFor(null) == RaceTraitPolicy.Trait.NONE);
        System.out.println("RaceTraitPolicyChecks: OK");
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
}
