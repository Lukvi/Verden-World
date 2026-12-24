package io.github.lukvi.verdenworld.core;

public final class DailyAbilityUsePolicyChecks {
    public static void main(String[] args) {
        var first = DailyAbilityUsePolicy.consume(null, 12, 2);
        require(first.allowed() && first.next().count() == 1, "primeiro uso diário permitido");
        var second = DailyAbilityUsePolicy.consume(first.next(), 12, 2);
        require(second.allowed() && second.next().count() == 2, "segundo uso diário permitido");
        var exhausted = DailyAbilityUsePolicy.consume(second.next(), 12, 2);
        require(!exhausted.allowed() && exhausted.next().count() == 2, "limite diário bloqueia uso excedente");
        var nextDay = DailyAbilityUsePolicy.consume(second.next(), 13, 2);
        require(nextDay.allowed() && nextDay.next().count() == 1, "virada do dia reinicia a contagem");
        require(!DailyAbilityUsePolicy.canUse(second.next(), 0, 2), "dia inválido rejeitado");
        require(!DailyAbilityUsePolicy.canUse(second.next(), 12, 0), "limite inválido rejeitado");
        require(!DailyAbilityUsePolicy.canUse(second.next(), 11, 2), "voltar o relógio não restaura usos diários");
        System.out.println("DailyAbilityUsePolicyChecks: limites diários persistentes OK.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
