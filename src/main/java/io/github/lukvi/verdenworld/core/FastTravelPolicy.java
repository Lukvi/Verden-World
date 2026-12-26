package io.github.lukvi.verdenworld.core;

/** Regras da viagem rápida: para onde se pode ir e quanto custa. Regras de jogo, não dos livros. */
public final class FastTravelPolicy {
    public static final int FREE_DISTANCE = 3000;
    public static final int MAX_PRICE = 12;
    public static final int COOLDOWN_TICKS = 200;

    private FastTravelPolicy() { }

    /** Capitais são conhecidas por todos; os demais lugares precisam ter sido descobertos. */
    public static boolean allowed(boolean discovered, boolean capital, boolean pending) {
        return !pending && (discovered || capital);
    }

    /** Preço em Mønters: de graça por perto, depois 1 a cada 10 km, com teto. */
    public static int price(double distance, boolean creative) {
        if (creative || distance <= FREE_DISTANCE) return 0;
        return (int) Math.min(MAX_PRICE, 1 + (long) (distance / 10000));
    }
}
