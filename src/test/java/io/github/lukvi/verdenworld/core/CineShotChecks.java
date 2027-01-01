package io.github.lukvi.verdenworld.core;

public final class CineShotChecks {
    public static void main(String[] args) {
        CineShot shot = new CineShot(100, 10, 4, 0, 90, 2, 2, 2, 2);
        CineShot.Pose start = shot.pose(0, 0), end = shot.pose(100, 0);
        check(Math.abs(start.x() - 10) < 0.001 && Math.abs(end.z() - 4) < 0.001);
        // Câmera a leste olha para oeste (90 graus); ao sul olha para o norte (180).
        check(Math.abs(start.yaw() - 90) < 0.01 && Math.abs(Math.abs(end.yaw()) - 180) < 0.01);
        check(Math.abs(start.pitch()) < 0.01);
        check(shot.pose(500, 0).equals(end));
        System.out.println("CineShotChecks: OK");
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
}
