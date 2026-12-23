package io.github.lukvi.verdenworld.core;

import java.util.Objects;
import java.util.Optional;
import java.util.function.IntUnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Leitura e rolagem limitada de expressões de dados preservadas nas descrições do Tomo. */
public final class DiceRollPolicy {
    private static final Pattern FIRST_DICE = Pattern.compile(
            "(?<![A-Za-z0-9])(\\d{1,2})\\s*[dD]\\s*(\\d{1,3})(?:\\s*([+-])\\s*(\\d{1,4}))?(?![A-Za-z0-9])");

    public record Expression(int dice, int sides, int modifier) {
        public Expression {
            if (dice < 1 || dice > 100) throw new IllegalArgumentException("Quantidade de dados inválida");
            if (sides < 2 || sides > 1000) throw new IllegalArgumentException("Faces inválidas");
            if (modifier < -10_000 || modifier > 10_000)
                throw new IllegalArgumentException("Modificador inválido");
        }
    }

    private DiceRollPolicy() { }

    /** Extrai a primeira rolagem explícita sem reinterpretar números comuns do texto. */
    public static Optional<Expression> parseFirst(String description) {
        if (description == null || description.isBlank()) return Optional.empty();
        Matcher matcher = FIRST_DICE.matcher(description);
        if (!matcher.find()) return Optional.empty();
        try {
            int dice = Integer.parseInt(matcher.group(1));
            int sides = Integer.parseInt(matcher.group(2));
            int modifier = matcher.group(4) == null ? 0 : Integer.parseInt(matcher.group(4));
            if ("-".equals(matcher.group(3))) modifier = -modifier;
            return Optional.of(new Expression(dice, sides, modifier));
        } catch (NumberFormatException | IllegalArgumentException invalid) {
            return Optional.empty();
        }
    }

    /** Usa uma fonte de aleatoriedade fornecida pela camada de jogo ou por testes determinísticos. */
    public static int roll(Expression expression, IntUnaryOperator dieRoll) {
        Objects.requireNonNull(expression, "expression");
        Objects.requireNonNull(dieRoll, "dieRoll");
        long total = expression.modifier();
        for (int i = 0; i < expression.dice(); i++) {
            int value = dieRoll.applyAsInt(expression.sides());
            if (value < 1 || value > expression.sides())
                throw new IllegalArgumentException("Rolagem fora dos limites do dado");
            total += value;
        }
        return (int) total;
    }
}
