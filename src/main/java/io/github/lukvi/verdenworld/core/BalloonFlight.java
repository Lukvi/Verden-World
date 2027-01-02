package io.github.lukvi.verdenworld.core;

/** Altura do balão ao longo do voo: sobe suave, cruza lá no alto e pousa. */
public final class BalloonFlight {
    public static final double CRUISE = 175, CLIMB = 120;

    private BalloonFlight() { }

    public static double height(double distance, double length, double startGround, double endGround) {
        double climb = Math.min(CLIMB, Math.max(1, length / 2));
        double left = length - distance;
        double base = distance < length / 2 ? startGround : endGround;
        double t = Math.max(0, Math.min(1, Math.min(distance, left) / climb));
        return base + (Math.max(CRUISE, base + 30) - base) * t * t * (3 - 2 * t);
    }
}
