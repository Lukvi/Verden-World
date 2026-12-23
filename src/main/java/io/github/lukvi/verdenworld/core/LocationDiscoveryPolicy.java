package io.github.lukvi.verdenworld.core;

/**
 * Regras de descoberta de localidades nomeadas.
 * Alcances e recompensas são adaptações de gameplay, não fatos canônicos.
 */
public final class LocationDiscoveryPolicy {
    public static final int MIN_DISCOVERY_RADIUS = 96;
    public static final int EXPERIENCE_PER_AREA = 3;
    public static final int EXPERIENCE_PER_LOCATION = 10;
    private static final int MAX_ID_LENGTH = 64;

    private LocationDiscoveryPolicy() { }

    public static boolean isValidLocationId(String id) {
        return id != null && id.length() <= MAX_ID_LENGTH
                && id.matches("[a-z0-9]+(?:_[a-z0-9]+)*");
    }

    public static boolean isDiscoverable(Location location) {
        return location != null && !location.pending && isValidLocationId(location.id);
    }

    /**
     * Usa o raio do platô como referência da área construída, sem exigir
     * que o jogador alcance exatamente o centro cartográfico da localidade.
     */
    public static int discoveryRadius(Location location) {
        if (!isDiscoverable(location)) return 0;
        return Math.max(MIN_DISCOVERY_RADIUS,
                location.flatRadius + Math.max(24, location.flatBlend / 4));
    }

    /** Soma a recompensa da área e das localidades descobertas no mesmo ciclo. */
    public static int totalExperience(boolean newArea, int newLocations) {
        if (newLocations < 0) throw new IllegalArgumentException("newLocations must not be negative");
        return (newArea ? EXPERIENCE_PER_AREA : 0) + newLocations * EXPERIENCE_PER_LOCATION;
    }

    public static boolean isWithinDiscoveryRange(Location location, int blockX, int blockZ) {
        int radius = discoveryRadius(location);
        if (radius <= 0) return false;
        long dx = (long) blockX - location.x;
        long dz = (long) blockZ - location.z;
        if (Math.abs(dx) > radius || Math.abs(dz) > radius) return false;
        return dx * dx + dz * dz <= (long) radius * radius;
    }
}
