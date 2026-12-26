package io.github.lukvi.verdenworld.core;

/**
 * Sobrevoo de descoberta: a câmera parte alta, às costas do jogador, faz um arco
 * e desce olhando para o centro da capital.
 */
public final class CapitalFlyoverPath {
    public static final int DURATION_TICKS = 180;
    private static final double RADIUS = 22;
    private static final double SWEEP = Math.toRadians(70);

    /** Posição relativa ao jogador e direção da câmera, em graus do Minecraft. */
    public record Pose(double x, double y, double z, float yaw, float pitch) { }

    private CapitalFlyoverPath() { }

    /** (towardX, towardZ) aponta do jogador para o centro; (0, 0) usa o sul. */
    public static Pose pose(float age, double towardX, double towardZ) {
        double t = Math.max(0, Math.min(1, age / DURATION_TICKS));
        double eased = t * t * (3 - 2 * t);
        double heading = towardX == 0 && towardZ == 0 ? Math.PI / 2 : Math.atan2(towardZ, towardX);
        double angle = heading + Math.PI + SWEEP * (eased - 0.5);
        double x = Math.cos(angle) * RADIUS;
        double z = Math.sin(angle) * RADIUS;
        double y = 30 - 18 * eased;
        double dx = Math.cos(heading) * 24 - x;
        double dy = 3 - y;
        double dz = Math.sin(heading) * 24 - z;
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float pitch = (float) Math.toDegrees(Math.atan2(-dy, Math.sqrt(dx * dx + dz * dz)));
        return new Pose(x, y, z, yaw, pitch);
    }
}
