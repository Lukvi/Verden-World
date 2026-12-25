package io.github.lukvi.verdenworld.core;

/** Verifica continuidade, enquadramento e estabilidade da trajetória cinematográfica. */
public final class CinematicCameraPathChecks {
    public static void main(String[] args) {
        for (int stage = 0; stage <= 6; stage++) {
            CinematicCameraPath.Pose first = CinematicCameraPath.sample(stage, 0);
            for (long tick : new long[]{0, 1, 20, 55, 100, 240}) {
                CinematicCameraPath.Pose pose = CinematicCameraPath.sample(stage, tick);
                if (!Double.isFinite(pose.x()) || !Double.isFinite(pose.y())
                        || !Double.isFinite(pose.z()) || !Float.isFinite(pose.yaw())
                        || !Float.isFinite(pose.pitch()))
                    throw new AssertionError("pose não finita na etapa " + stage + ", tick " + tick);
                if (!pose.equals(CinematicCameraPath.sample(stage, tick)))
                    throw new AssertionError("trajetória não determinística na etapa " + stage);
            }
            if (stage >= 2) {
                double radius = Math.hypot(first.x(), first.z());
                if (radius < 2.5 || radius > 5.0)
                    throw new AssertionError("câmera fora da órbita de Lys na etapa " + stage + ": " + radius);
            }
        }

        CinematicCameraPath.Pose streetStart = CinematicCameraPath.sample(0, 0);
        CinematicCameraPath.Pose streetEnd = CinematicCameraPath.sample(0, 100);
        if (Math.abs(streetEnd.yaw() - streetStart.yaw()) < 5.0F)
            throw new AssertionError("câmera da rua deveria acompanhar o carro em movimento");
        if (streetStart.x() < 6.0 || streetStart.x() > 10.0
                || streetStart.z() < 18.0 || streetStart.z() > 24.0)
            throw new AssertionError("plano inicial deveria observar a rua em diagonal");

        CinematicCameraPath.Pose impactEarly = CinematicCameraPath.sample(1, 10);
        CinematicCameraPath.Pose impactLate = CinematicCameraPath.sample(1, 100);
        CinematicCameraPath.Pose impactRest = CinematicCameraPath.sample(1, 240);
        if (angleDistance(impactLate.yaw(), impactRest.yaw())
                > angleDistance(impactEarly.yaw(), impactRest.yaw()) + 0.001F)
            throw new AssertionError("tremor do impacto deveria amortecer");
        if (Math.abs(impactLate.pitch() - impactRest.pitch())
                > Math.abs(impactEarly.pitch() - impactRest.pitch()) + 0.001F)
            throw new AssertionError("inclinação do impacto deveria estabilizar");

        CinematicCameraPath.Pose from = new CinematicCameraPath.Pose(1, 2, 3, 179.0F, 4.0F);
        CinematicCameraPath.Pose to = new CinematicCameraPath.Pose(5, 6, 7, -179.0F, -4.0F);
        if (!CinematicCameraPath.blend(from, to, 0.0).equals(from))
            throw new AssertionError("transição deve começar na pose anterior");
        if (!CinematicCameraPath.blend(from, to, 1.0).equals(to))
            throw new AssertionError("transição deve terminar na pose de destino");
        CinematicCameraPath.Pose middle = CinematicCameraPath.blend(from, to, 0.5);
        if (angleDistance(middle.yaw(), 180.0F) > 0.01)
            throw new AssertionError("yaw deve interpolar pelo menor arco entre ±180 graus");
        if (CinematicCameraPath.blend(from, to, -5.0).equals(to)
                || !CinematicCameraPath.blend(from, to, Double.NaN).equals(from))
            throw new AssertionError("progresso inválido deve ser limitado de forma determinística");
        System.out.println("CinematicCameraPathChecks: sete etapas, acompanhamento do carro, impacto e órbita de Lys OK.");
    }

    private static double angleDistance(float a, float b) {
        double difference = (a - b) % 360.0;
        if (difference > 180.0) difference -= 360.0;
        if (difference < -180.0) difference += 360.0;
        return Math.abs(difference);
    }
}
