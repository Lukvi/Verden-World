package io.github.lukvi.verdenworld.core;

/** Dentro das muralhas não nasce monstro sozinho. Raios são de gameplay. */
public final class SafeTownPolicy {
    private SafeTownPolicy() { }

    /** Fração do platô da localidade que fica protegida. */
    private static final double SHARE = 0.7D;

    public static boolean inTown(Iterable<Location> locations, int x, int z) {
        for (Location location : locations) {
            if (!location.isSettlement()) continue;
            double radius = location.flatRadius * SHARE;
            double dx = x - location.x, dz = z - location.z;
            if (dx * dx + dz * dz <= radius * radius) return true;
        }
        return false;
    }
}
