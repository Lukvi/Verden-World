package io.github.lukvi.verdenworld.core;

/** A rotina da multidão: quanta gente há na rua e o que cada um foi fazer. Java puro. */
public final class CrowdPolicy {
    public enum Errand { MARKET, SQUARE, WORK, STROLL, TAVERN, HOME }

    private CrowdPolicy() { }

    /** Quantos figurantes circulam perto do jogador nesta hora (0 a 23999). */
    public static int size(long time, boolean rain) {
        long hour = Math.floorMod(time, 24000L);
        int size = hour < 1000 ? 5 : hour < 5000 ? 12 : hour < 8000 ? 16 : hour < 10500 ? 12
                : hour < 13000 ? 15 : hour < 15500 ? 7 : hour < 23000 ? 2 : 4;
        return rain ? size / 3 : size;
    }

    /** De manhã compra e trabalho, ao meio-dia a praça, à noite taverna ou casa. */
    public static Errand errand(long time, int roll) {
        long hour = Math.floorMod(time, 24000L);
        int slot = Math.floorMod(roll, 10);
        if (hour >= 14000 && hour < 23000) return slot < 5 ? Errand.TAVERN : Errand.HOME;
        if (hour >= 11000 && hour < 14000)
            return slot < 3 ? Errand.TAVERN : slot < 6 ? Errand.SQUARE : slot < 8 ? Errand.STROLL : Errand.HOME;
        if (hour >= 5000 && hour < 8000) return slot < 6 ? Errand.SQUARE : slot < 8 ? Errand.MARKET : Errand.STROLL;
        return slot < 4 ? Errand.MARKET : slot < 7 ? Errand.WORK : slot < 8 ? Errand.SQUARE : Errand.STROLL;
    }
}
