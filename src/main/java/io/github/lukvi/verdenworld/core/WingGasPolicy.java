package io.github.lukvi.verdenworld.core;

/** O gás das Asas de Ferro: quanto cada manobra gasta e como o reservatório enche. */
public final class WingGasPolicy {
    private WingGasPolicy() { }

    public static final float FULL = 100.0F, TAKEOFF = 25.0F, BURST = 20.0F;
    /** Por tick: propulsão contínua, planar pairando, recarga no chão e no ar. */
    public static final float THRUST = 0.8F, HOVER = 0.4F, GROUND = 2.5F, AIR = 0.12F;

    public static float spend(float gas, float cost) {
        return Math.max(0.0F, gas - cost);
    }

    public static float refill(float gas, boolean onGround) {
        return Math.min(FULL, gas + (onGround ? GROUND : AIR));
    }
}
