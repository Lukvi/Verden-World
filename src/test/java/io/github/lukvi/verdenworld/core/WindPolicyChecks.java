package io.github.lukvi.verdenworld.core;

public final class WindPolicyChecks {
    public static void main(String[] args) {
        for (long t = 0; t < 24000; t += 37) {
            double s = WindPolicy.strength(t);
            if (s < 0.025 || s > 0.095) throw new AssertionError("força " + s);
        }
        if (!WindPolicy.dawn(23000) || !WindPolicy.dawn(1000) || WindPolicy.dawn(6000)) throw new AssertionError("aurora");
        System.out.println("WindPolicyChecks: OK");
    }
}
