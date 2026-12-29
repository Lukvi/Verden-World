package io.github.lukvi.verdenworld.core;

/** Onde um morador comum não deveria estar: no telhado ou dentro de um castelo. */
public final class PlacementPolicy {
    /** A partir de tantos blocos acima do terreno, a céu aberto, é telhado. */
    public static final int ROOF_HEIGHT = 4;

    private PlacementPolicy() { }

    /** Só gente sem posto: moradores e viajantes. Corte, guardas e personagens ficam onde foram postos. */
    public static boolean movable(String profile) {
        return profile != null && (profile.startsWith("local") || profile.equals("traveler"));
    }

    public static boolean onRoof(int feetY, int surface, boolean openSky) {
        return openSky && feetY >= surface + ROOF_HEIGHT;
    }

    /**
     * Saídas de um retângulo, da mais perto para a mais longe, como pares {x, z} logo depois da borda.
     * Coordenadas relativas ao centro.
     */
    public static int[][] exits(int x, int z, int halfX, int halfZ, int margin) {
        int[][] exits = {{-halfX - margin, z}, {halfX + margin, z}, {x, -halfZ - margin}, {x, halfZ + margin}};
        java.util.Arrays.sort(exits, java.util.Comparator.comparingInt(
                (int[] exit) -> Math.abs(exit[0] - x) + Math.abs(exit[1] - z)));
        return exits;
    }
}
