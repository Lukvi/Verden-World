package io.github.lukvi.verdenworld.core;

public final class ExplorationScanPolicyChecks {
    private ExplorationScanPolicyChecks() { }

    public static void main(String[] args) {
        check(ExplorationScanPolicy.shouldScan(0), "deve permitir a primeira amostra");
        check(!ExplorationScanPolicy.shouldScan(1), "não precisa amostrar no tick seguinte");
        check(!ExplorationScanPolicy.shouldScan(19), "não deve amostrar antes de completar um segundo");
        check(ExplorationScanPolicy.shouldScan(20), "deve amostrar após 20 ticks");
        check(!ExplorationScanPolicy.shouldScan(39), "deve manter o intervalo");
        check(ExplorationScanPolicy.shouldScan(40), "deve amostrar no segundo intervalo");
        check(ExplorationScanPolicy.shouldScan(-20), "floorMod mantém cadência em tempos negativos");
        check(!ExplorationScanPolicy.shouldScan(-19), "tempos negativos não criam amostras extras");
        check(ExplorationScanPolicy.shouldScan(Long.MIN_VALUE
                        - Math.floorMod(Long.MIN_VALUE, ExplorationScanPolicy.SCAN_INTERVAL_TICKS)),
                "deve funcionar próximo do limite inferior de long");
        System.out.println("ExplorationScanPolicyChecks: OK");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
