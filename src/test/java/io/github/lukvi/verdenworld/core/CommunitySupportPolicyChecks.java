package io.github.lukvi.verdenworld.core;

public final class CommunitySupportPolicyChecks {
    private CommunitySupportPolicyChecks() { }

    public static void main(String[] args) {
        double radiusSquared = CommunitySupportPolicy.WITNESS_RADIUS
                * CommunitySupportPolicy.WITNESS_RADIUS;
        check(CommunitySupportPolicy.shouldRecognize(0.0, 1, false, 0),
                "primeiro vínculo próximo deve ser reconhecido");
        check(CommunitySupportPolicy.shouldRecognize(radiusSquared, 2, true, 1),
                "limite de distância deve ser inclusivo");
        check(!CommunitySupportPolicy.shouldRecognize(radiusSquared + 0.01, 2, true, 1),
                "morador fora do alcance não deve testemunhar");
        check(!CommunitySupportPolicy.shouldRecognize(1.0, 2, true, 2),
                "não deve avançar vínculo duas vezes no mesmo dia");
        check(CommunitySupportPolicy.shouldRecognize(1.0, 3, true, 2),
                "pode reconhecer nova contribuição em outro dia");
        check(!CommunitySupportPolicy.shouldRecognize(Double.NaN, 3, false, 0),
                "distância inválida deve ser rejeitada");
        check(!CommunitySupportPolicy.shouldRecognize(-1.0, 3, false, 0),
                "distância negativa deve ser rejeitada");
        System.out.println("CommunitySupportPolicyChecks: OK");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
