package io.github.lukvi.verdenworld.core;

public final class IntroductionPanelPolicyChecks {
    public static void main(String[] args) {
        for (int h = 240; h <= 720; h++) {
            for (int n = 1; n <= 8; n++) {
                for (boolean choices : new boolean[] {false, true}) {
                    int base = IntroductionPanelPolicy.baseHeight(h, choices);
                    int extra = IntroductionPanelPolicy.extraHeight(n, base, choices);
                    int limit = extra + (choices ? 88 : base - 30);
                    expect(34 + n * 12 <= limit, "fala sob os botões " + h + "/" + n);
                }
            }
        }
        System.out.println("IntroductionPanelPolicyChecks: OK");
    }

    private static void expect(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
    }
}
