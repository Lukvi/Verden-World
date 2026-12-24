package io.github.lukvi.verdenworld.core;

/**
 * Trajetória determinística da câmera da introdução.
 * Coordenadas relativas ao cenário: na rua, a origem é a base da cidade;
 * no salão, é a base da sala e a câmera orbita Lys.
 */
public final class CinematicCameraPath {
    private CinematicCameraPath() { }

    public record Pose(double x, double y, double z, float yaw, float pitch) { }

    private record Shot(double fromAngle, double toAngle,
                        double fromRadius, double toRadius,
                        double targetHeight) { }

    public static Pose sample(int stage, long elapsedTicks) {
        long ticks = Math.max(0L, elapsedTicks);
        double progress = smooth(Math.min(1.0, ticks / 100.0));

        // A primeira parte acompanha a rua e mantém o veículo no eixo da visão.
        if (stage == 0) {
            double sway = Math.sin(ticks * 0.035);
            return new Pose(sway * 0.035, 1.0, 19.5 - 0.18 * progress,
                    wrapDegrees(180.0F + (float) (sway * 0.22)),
                    4.0F + (float) (sway * 0.08));
        }

        // O impacto usa um único tremor amortecido, não flashes repetitivos.
        if (stage == 1) {
            double decay = 1.0 - Math.min(1.0, ticks / 55.0);
            double shake = Math.sin(ticks * 0.85) * 0.07 * decay;
            double bob = Math.cos(ticks * 0.9) * 0.018 * decay;
            return new Pose(shake, 1.0 + bob, 19.5 - 0.10 * progress,
                    wrapDegrees(180.0F + (float) (Math.sin(ticks * 0.8) * 5.0 * decay)),
                    4.0F + (float) (Math.cos(ticks * 0.75) * 3.2 * decay));
        }

        Shot shot = switch (stage) {
            case 3 -> new Shot(-0.10, 0.15, 3.2, 3.7, 2.82);
            case 4 -> new Shot(0.15, -0.18, 3.7, 4.1, 2.78);
            case 5 -> new Shot(-0.18, -0.04, 4.1, 3.0, 2.70);
            case 6 -> new Shot(-0.04, 0.12, 3.0, 4.4, 2.88);
            default -> new Shot(0.0, -0.10, 3.6, 3.2, 2.86);
        };

        double angle = lerp(shot.fromAngle(), shot.toAngle(), progress);
        double radius = lerp(shot.fromRadius(), shot.toRadius(), progress);
        double bob = Math.sin(ticks * 0.07) * 0.012;
        double x = Math.sin(angle) * radius;
        double z = Math.cos(angle) * radius;
        double y = 1.0 + bob;

        // Mira para o tronco/rosto de Lys em vez de manter uma rotação fixa.
        double eyeY = y + 1.62;
        float yaw = (float) Math.toDegrees(Math.atan2(x, -z));
        float pitch = (float) -Math.toDegrees(
                Math.atan2(shot.targetHeight() - eyeY, Math.hypot(x, z)));
        return new Pose(x, y, z, yaw, pitch);
    }

    private static float wrapDegrees(float degrees) {
        float wrapped = degrees % 360.0F;
        if (wrapped >= 180.0F) wrapped -= 360.0F;
        if (wrapped < -180.0F) wrapped += 360.0F;
        return wrapped;
    }

    /**
     * Mistura duas poses consecutivas da mesma sala. O ângulo usa o caminho
     * mais curto, evitando que a câmera atravesse a sala ao cruzar ±180 graus.
     */
    public static Pose blend(Pose from, Pose to, double progress) {
        if (from == null || to == null) return to;
        double amount = smooth(Math.max(0.0, Math.min(1.0,
                Double.isFinite(progress) ? progress : 0.0)));
        float yawDelta = wrapDegrees(to.yaw() - from.yaw());
        return new Pose(
                lerp(from.x(), to.x(), amount),
                lerp(from.y(), to.y(), amount),
                lerp(from.z(), to.z(), amount),
                wrapDegrees(from.yaw() + yawDelta * (float) amount),
                (float) lerp(from.pitch(), to.pitch(), amount));
    }

    private static double smooth(double value) {
        return value * value * (3.0 - 2.0 * value);
    }

    private static double lerp(double from, double to, double amount) {
        return from + (to - from) * amount;
    }
}
