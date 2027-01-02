package io.github.lukvi.verdenworld.core;

import java.util.List;

/** Imprevistos da estrada. Regras de jogo, sem história dos livros. */
public final class VoyageEncounterPolicy {
    public static final int BREAD = 1, TOLL = 3, REWARD = 4;
    /** Quando o primeiro imprevisto pode acontecer e o intervalo entre eles, em ticks. */
    public static final int FIRST = 900, EVERY = 3000;

    public record Choice(String id, String label) { }

    public record Encounter(String kind, String title, String message, List<Choice> choices) { }

    private static final Encounter MERCHANT = new Encounter("vendedor", "Vendedor na estrada",
            "Um vendedor acena com pão ainda quente.",
            List.of(new Choice("comprar", "Comprar pão (1 Mønter)"), new Choice("seguir", "Seguir viagem")));
    private static final Encounter HIKER = new Encounter("carona", "Alguém pede carona",
            "Um caminhante cansado pergunta se há um lugar.",
            List.of(new Choice("carona", "Dar carona"), new Choice("seguir", "Seguir viagem")));
    private static final Encounter AMBUSH = new Encounter("emboscada", "Emboscada!",
            "Salteadores fecham a estrada e exigem pagamento.",
            List.of(new Choice("lutar", "Descer e lutar"), new Choice("pagar", "Pagar 3 Mønters"),
                    new Choice("fugir", "Chicotear e fugir")));

    private VoyageEncounterPolicy() { }

    public static Encounter byKind(String kind) {
        return switch (kind) {
            case "vendedor" -> MERCHANT;
            case "carona" -> HIKER;
            case "emboscada" -> AMBUSH;
            default -> null;
        };
    }

    /** Sorteia o imprevisto: sem emboscada no pacífico, sem carona com a cabine cheia. */
    public static Encounter pick(int roll, boolean peaceful, boolean full) {
        int value = Math.floorMod(roll, 10);
        if (value < 4) return !peaceful ? AMBUSH : MERCHANT;
        if (value < 7) return full ? MERCHANT : HIKER;
        return MERCHANT;
    }
}
