package io.github.lukvi.verdenworld.core;

/** Regra pura de quando o jogador deixou uma localidade. */
public final class ArrivalBannerPolicy {
    /** Folga além do raio de descoberta, para a chegada não repetir na divisa. */
    public static final int LEAVE_MARGIN = 48;
    private ArrivalBannerPolicy() { }

    public static boolean stillInside(Location location, int x, int z) {
        long radius = LocationDiscoveryPolicy.discoveryRadius(location);
        if (radius <= 0) return false;
        long limit = radius + LEAVE_MARGIN;
        long dx = (long) x - location.x, dz = (long) z - location.z;
        return dx * dx + dz * dz <= limit * limit;
    }

}
