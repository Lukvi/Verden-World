package io.github.lukvi.verdenworld.core;

/** Verifica recarga e reinício seguro dos alertas de patrulha. */
public final class GuardAlertPolicyChecks {
    public static void main(String[] args) {
        check(GuardAlertPolicy.shouldAlert(100, Long.MIN_VALUE, 600), "primeiro alerta deve ser permitido");
        check(!GuardAlertPolicy.shouldAlert(699, 100, 600), "alerta não pode repetir antes da recarga");
        check(GuardAlertPolicy.shouldAlert(700, 100, 600), "alerta deve voltar após a recarga");
        check(GuardAlertPolicy.shouldAlert(10, 100, 600), "reinício do relógio deve liberar o alerta");
        expectFailure(() -> GuardAlertPolicy.shouldAlert(10, 0, -1));
        System.out.println("GuardAlertPolicyChecks: recarga e reinício OK.");
    }
    private static void expectFailure(Runnable action) {
        try { action.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("recarga negativa foi aceita");
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
