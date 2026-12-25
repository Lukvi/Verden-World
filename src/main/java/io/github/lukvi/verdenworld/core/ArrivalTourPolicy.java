package io.github.lukvi.verdenworld.core;

public final class ArrivalTourPolicy {
    public static final int DURATION_TICKS = 180;
    public static final int SHOT_COUNT = 4;
    private static final float[] YAW_TARGETS = {-52.0F, -18.0F, 28.0F, 58.0F};
    private static final float[] PITCH_TARGETS = {7.0F, 2.0F, 9.0F, 3.0F};
    private ArrivalTourPolicy() { }
    public record Camera(float yawOffset, float pitch) { }
    public static Camera camera(long elapsedTicks, float originalPitch) {
        long tick = Math.max(0L, Math.min(DURATION_TICKS, elapsedTicks));
        double shot = tick / (double) (DURATION_TICKS / SHOT_COUNT);
        int index = Math.min(SHOT_COUNT - 1, (int) shot);
        double eased = smooth(Math.min(1.0, shot - index));
        float fromYaw = index == 0 ? -70.0F : YAW_TARGETS[index - 1];
        float fromPitch = index == 0 ? originalPitch : PITCH_TARGETS[index - 1];
        return new Camera(lerp(fromYaw, YAW_TARGETS[index], eased),
                lerp(fromPitch, PITCH_TARGETS[index], eased));
    }
    public static int shot(long elapsedTicks) {
        return Math.min(SHOT_COUNT - 1,
                (int) (Math.max(0L, elapsedTicks) / (DURATION_TICKS / SHOT_COUNT)));
    }
    public static float fade(long elapsedTicks) {
        long tick = Math.max(0L, elapsedTicks);
        if (tick < 18) return 1.0F - tick / 18.0F;
        if (tick > DURATION_TICKS - 18)
            return Math.min(1.0F, (tick - (DURATION_TICKS - 18)) / 18.0F);
        return 0.0F;
    }
    private static double smooth(double t) { return t * t * (3.0 - 2.0 * t); }
    private static float lerp(float a, float b, double t) { return (float) (a + (b - a) * t); }
}
