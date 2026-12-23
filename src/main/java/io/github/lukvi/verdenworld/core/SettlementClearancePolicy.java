package io.github.lukvi.verdenworld.core;

/** Regra de afastamento de encontros de estrada em torno de assentamentos reais. */
public final class SettlementClearancePolicy {
    private SettlementClearancePolicy() { }

    public static boolean blocksEncounter(boolean pending, boolean settlement,
                                          double locationX, double locationZ,
                                          double playerX, double playerZ,
                                          double clearance) {
        return blocksEncounterAt(pending, settlement, locationX, locationZ,
                playerX, playerZ, clearance);
    }

    /** Verifica o ponto real de surgimento, não apenas a posição de quem iniciou o encontro. */
    public static boolean blocksEncounterAt(boolean pending, boolean settlement,
                                            double locationX, double locationZ,
                                            double candidateX, double candidateZ,
                                            double clearance) {
        if (pending || !settlement || !Double.isFinite(clearance) || clearance <= 0.0D
                || !Double.isFinite(locationX) || !Double.isFinite(locationZ)
                || !Double.isFinite(candidateX) || !Double.isFinite(candidateZ)) return false;
        double dx = locationX - candidateX;
        double dz = locationZ - candidateZ;
        return dx * dx + dz * dz < clearance * clearance;
    }
}
