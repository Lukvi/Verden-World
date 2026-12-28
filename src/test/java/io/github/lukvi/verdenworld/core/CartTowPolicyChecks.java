package io.github.lukvi.verdenworld.core;

public final class CartTowPolicyChecks {
    private CartTowPolicyChecks() { }

    public static void main(String[] args) {
        check(CartTowPolicy.follow(0, 0) == null, "sem distância não há passo");
        check(CartTowPolicy.follow(0, CartTowPolicy.HITCH_DISTANCE) == null, "no engate a carroça para");
        check(CartTowPolicy.follow(Double.NaN, 1) == null, "coordenada inválida é ignorada");
        CartTowPolicy.Step south = CartTowPolicy.follow(0, 3);
        check(south != null && Math.abs(south.yaw()) < 0.001 && Math.abs(south.dz() - 0.4) < 1e-9, "sul");
        CartTowPolicy.Step west = CartTowPolicy.follow(-3, 0);
        check(west != null && Math.abs(west.yaw() - 90) < 0.001 && west.dx() < 0, "oeste");
        check(Math.abs(Math.hypot(CartTowPolicy.follow(30, 40).dx(), CartTowPolicy.follow(30, 40).dz())
                - CartTowPolicy.MAX_STEP) < 1e-9, "passo limitado");
        // Cavalo faz uma curva de 90 graus: a carroça acompanha e não fica para trás.
        double cx = 0, cz = 0, hx = 0, hz = 2.6;
        for (int tick = 0; tick < 200; tick++) {
            if (tick < 100) hz += 0.2; else hx += 0.2;
            CartTowPolicy.Step step = CartTowPolicy.follow(hx - cx, hz - cz);
            if (step != null) { cx += step.dx(); cz += step.dz(); }
            check(Math.hypot(hx - cx, hz - cz) <= CartTowPolicy.HITCH_DISTANCE + 0.05, "engate esticado");
        }
        check(Math.abs(cz - hz) < 0.05 && cx < hx, "depois da curva a carroça fica atrás do cavalo");
        System.out.println("CartTowPolicyChecks: reboque, curva e limites OK.");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
