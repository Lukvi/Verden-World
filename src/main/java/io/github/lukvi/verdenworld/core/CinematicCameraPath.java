package io.github.lukvi.verdenworld.core;

/**
 * Trajetória determinística da câmera da introdução.
 * Coordenadas relativas ao cenário: na rua, a câmera acompanha o carro;
 * no salão, percorre planos curtos ao redor de Lys.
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

        // Plano de abertura: a câmera observa a rua em diagonal e acompanha
        // o avanço real do veículo, em vez de deixar o carro atravessar um quadro fixo.
        if (stage == 0) {
            double carZ = -12.0 + Math.min(30.0, ticks / 2.0);
            double cameraX = lerp(8.5, 6.8, progress);
            double cameraY = 2.35 + Math.sin(ticks * 0.025) * 0.035;
            double cameraZ = lerp(21.5, 19.0, progress);
            return lookAt(cameraX, cameraY, cameraZ,
                    0.0, 2.35, carZ, 0.0F, 0.0F);
        }

        // Plano de impacto: aproximação baixa do carro e tremor único,
        // amortecido rapidamente para não causar desconforto visual.
        if (stage == 1) {
            double decay = 1.0 - Math.min(1.0, ticks / 55.0);
            double shake = Math.sin(ticks * 0.85) * 0.055 * decay;
            double bob = Math.cos(ticks * 0.9) * 0.025 * decay;
            Pose aimed = lookAt(5.4 + shake, 1.45 + bob, 22.5,
                    0.0, 1.75, 16.0, 0.0F, 0.0F);
            return new Pose(aimed.x(), aimed.y(), aimed.z(),
                    wrapDegrees(aimed.yaw() + (float) (Math.sin(ticks * 0.8) * 3.8 * decay)),
                    aimed.pitch() + (float) (Math.cos(ticks * 0.75) * 2.4 * decay));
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

    private static Pose lookAt(double x, double y, double z,
                               double targetX, double targetY, double targetZ,
                               float yawOffset, float pitchOffset) {
        double dx = targetX - x;
        double dy = targetY - (y + 1.62);
        double dz = targetZ - z;
        double horizontal = Math.hypot(dx, dz);
        float yaw = (float) Math.toDegrees(Math.atan2(dx, -dz));
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, horizontal));
        return new Pose(x, y, z, wrapDegrees(yaw + yawOffset), pitch + pitchOffset);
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
