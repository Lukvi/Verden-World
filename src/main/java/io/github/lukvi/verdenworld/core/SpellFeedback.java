package io.github.lukvi.verdenworld.core;

import java.util.HashMap;
import java.util.Map;

/** Estado só visual do cliente: poses de conjuração e tremor de impacto. */
public final class SpellFeedback {
    public record Pose(String gesture, float progress, long until) { }

    private static final Map<Integer, Pose> POSES = new HashMap<>();
    private static double shakeX;
    private static double shakeY;
    private static double shakeZ;
    private static float shakeStrength;
    private static long shakeStart;

    private SpellFeedback() { }

    public static void pose(int entityId, String gesture, float progress, long now) {
        POSES.put(entityId, new Pose(gesture, progress, now + 2));
    }

    public static Pose pose(int entityId, long now) {
        Pose pose = POSES.get(entityId);
        if (pose != null && pose.until() < now) {
            POSES.remove(entityId);
            return null;
        }
        return pose;
    }

    public static void shake(double x, double y, double z, float strength, long millis) {
        shakeX = x;
        shakeY = y;
        shakeZ = z;
        shakeStrength = strength;
        shakeStart = millis;
    }

    /** Graus de tremor para quem está em (x, y, z); some em um quarto de segundo. */
    public static float shakeAt(double x, double y, double z, long millis) {
        float age = (millis - shakeStart) / 250.0F;
        if (age < 0 || age >= 1) return 0.0F;
        double distance = Math.sqrt((x - shakeX) * (x - shakeX) + (y - shakeY) * (y - shakeY)
                + (z - shakeZ) * (z - shakeZ));
        if (distance > 18) return 0.0F;
        return (float) (shakeStrength * (1 - age) * (1 - distance / 20.0));
    }
}
