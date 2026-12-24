package io.github.lukvi.verdenworld.core;

/**
 * Ciclo de vida de comerciantes físicos: bancas abertas só materializam
 * comerciantes enquanto houver jogadores na área de atendimento.
 * Regra de desempenho de gameplay; não altera a economia regional.
 */
public final class MarketVendorPresencePolicy {
    private MarketVendorPresencePolicy() { }

    public static boolean shouldKeepPresent(boolean marketOpen, boolean playerNearby) {
        return marketOpen && playerNearby;
    }
}
