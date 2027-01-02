package io.github.lukvi.verdenworld.core;

/** Preço de contratar um condutor, em Mønters. Regra de jogo, não dos livros. */
public final class VoyageFarePolicy {
    public static final int TOUR = 2;
    public static final int MAX = 14;

    private VoyageFarePolicy() { }

    /** Voar custa o mesmo caminho mais uma taxa. */
    public static final int SKY_FEE = 6;

    /** Bandeirada de 2, mais 1 a cada 10 mil blocos de caminho, com teto. */
    public static int price(double length, boolean creative) {
        if (creative) return 0;
        return (int) Math.min(MAX, 2 + (long) (Math.max(0, length) / 10_000));
    }
}
