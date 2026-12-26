package io.github.lukvi.verdenworld.core;

public final class CapitalFlyoverPathChecks {
    public static void main(String[] args) {
        CapitalFlyoverPath.Pose start = CapitalFlyoverPath.pose(0, 0, 100);
        CapitalFlyoverPath.Pose end = CapitalFlyoverPath.pose(CapitalFlyoverPath.DURATION_TICKS, 0, 100);
        check(start.y() > end.y());
        check(start.z() < 0 && end.z() < 0); // fica atrás de quem olha para o sul
        check(Math.abs(start.yaw()) < 45 && start.pitch() > 0); // olha para o sul e para baixo
        CapitalFlyoverPath.Pose same = CapitalFlyoverPath.pose(0, 0, 0);
        check(Math.abs(same.x() - start.x()) < 0.001);
        System.out.println("CapitalFlyoverPathChecks: OK");
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
}
