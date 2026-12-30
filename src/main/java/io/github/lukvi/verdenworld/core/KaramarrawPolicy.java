package io.github.lukvi.verdenworld.core;

/**
 * A ilha amaldiçoada. O raio é de gameplay: cobre a ilha do mapa (praia a uns 8,5 mil blocos ao norte,
 * nascente do rio a 13,6 mil ao sul) e fica longe de qualquer outra localidade.
 */
public final class KaramarrawPolicy {
    private KaramarrawPolicy() { }

    public static final int RADIUS = 15_000;

    public static boolean onIsland(Location island, int x, int z) {
        if (island == null) return false;
        double dx = x - island.x, dz = z - island.z;
        return dx * dx + dz * dz <= (double) RADIUS * RADIUS;
    }
}
