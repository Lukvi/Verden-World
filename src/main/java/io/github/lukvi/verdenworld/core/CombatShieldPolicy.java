package io.github.lukvi.verdenworld.core;

/** Resolução determinística de barreiras que absorvem uma quantidade explícita de golpes. */
public final class CombatShieldPolicy {
    public record Shield(int hitsRemaining, long expiresAtTick) {
        public Shield {
            if (hitsRemaining < 1 || hitsRemaining > 100 || expiresAtTick < 0) {
                throw new IllegalArgumentException("Barreira inválida");
            }
        }
    }

    public record Result(boolean blocked, Shield next) { }

    private CombatShieldPolicy() { }

    public static Result absorb(Shield shield, long nowTick, boolean incomingAttack) {
        if (shield == null) return new Result(false, null);
        if (nowTick < 0 || (shield.expiresAtTick() > 0 && nowTick >= shield.expiresAtTick())) {
            return new Result(false, null);
        }
        if (!incomingAttack) return new Result(false, shield);
        int remaining = shield.hitsRemaining() - 1;
        return new Result(true, remaining > 0
                ? new Shield(remaining, shield.expiresAtTick()) : null);
    }
}
