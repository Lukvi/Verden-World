package io.github.lukvi.verdenworld.core;

public final class GatePolicyChecks {
    public static void main(String[] args) {
        // Cidade na origem, posto 280 blocos a leste.
        check(cross(284, 0, 278, 0) == GatePolicy.Crossing.IN, "atravessar para dentro é entrar");
        check(cross(278, 0, 284, 0) == GatePolicy.Crossing.OUT, "atravessar para fora é sair");
        check(cross(290, 0, 286, 0) == GatePolicy.Crossing.NONE, "chegar perto não é passar");
        check(cross(2, 284, 0, 278) == GatePolicy.Crossing.NONE, "longe do posto ninguém vê");
        check(!GatePolicy.greeting("Jord", true, 1000, 1).contains("Bem-vindo"), "procurado não é bem-vindo");
        check(GatePolicy.greeting("Jord", false, 15000, 3).contains("hora"), "de noite o porteiro reclama");
        check(GatePolicy.greeting("Jord", false, 1000, 2).contains("De volta"), "quem volta é reconhecido");
        System.out.println("GatePolicyChecks ok");
    }

    private static GatePolicy.Crossing cross(double fx, double fz, double tx, double tz) {
        return GatePolicy.crossing(0, 0, 280, 0, fx, fz, tx, tz);
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
