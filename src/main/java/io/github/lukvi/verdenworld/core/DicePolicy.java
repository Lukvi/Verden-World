package io.github.lukvi.verdenworld.core;

import java.util.List;

/** Dados de taverna: dois para cada lado, ganha a maior soma e o empate é da casa. */
public final class DicePolicy {
    public static final List<Integer> STAKES = List.of(2, 5, 10);
    /** Quanto um jogador pode ganhar da banca em um dia do mundo. */
    public static final int DAILY_WINNINGS = 40;

    private DicePolicy() { }

    public static boolean wins(int mine, int other, int house, int houseOther) {
        return mine + other > house + houseOther;
    }

    public static boolean allowed(int stake, int money, int wonToday) {
        return STAKES.contains(stake) && money >= stake && wonToday + stake <= DAILY_WINNINGS;
    }
}
