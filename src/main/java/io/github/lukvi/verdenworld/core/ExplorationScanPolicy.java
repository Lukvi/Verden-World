package io.github.lukvi.verdenworld.core;

/**
 * Cadência de amostragem da exploração. A descoberta não precisa ser
 * verificada a cada tick; uma amostra por segundo reduz trabalho do servidor.
 */
public final class ExplorationScanPolicy {
    public static final long SCAN_INTERVAL_TICKS = 20L;

    private ExplorationScanPolicy() { }

    public static boolean shouldScan(long worldTime) {
        return Math.floorMod(worldTime, SCAN_INTERVAL_TICKS) == 0L;
    }
}
