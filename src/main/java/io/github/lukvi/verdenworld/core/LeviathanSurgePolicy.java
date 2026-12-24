package io.github.lukvi.verdenworld.core;

/** Limites da descarga de ondas do Leviatã; comportamento de combate é adaptação de gameplay. */
public final class LeviathanSurgePolicy {
    public static final double RANGE_SQUARED = 64.0;
    public static final int COOLDOWN_TICKS = 160;
    public static final float KNOCKBACK_STRENGTH = 1.15F;

    private LeviathanSurgePolicy() { }

    public static boolean canSurge(boolean touchingWater, boolean hasPlayerTarget,
                                   double distanceSquared, int cooldownTicks) {
        return touchingWater && hasPlayerTarget
                && Double.isFinite(distanceSquared)
                && distanceSquared >= 0.0
                && distanceSquared <= RANGE_SQUARED
                && cooldownTicks <= 0;
    }
}
