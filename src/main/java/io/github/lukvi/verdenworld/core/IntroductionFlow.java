package io.github.lukvi.verdenworld.core;

/**
 * Passos da introdução: 0 e 1 (mundo anterior), 2 (pergunta) → 3 (resposta), 4 (pergunta) → 5 (resposta),
 * 6 (despedida) e 99 (concluída; falta só o nome, se ainda não houver).
 */
public final class IntroductionFlow {
    public static final int DONE = 99;
    public record Step(int stage, int choice) { }
    private IntroductionFlow() { }

    /** Próximo passo, ou null se o pedido não corresponde ao passo atual. (-1,-1) pula a cena. */
    public static Step next(Step now, int stage, int choice) {
        if (now.stage() == DONE) return null;
        if (stage == -1 && choice == -1) return new Step(DONE, -1);
        if (stage != now.stage()) return null;
        boolean question = stage == 2 || stage == 4;
        if (question ? choice < 0 || choice > 3 : choice != -1) return null;
        if (stage == 6) return new Step(DONE, -1);
        return new Step(stage + 1, question ? choice : stage == 3 || stage == 5 ? -1 : now.choice());
    }

    /** Nome sem códigos de formatação nem caracteres de controle, com até 32 caracteres; vazio se inválido. */
    public static String cleanName(String raw) {
        if (raw == null) return "";
        String name = raw.strip();
        if (name.length() > 32 || name.chars().anyMatch(c -> c == '§' || Character.isISOControl(c))) return "";
        return name;
    }
}
