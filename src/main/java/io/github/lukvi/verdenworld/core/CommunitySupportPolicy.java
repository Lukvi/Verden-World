package io.github.lukvi.verdenworld.core;

/**
 * Regras para residentes que testemunham uma contribuição comunitária.
 * Distância e frequência são regras de gameplay, não cânone dos livros.
 */
public final class CommunitySupportPolicy {
    public static final double WITNESS_RADIUS = 24.0;

    private CommunitySupportPolicy() { }

    public static boolean shouldRecognize(double distanceSquared, long currentDay,
                                          boolean hasPreviousBond, long previousInteractionDay) {
        return Double.isFinite(distanceSquared)
                && distanceSquared >= 0.0
                && distanceSquared <= WITNESS_RADIUS * WITNESS_RADIUS
                && (!hasPreviousBond || currentDay > previousInteractionDay);
    }
}
