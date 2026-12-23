package io.github.lukvi.verdenworld.core;

/** Regra de afastamento de encontros de estrada em torno de assentamentos reais. */
public final class SettlementClearancePolicy {
    private SettlementClearancePolicy() { }

    public static boolean blocksEncounter(boolean pending, boolean settlement,
                                          double locationX, double locationZ,
                                          double playerX, double playerZ,
                                          double clearance) {
        if (pending || !settlement || !Double.isFinite(clearance) || clearance <= 0.0D) return false;
        double dx = locationX - playerX;
        double dz = locationZ - playerZ;
        return dx * dx + dz * dz < clearance * clearance;
    }
}
