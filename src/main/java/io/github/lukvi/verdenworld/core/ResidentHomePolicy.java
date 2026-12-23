package io.github.lukvi.verdenworld.core;

/**
 * Limites determinísticos para descobrir um endereço residencial em camas
 * existentes. Os limites são uma decisão de desempenho do gameplay.
 */
public final class ResidentHomePolicy {
    public static final int HORIZONTAL_RADIUS = 12;
    public static final int MIN_VERTICAL_OFFSET = -3;
    public static final int MAX_VERTICAL_OFFSET = 4;

    private ResidentHomePolicy() { }

    public static boolean isWithinDiscoveryBounds(int originX, int originY, int originZ,
                                                   int candidateX, int candidateY, int candidateZ) {
        long dx = (long) candidateX - originX;
        long dy = (long) candidateY - originY;
        long dz = (long) candidateZ - originZ;
        return Math.abs(dx) <= HORIZONTAL_RADIUS
                && Math.abs(dz) <= HORIZONTAL_RADIUS
                && dy >= MIN_VERTICAL_OFFSET && dy <= MAX_VERTICAL_OFFSET;
    }
}
