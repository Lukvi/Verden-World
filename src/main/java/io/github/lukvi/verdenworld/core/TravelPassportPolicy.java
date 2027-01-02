package io.github.lukvi.verdenworld.core;

/** Carimbos por cidade alcançada com condutor. Regra de jogo, não dos livros. */
public final class TravelPassportPolicy {
    private TravelPassportPolicy() { }

    /** Um Mønter de desconto a cada três carimbos, até três; a passagem nunca fica abaixo de 1. */
    public static int price(int fare, int stamps) {
        if (fare <= 0) return 0;
        return Math.max(1, fare - Math.min(3, Math.max(0, stamps) / 3));
    }

    /** Prêmio pago uma vez, quando o número de carimbos chega exatamente a um marco. */
    public static int reward(int stamps) {
        return switch (stamps) {
            case 3 -> 5;
            case 7 -> 12;
            case 12 -> 25;
            default -> 0;
        };
    }

    public static String title(int stamps) {
        if (stamps >= 12) return "Viajante de Verden";
        if (stamps >= 7) return "Estradeiro";
        if (stamps >= 3) return "Andarilho";
        return "Forasteiro";
    }
}
