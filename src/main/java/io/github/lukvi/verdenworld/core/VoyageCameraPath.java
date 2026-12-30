package io.github.lukvi.verdenworld.core;

/** Câmera da cena de viagem: um arco em volta do veículo, descendo e aproximando. */
public final class VoyageCameraPath {
    public static final int DURATION_TICKS = 120;

    /** Posição relativa ao passageiro e direção da câmera, em graus do Minecraft. */
    public record Pose(double x, double y, double z, float yaw, float pitch) { }

    private VoyageCameraPath() { }

    public static Pose pose(float age, float heading) {
        double t = Math.max(0, Math.min(1, age / DURATION_TICKS));
        double eased = t * t * (3 - 2 * t);
        // Começa de frente e de lado, termina atrás, olhando para onde se vai.
        double angle = Math.toRadians(heading + 90 + 50 + 120 * eased);
        double radius = 13 - 5 * eased;
        double x = Math.cos(angle) * radius, z = Math.sin(angle) * radius;
        double y = 8 - 4 * eased;
        double dy = 1.0 - y;
        float yaw = (float) Math.toDegrees(Math.atan2(x, -z));
        float pitch = (float) Math.toDegrees(Math.atan2(-dy, Math.hypot(x, z)));
        return new Pose(x, y, z, yaw, pitch);
    }
}
