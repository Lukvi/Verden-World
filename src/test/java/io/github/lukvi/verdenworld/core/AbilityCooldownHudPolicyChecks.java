package io.github.lukvi.verdenworld.core;

/** Verifica contadores de recarga e os quatro bytes transmitidos ao HUD. */
public final class AbilityCooldownHudPolicyChecks {
    public static void main(String[] args) {
        expect(0, AbilityCooldownHudPolicy.secondsFromTicks(-1), "ticks negativos");
        expect(0, AbilityCooldownHudPolicy.secondsFromTicks(0), "sem recarga");
        expect(1, AbilityCooldownHudPolicy.secondsFromTicks(1), "um tick");
        expect(1, AbilityCooldownHudPolicy.secondsFromTicks(20), "um segundo exato");
        expect(2, AbilityCooldownHudPolicy.secondsFromTicks(21), "arredondamento para cima");
        expect(255, AbilityCooldownHudPolicy.secondsFromTicks(Long.MAX_VALUE), "limite do contador");

        int packed = AbilityCooldownHudPolicy.packSeconds(new int[] {0, 1, 12, 255});
        expect(0, AbilityCooldownHudPolicy.secondsAt(packed, 0), "slot 1");
        expect(1, AbilityCooldownHudPolicy.secondsAt(packed, 1), "slot 2");
        expect(12, AbilityCooldownHudPolicy.secondsAt(packed, 2), "slot 3");
        expect(255, AbilityCooldownHudPolicy.secondsAt(packed, 3), "slot 4");
        expect(0, AbilityCooldownHudPolicy.secondsAt(packed, -1), "slot negativo");
        expect(0, AbilityCooldownHudPolicy.secondsAt(packed, 4), "slot fora do limite");
        expect(0xFF0CFF00, AbilityCooldownHudPolicy.packSeconds(new int[] {-5, 256, 12, 255}),
                "clamp independente por slot");
        expect(0, AbilityCooldownHudPolicy.packSeconds(null), "array ausente");
        System.out.println("AbilityCooldownHudPolicyChecks: quatro contadores e limites OK.");
    }

    private static void expect(int expected, int actual, String label) {
        if (expected != actual)
            throw new AssertionError(label + ": esperado " + expected + ", recebido " + actual);
    }
}
