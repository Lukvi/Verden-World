package io.github.lukvi.verdenworld.core;

/** Filtros geométricos para a percepção local das patrulhas. */
public final class PatrolThreatPolicy {
    private PatrolThreatPolicy() { }

    public static boolean isWithinAlertRadius(double squaredDistance, double radius) {
        if (!Double.isFinite(squaredDistance) || !Double.isFinite(radius)
                || squaredDistance < 0.0 || radius < 0.0) return false;
        return squaredDistance <= radius * radius;
    }

    /** Selects localized patrol feedback without coupling the policy to game entities. */
    public static String alertTranslationKey(boolean lycanthrope) {
        return lycanthrope ? "message.verden_world.guard_alert_lycanthrope"
                : "message.verden_world.guard_alert";
    }
}
