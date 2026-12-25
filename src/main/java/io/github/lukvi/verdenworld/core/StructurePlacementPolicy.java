package io.github.lukvi.verdenworld.core;

/**
 * Coordena estruturas de terceiros no mundo Verden sem alterar os JARs externos.
 * Áreas reservadas protegem assentamentos e pontos de interesse com platô definido.
 */
public final class StructurePlacementPolicy {
    private StructurePlacementPolicy() { }

    /**
     * Verifica se a caixa XZ de uma estrutura invade a área reservada de uma localidade.
     * O buffer é deliberadamente configurável pelo chamador para permitir revisão por região.
     */
    public static boolean overlapsReservedArea(boolean pending,
                                               int centerX, int centerZ,
                                               int flatRadius, int buffer,
                                               int boxMinX, int boxMinZ,
                                               int boxMaxX, int boxMaxZ) {
        if (pending || flatRadius <= 0 || buffer < 0
                || boxMinX > boxMaxX || boxMinZ > boxMaxZ) return false;
        int nearestX = Math.max(boxMinX, Math.min(centerX, boxMaxX));
        int nearestZ = Math.max(boxMinZ, Math.min(centerZ, boxMaxZ));
        long dx = (long) centerX - nearestX;
        long dz = (long) centerZ - nearestZ;
        long protectedRadius = (long) flatRadius + buffer;
        return dx * dx + dz * dz <= protectedRadius * protectedRadius;
    }

    /** Caixas tridimensionais só colidem quando se cruzam também na altura. */
    public static boolean intersectsBounds(int aMinX, int aMinY, int aMinZ,
                                           int aMaxX, int aMaxY, int aMaxZ,
                                           int bMinX, int bMinY, int bMinZ,
                                           int bMaxX, int bMaxY, int bMaxZ) {
        return aMinX <= bMaxX && aMaxX >= bMinX
                && aMinY <= bMaxY && aMaxY >= bMinY
                && aMinZ <= bMaxZ && aMaxZ >= bMinZ;
    }

    /**
     * Desempate estável: o ID de estrutura menor vence; empates usam a origem do chunk.
     * Assim todos os chunks que compõem duas estruturas concorrentes tomam a mesma decisão.
     */
    public static boolean shouldSuppressCurrentForOverlap(String currentId,
                                                          int currentChunkX, int currentChunkZ,
                                                          String otherId,
                                                          int otherChunkX, int otherChunkZ) {
        if (currentId == null || otherId == null) return false;
        int byId = currentId.compareTo(otherId);
        if (byId != 0) return byId > 0;
        if (currentChunkX != otherChunkX) return currentChunkX > otherChunkX;
        return currentChunkZ > otherChunkZ;
    }
}
