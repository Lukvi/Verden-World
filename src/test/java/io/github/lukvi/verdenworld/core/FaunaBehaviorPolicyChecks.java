package io.github.lukvi.verdenworld.core;

public final class FaunaBehaviorPolicyChecks {
    public static void main(String[] args) {
        check(FaunaBehaviorPolicy.deerShouldFlee(100, false, false), "cervo foge a 10 blocos");
        check(!FaunaBehaviorPolicy.deerShouldFlee(100, true, false), "agachado aproxima-se do cervo");
        check(FaunaBehaviorPolicy.deerShouldFlee(9, true, false), "agachado colado ainda assusta");
        check(!FaunaBehaviorPolicy.deerShouldFlee(4, false, true), "comida não assusta");
        check(FaunaBehaviorPolicy.boarShouldCharge(9, false, false), "javali investe de perto");
        check(!FaunaBehaviorPolicy.boarShouldCharge(25, false, false), "javali ignora quem está longe");
        check(!FaunaBehaviorPolicy.boarShouldCharge(9, true, false), "agachado não provoca");
        check(!FaunaBehaviorPolicy.boarShouldCharge(9, false, true), "comida não provoca");
        check(FaunaBehaviorPolicy.boarShouldGiveUp(15 * 15), "javali desiste");
        check(!FaunaBehaviorPolicy.boarShouldGiveUp(13 * 13), "javali persiste por perto");
        System.out.println("FaunaBehaviorPolicyChecks: OK.");
    }

    private static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
    }
}
