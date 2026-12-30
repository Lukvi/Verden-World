package io.github.lukvi.verdenworld.core;

import java.util.List;

/** Trajeto de uma viagem: uma linha quebrada percorrida pela distância. */
public final class VoyagePath {
    public record Point(double x, double z) { }
    public record Pose(double x, double z, float yaw) { }

    private final List<Point> points;
    private final double[] reach;

    public VoyagePath(List<Point> points) {
        if (points.size() < 2) throw new IllegalArgumentException("trajeto precisa de dois pontos");
        this.points = List.copyOf(points);
        this.reach = new double[points.size()];
        for (int i = 1; i < reach.length; i++) {
            Point a = points.get(i - 1), b = points.get(i);
            reach[i] = reach[i - 1] + Math.hypot(b.x - a.x, b.z - a.z);
        }
    }

    public double length() {
        return reach[reach.length - 1];
    }

    public Pose at(double distance) {
        double d = Math.max(0, Math.min(length(), distance));
        int i = 1;
        while (i < reach.length - 1 && reach[i] < d) i++;
        Point a = points.get(i - 1), b = points.get(i);
        double span = reach[i] - reach[i - 1];
        double q = span <= 0 ? 0 : (d - reach[i - 1]) / span;
        return new Pose(a.x + (b.x - a.x) * q, a.z + (b.z - a.z) * q,
                (float) Math.toDegrees(Math.atan2(-(b.x - a.x), b.z - a.z)));
    }
}
