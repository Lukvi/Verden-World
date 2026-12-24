package io.github.lukvi.verdenworld.core;

/** Casos-limite do cálculo e da normalização do HUD de Aura. */
public final class AuraHudPolicyChecks {
    public static void main(String[] args) {
        expect(1, AuraHudPolicy.normalizeMaximum(0), "máximo zero");
        expect(1, AuraHudPolicy.normalizeMaximum(-50), "máximo negativo");
        expect(0, AuraHudPolicy.normalizeCurrent(-10, 100), "Aura negativa");
        expect(100, AuraHudPolicy.normalizeCurrent(150, 100), "Aura acima do máximo");
        expect(0, AuraHudPolicy.percentage(0, 100), "Aura vazia");
        expect(100, AuraHudPolicy.percentage(Integer.MAX_VALUE, Integer.MAX_VALUE), "limite inteiro");
        expect(100, AuraHudPolicy.percentage(Integer.MAX_VALUE, -1), "máximo inválido normalizado");
        expect(0, AuraHudPolicy.percentage(1, Integer.MAX_VALUE), "fração abaixo de um por cento");
        expect(12, AuraHudPolicy.filledSegments(100, 100, 12), "medidor cheio");
        expect(0, AuraHudPolicy.filledSegments(0, 100, 12), "medidor vazio");
        expect(true, AuraHudPolicy.isLow(0, 100), "Aura esgotada");
        expect(true, AuraHudPolicy.isLow(25, 100), "limite de Aura baixa");
        expect(false, AuraHudPolicy.isLow(26, 100), "acima do limite de Aura baixa");
        expect(false, AuraHudPolicy.isLow(1, 0), "máximo inválido normalizado");
        expect(0, AuraHudPolicy.filledSegments(100, 100, 0), "sem segmentos");
        expect(0, AuraHudPolicy.filledSegments(100, 100, -4), "contagem inválida");
        expect(1, AuraHudPolicy.filledSegments(9, 100, 12), "progresso fracionário");
        expect(Integer.MAX_VALUE - 1,
                AuraHudPolicy.filledSegments(Integer.MAX_VALUE - 1, Integer.MAX_VALUE, Integer.MAX_VALUE),
                "multiplicação de segmentos sem overflow");
        System.out.println("AuraHudPolicyChecks: normalização, limites e segmentos OK.");
    }

    private static void expect(boolean expected, boolean actual, String label) {
        if (expected != actual)
            throw new AssertionError(label + ": esperado " + expected + ", recebido " + actual);
    }

    private static void expect(int expected, int actual, String label) {
        if (expected != actual)
            throw new AssertionError(label + ": esperado " + expected + ", recebido " + actual);
    }
}
