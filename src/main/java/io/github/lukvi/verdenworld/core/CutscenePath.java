package io.github.lukvi.verdenworld.core;

/**
 * Um plano de câmera das cenas: ela gira em volta de um centro (o jogador ou um ponto do mundo),
 * aproximando, afastando e subindo ao longo do plano. Java puro.
 */
public final class CutscenePath {
    /**
     * @param follow      o centro é o jogador, onde ele estiver; cx, cy e cz são ignorados
     * @param angle0      ângulo em graus: 0 fica a leste do centro, 90 ao sul
     * @param lift        altura, acima do centro, do ponto para onde a câmera olha
     */
    public record Shot(boolean follow, double cx, double cy, double cz, float angle0, float angle1,
                       float radius0, float radius1, float height0, float height1, float lift, int ticks) { }

    /** Posição da câmera e para onde ela olha. */
    public record Pose(double x, double y, double z, double lookX, double lookY, double lookZ) {
        public float yaw() {
            return (float) Math.toDegrees(Math.atan2(-(lookX - x), lookZ - z));
        }

        public float pitch() {
            return (float) -Math.toDegrees(Math.atan2(lookY - y, Math.hypot(lookX - x, lookZ - z)));
        }
    }

    private CutscenePath() { }

    public static Pose pose(Shot shot, float age, double subjectX, double subjectY, double subjectZ) {
        float k = Math.max(0, Math.min(1, age / Math.max(1, shot.ticks())));
        // Começa e termina devagar.
        float s = k * k * (3 - 2 * k);
        double x = shot.follow() ? subjectX : shot.cx();
        double y = shot.follow() ? subjectY : shot.cy();
        double z = shot.follow() ? subjectZ : shot.cz();
        double angle = Math.toRadians(mix(shot.angle0(), shot.angle1(), s));
        double radius = mix(shot.radius0(), shot.radius1(), s);
        return new Pose(x + Math.cos(angle) * radius, y + mix(shot.height0(), shot.height1(), s),
                z + Math.sin(angle) * radius, x, y + shot.lift(), z);
    }

    private static double mix(float a, float b, float k) {
        return a + (b - a) * k;
    }
}
