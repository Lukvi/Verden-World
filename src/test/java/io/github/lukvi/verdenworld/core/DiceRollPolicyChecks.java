package io.github.lukvi.verdenworld.core;

/** Testes de leitura e rolagem dos dados escritos nas habilidades canônicas. */
public final class DiceRollPolicyChecks {
    public static void main(String[] args) {
        var bard = DiceRollPolicy.parseFirst("O banjo dispara acordes que ferem (dano 1d10).")
                .orElseThrow(() -> new AssertionError("1d10 canônico não foi reconhecido"));
        check(bard.equals(new DiceRollPolicy.Expression(1, 10, 0)), "expressão 1d10 incorreta");
        var mage = DiceRollPolicy.parseFirst("Dispara uma rajada mágica (dano 1d16).")
                .orElseThrow(() -> new AssertionError("1d16 canônico não foi reconhecido"));
        check(mage.equals(new DiceRollPolicy.Expression(1, 16, 0)), "expressão 1d16 incorreta");
        var modified = DiceRollPolicy.parseFirst("Ataque (2D8 + 3 de dano).")
                .orElseThrow(() -> new AssertionError("expressão com modificador não foi reconhecida"));
        check(modified.equals(new DiceRollPolicy.Expression(2, 8, 3)), "modificador positivo incorreto");
        var negative = DiceRollPolicy.parseFirst("Dano 3d6-2.")
                .orElseThrow(() -> new AssertionError("modificador negativo não foi reconhecido"));
        check(DiceRollPolicy.roll(negative, sides -> sides), 16, "rolagem com modificador negativo incorreta");
        check(DiceRollPolicy.roll(modified, sides -> 1), 5, "rolagem mínima incorreta");
        check(DiceRollPolicy.parseFirst("Permanece por até 4 minutos.").isEmpty(),
                "duração não pode ser interpretada como dado");
        check(DiceRollPolicy.parseFirst(null).isEmpty(), "descrição nula deve ser ignorada");
        expectFailure(() -> new DiceRollPolicy.Expression(0, 6, 0));
        expectFailure(() -> new DiceRollPolicy.Expression(1, 1, 0));
        expectFailure(() -> DiceRollPolicy.roll(bard, sides -> sides + 1));
        System.out.println("DiceRollPolicyChecks: dados canônicos, limites e modificadores OK.");
    }

    private static void expectFailure(Runnable action) {
        try { action.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("entrada inválida foi aceita");
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    private static void check(int actual, int expected, String message) {
        if (actual != expected) throw new AssertionError(message + " (obtido " + actual + ", esperado " + expected + ")");
    }
}
