package io.github.lukvi.verdenworld.core;

public final class PopulationPolicyChecks {
    public static void main(String[] args) {
        for (long seed = -5000; seed < 5000; seed++) {
            int[] p = PopulationPolicy.ringOffset(seed);
            double d = Math.hypot(p[0], p[1]);
            require(d >= PopulationPolicy.MIN_SPAWN_DISTANCE - 1 && d <= PopulationPolicy.MAX_SPAWN_DISTANCE + 1,
                    "nascimento fora do anel: " + d);
        }
        for (int hash = -40; hash < 40; hash++) {
            int shifts = 0;
            for (int minute = 0; minute < 720; minute += 180) if (PopulationPolicy.staysHome(hash, minute)) shifts++;
            require(shifts == 1, "cada morador fica em casa um turno em cada quatro");
        }
        require(PopulationPolicy.totalCap(true, "capital") >= 3 * PopulationPolicy.localCap(true, "capital"),
                "a capital precisa caber vários bairros povoados");
        System.out.println("PopulationPolicyChecks: OK");
    }

    private static void require(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
