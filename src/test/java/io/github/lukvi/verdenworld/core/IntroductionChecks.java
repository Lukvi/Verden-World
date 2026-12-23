package io.github.lukvi.verdenworld.core;

import io.github.lukvi.verdenworld.core.IntroductionFlow.Step;

public final class IntroductionChecks {
    private static void check(boolean ok, String msg) { if (!ok) throw new AssertionError(msg); }
    public static void main(String[] args) {
        Step s = new Step(0, -1);
        int[][] path = {{0, -1}, {1, -1}, {2, 2}, {3, -1}, {4, 1}, {5, -1}, {6, -1}};
        for (int[] p : path) {
            s = IntroductionFlow.next(s, p[0], p[1]);
            check(s != null, "passo recusado " + p[0]);
            if (p[0] == 2) check(s.stage() == 3 && s.choice() == 2, "resposta acompanha a pergunta");
        }
        check(s.stage() == IntroductionFlow.DONE, "termina");
        check(IntroductionFlow.next(s, -1, -1) == null, "concluída não volta");
        check(IntroductionFlow.next(new Step(2, -1), 4, 0) == null, "passo fora de ordem");
        check(IntroductionFlow.next(new Step(2, -1), 2, 9) == null, "escolha inválida");
        check(IntroductionFlow.next(new Step(1, -1), -1, -1).stage() == IntroductionFlow.DONE, "pular");
        check(IntroductionFlow.cleanName("  Ana ").equals("Ana"), "nome");
        check(IntroductionFlow.cleanName("§cAna").isEmpty() && IntroductionFlow.cleanName("a\nb").isEmpty(), "nome recusado");
        System.out.println("IntroductionChecks: OK");
    }
}
