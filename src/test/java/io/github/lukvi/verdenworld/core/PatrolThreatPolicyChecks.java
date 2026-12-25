package io.github.lukvi.verdenworld.core;

/** Testes da distância efetiva de percepção das patrulhas. */
public final class PatrolThreatPolicyChecks {
    public static void main(String[] args) {
        check(PatrolThreatPolicy.isWithinAlertRadius(0.0, 18.0), "ameaça adjacente deve ser percebida");
        check(PatrolThreatPolicy.isWithinAlertRadius(324.0, 18.0), "limite do raio deve ser inclusivo");
        check(!PatrolThreatPolicy.isWithinAlertRadius(324.01, 18.0), "ameaça fora do raio não deve ser percebida");
        check(!PatrolThreatPolicy.isWithinAlertRadius(500.0, 18.0), "canto do volume cúbico não deve ampliar o raio");
        check(!PatrolThreatPolicy.isWithinAlertRadius(Double.NaN, 18.0), "distância inválida deve ser rejeitada");
        check(!PatrolThreatPolicy.isWithinAlertRadius(1.0, Double.POSITIVE_INFINITY), "raio infinito deve ser rejeitado");
        check(!PatrolThreatPolicy.isWithinAlertRadius(-1.0, 18.0), "distância negativa deve ser rejeitada");
        check("message.verden_world.guard_alert".equals(PatrolThreatPolicy.alertTranslationKey(false)),
                "ameaça hostil comum deve usar o alerta geral");
        check("message.verden_world.guard_alert_lycanthrope".equals(PatrolThreatPolicy.alertTranslationKey(true)),
                "licantropo deve receber alerta específico");
        System.out.println("PatrolThreatPolicyChecks: raio esférico OK.");
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
