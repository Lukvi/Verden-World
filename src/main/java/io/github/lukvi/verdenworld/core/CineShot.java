package io.github.lukvi.verdenworld.core;

/**
 * Um plano de câmera em torno de um ponto de interesse: distância, ângulo, altura e para onde olhar,
 * do início ao fim. Ângulos em graus, relativos à direção em que a cena começa.
 */
public record CineShot(int ticks, double fromRadius, double toRadius, double fromAngle, double toAngle,
                       double fromHeight, double toHeight, double fromLook, double toLook) {

    /** Posição relativa ao ponto de interesse e direção da câmera, em graus do Minecraft. */
    public record Pose(double x, double y, double z, float yaw, float pitch) { }

    public Pose pose(double age, double headingDegrees) {
        double t = Math.max(0, Math.min(1, age / ticks));
        double eased = t * t * (3 - 2 * t);
        double radius = mix(fromRadius, toRadius, eased);
        double angle = Math.toRadians(headingDegrees + mix(fromAngle, toAngle, eased));
        double x = Math.cos(angle) * radius, z = Math.sin(angle) * radius;
        double y = mix(fromHeight, toHeight, eased);
        double dy = mix(fromLook, toLook, eased) - y;
        float yaw = (float) Math.toDegrees(Math.atan2(x, -z));
        float pitch = (float) Math.toDegrees(Math.atan2(-dy, Math.hypot(x, z)));
        return new Pose(x, y, z, yaw, pitch);
    }

    private static double mix(double a, double b, double t) {
        return a + (b - a) * t;
    }
}
