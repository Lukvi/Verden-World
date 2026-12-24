package io.github.lukvi.verdenworld.core;

/** Regressões da descarga de ondas do Leviatã. */
public final class LeviathanSurgePolicyChecks {
    public static void main(String[] args) {
        check(LeviathanSurgePolicy.canSurge(true, true, 0.0, 0),
                "deve reagir a alvo próximo na água");
        check(LeviathanSurgePolicy.canSurge(true, true, 64.0, 0),
                "o limite de oito blocos deve ser inclusivo");
        check(!LeviathanSurgePolicy.canSurge(false, true, 1.0, 0),
                "não deve criar descarga fora da água");
        check(!LeviathanSurgePolicy.canSurge(true, false, 1.0, 0),
                "não deve criar descarga sem alvo jogador");
        check(!LeviathanSurgePolicy.canSurge(true, true, 64.0001, 0),
                "não deve atingir além do alcance");
        check(!LeviathanSurgePolicy.canSurge(true, true, 1.0, 1),
                "não deve ignorar a recarga");
        check(LeviathanSurgePolicy.canSurge(true, true, 1.0, 0),
                "deve voltar a reagir quando a recarga termina");
        check(!LeviathanSurgePolicy.canSurge(true, true, Double.NaN, 0),
                "distância NaN deve ser rejeitada");
        check(!LeviathanSurgePolicy.canSurge(true, true, Double.POSITIVE_INFINITY, 0),
                "distância infinita deve ser rejeitada");
        check(!LeviathanSurgePolicy.canSurge(true, true, -1.0, 0),
                "distância negativa deve ser rejeitada");
        check(LeviathanSurgePolicy.COOLDOWN_TICKS == 160
                        && LeviathanSurgePolicy.KNOCKBACK_STRENGTH == 1.15F,
                "refatoração deve preservar os parâmetros existentes");
        System.out.println("LeviathanSurgePolicyChecks: água, alvo, alcance, recarga e distâncias inválidas OK.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
