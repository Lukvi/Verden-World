package io.github.lukvi.verdenworld.core;

/** Fraquezas e marcos dos chefes de masmorra. Valores de gameplay. */
public final class BossPolicy {
    /** Amálgama, última fase: a cada ciclo o núcleo fica exposto por um tempo. */
    public static final int CORE_CYCLE = 260, CORE_OPEN = 110;
    public static final float CORE_EXPOSED = 2.0F, CORE_HIDDEN = 0.1F;

    private BossPolicy() { }

    public static String amalgamWeakness(int phase) {
        return phase == 3 ? "ice" : "fire";
    }

    public static boolean coreExposed(int ticksInPhase) {
        return ticksInPhase % CORE_CYCLE >= CORE_CYCLE - CORE_OPEN;
    }

    /** Razor: na metade da vida o eco dá lugar ao próprio. */
    public static boolean razorAwakens(float healthRatio) {
        return healthRatio <= 0.5F;
    }

    /** A sentinela percorre os quatro elementos dos selos. */
    public static String sentinelWeakness(int phase) {
        return phase == 1 ? "storm" : phase == 2 ? "ice" : "fire";
    }
}
