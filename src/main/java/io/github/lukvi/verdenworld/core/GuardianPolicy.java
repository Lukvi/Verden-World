package io.github.lukvi.verdenworld.core;

/** Fases e escudo elemental do Guardião Selado. Valores de gameplay. */
public final class GuardianPolicy {
    public static final float SHIELDED = 0.25F, EXPOSED = 1.25F;
    public static final int BROKEN_TICKS = 160, MELEE_HITS_TO_BREAK = 8;

    private GuardianPolicy() { }

    public static int phase(float healthRatio) {
        return healthRatio > 0.66F ? 1 : healthRatio > 0.33F ? 2 : 3;
    }

    /** Elemento (no sentido de SpellCombos) que quebra o escudo na fase. */
    public static String weakness(int phase) {
        return phase == 1 ? "fire" : phase == 2 ? "ice" : "storm";
    }

    public static float damageScale(boolean shielded) {
        return shielded ? SHIELDED : EXPOSED;
    }

    /** Intervalo entre golpes especiais: mais curto a cada fase. */
    public static int attackCooldown(int phase) {
        return 120 - (phase - 1) * 30;
    }
}
