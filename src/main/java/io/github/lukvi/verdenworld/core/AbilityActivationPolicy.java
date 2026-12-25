package io.github.lukvi.verdenworld.core;

/** Regras mínimas de elegibilidade para ativar habilidades durante o combate. */
public final class AbilityActivationPolicy {
    private AbilityActivationPolicy() { }

    public static boolean canActivate(boolean alive, boolean spectator) {
        return alive && !spectator;
    }
}
