package io.github.lukvi.verdenworld.core;

/** Câmera da cena de viagem: um arco em volta do veículo, descendo e aproximando. */
public final class VoyageCameraPath {
    public static final int DURATION_TICKS = 120;

    /** Posição relativa ao passageiro e direção da câmera, em graus do Minecraft. */
    public record Pose(double x, double y, double z, float yaw, float pitch) { }

    private VoyageCameraPath() { }

    /**
     * Câmera parada vendo o veículo passar: na partida fica atrás (ele se afasta), na chegada fica à
     * frente (ele se aproxima). Devolve o deslocamento a partir de onde o veículo estava no começo.
     */
    public static double[] anchor(float heading, boolean arrival) {
        double fx = -Math.sin(Math.toRadians(heading)), fz = Math.cos(Math.toRadians(heading));
        double along = arrival ? 55 : -14, side = 10;
        return new double[]{fx * along - fz * side, 7, fz * along + fx * side};
    }

    /** Direção para olhar de um ponto a outro: guinada e inclinação. */
    public static float[] look(double dx, double dy, double dz) {
        return new float[]{(float) Math.toDegrees(Math.atan2(-dx, dz)),
                (float) Math.toDegrees(Math.atan2(-dy, Math.hypot(dx, dz)))};
    }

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
