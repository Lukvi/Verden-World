package io.github.lukvi.verdenworld.core;

public final class AbilityActivationPolicyChecks {
    public static void main(String[] args) {
        check(AbilityActivationPolicy.canActivate(true, false), "jogador vivo pode conjurar");
        check(!AbilityActivationPolicy.canActivate(false, false), "jogador morto não pode conjurar");
        check(!AbilityActivationPolicy.canActivate(true, true), "espectador não pode conjurar");
        check(!AbilityActivationPolicy.canActivate(false, true), "morto em espectador não pode conjurar");
        System.out.println("AbilityActivationPolicyChecks: elegibilidade de conjuração OK.");
    }

    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
    }
}
