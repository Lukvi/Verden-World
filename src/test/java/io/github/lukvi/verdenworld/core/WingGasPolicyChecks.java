package io.github.lukvi.verdenworld.core;

public final class WingGasPolicyChecks {
    public static void main(String[] args) {
        require(WingGasPolicy.spend(10, WingGasPolicy.TAKEOFF) == 0, "o gás não fica negativo");
        require(WingGasPolicy.refill(WingGasPolicy.FULL, true) == WingGasPolicy.FULL, "o reservatório não transborda");
        require(WingGasPolicy.refill(0, true) > WingGasPolicy.refill(0, false), "no chão enche mais depressa");
        require(WingGasPolicy.FULL / WingGasPolicy.THRUST >= 100, "ao menos cinco segundos de propulsão");
        System.out.println("WingGasPolicyChecks OK");
    }

    private static void require(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
