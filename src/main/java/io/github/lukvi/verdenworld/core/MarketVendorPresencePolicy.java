package io.github.lukvi.verdenworld.core;

/**
 * Ciclo de vida de comerciantes físicos: bancas abertas só materializam
 * comerciantes enquanto houver jogadores ativos na área de atendimento.
 * Regra de desempenho de gameplay; não altera a economia regional.
 */
public final class MarketVendorPresencePolicy {
    public static final double SERVICE_RADIUS_BLOCKS = 144.0D;
    private static final double SERVICE_RADIUS_SQUARED =
            SERVICE_RADIUS_BLOCKS * SERVICE_RADIUS_BLOCKS;

    private MarketVendorPresencePolicy() { }

    public static boolean shouldKeepPresent(boolean marketOpen, boolean playerNearby) {
        return marketOpen && playerNearby;
    }

    /** Só a primeira entidade de uma banca pode permanecer ativa. */
    public static boolean shouldKeepVendorEntity(boolean marketOpen, boolean playerNearby,
                                                 boolean duplicateEntity) {
        return shouldKeepPresent(marketOpen, playerNearby) && !duplicateEntity;
    }

    /**
     * Escolhe de forma determinística a entidade que representa uma banca.
     * Distância inválida perde prioridade; UUID desempata entidades sobrepostas.
     */
    public static int compareKeeperPriority(double candidateDistance, String candidateId,
                                            double selectedDistance, String selectedId) {
        double candidate = Double.isFinite(candidateDistance) && candidateDistance >= 0.0D
                ? candidateDistance : Double.POSITIVE_INFINITY;
        double selected = Double.isFinite(selectedDistance) && selectedDistance >= 0.0D
                ? selectedDistance : Double.POSITIVE_INFINITY;
        int byDistance = Double.compare(candidate, selected);
        return byDistance != 0 ? byDistance
                : String.valueOf(candidateId).compareTo(String.valueOf(selectedId));
    }

    /** Espectadores não ativam serviços físicos nem mantêm comerciantes carregados. */
    public static boolean countsAsNearbyCustomer(boolean spectator, double dx, double dz) {
        if (spectator || !Double.isFinite(dx) || !Double.isFinite(dz)) return false;
        return dx * dx + dz * dz <= SERVICE_RADIUS_SQUARED;
    }
}
