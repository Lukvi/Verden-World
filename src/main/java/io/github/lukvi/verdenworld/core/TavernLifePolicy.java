package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

/** Regras das brigas, do batedor de carteira e da mercadoria de contrabando. */
public final class TavernLifePolicy {
    public static final int BRAWL_TICKS = 700, MIN_BRAWLERS = 3;
    /** Uma briga espontânea a cada tantas olhadas de meio segundo. */
    public static final int BRAWL_ODDS = 1100;
    /** Golpes do jogador e golpes entre fregueses até alguém cair. */
    public static final int PLAYER_KNOCKOUT = 3, KNOCKOUT = 6;
    /** A briga nunca deixa o jogador abaixo disto (em meios corações). */
    public static final float SAFE_HEALTH = 6.0F;
    public static final int FINE = 8, TIP = 6, TIP_KNOCKOUTS = 2;
    public static final int RAID_PERCENT = 15, RAID_FINE = 6, DEALS_PER_NIGHT = 4;
    public static final int THIEF_PATIENCE_TICKS = 600, THEFT_MIN = 3, THEFT_MAX = 8;

    /** Tudo custa pelo menos o que uma loja pagaria: não dá para revender com lucro. */
    private static final List<ShopCatalog.Good> CONTRABAND = List.of(
            new ShopCatalog.Good("verden_world:arcane_shard", 2, 11),
            new ShopCatalog.Good("verden_world:aura_essence", 1, 14),
            new ShopCatalog.Good("verden_world:healing_potion", 1, 11),
            new ShopCatalog.Good("verden_world:silver_heart_pendant", 1, 32),
            new ShopCatalog.Good("verden_world:traveler_dagger", 1, 11),
            new ShopCatalog.Good("minecraft:ender_pearl", 1, 18),
            new ShopCatalog.Good("minecraft:golden_apple", 1, 30),
            new ShopCatalog.Good("minecraft:spyglass", 1, 16));

    private TavernLifePolicy() { }

    public static List<ShopCatalog.Good> contraband() {
        return CONTRABAND;
    }

    /** O que o encapuzado trouxe nesta noite. */
    public static List<ShopCatalog.Good> contraband(long house, long night) {
        List<ShopCatalog.Good> offers = new ArrayList<>();
        int start = Math.floorMod(Long.hashCode(house * 31 + night), CONTRABAND.size());
        for (int i = 0; i < DEALS_PER_NIGHT; i++) offers.add(CONTRABAND.get((start + i) % CONTRABAND.size()));
        return offers;
    }

    /** Uma noite em três o encapuzado aparece. A madrugada ainda é a noite da véspera. */
    public static boolean dealerNight(long house, long night) {
        return Math.floorMod(Long.hashCode(house * 7 + night * 13), 3) == 0;
    }

    public static boolean thiefNight(long house, long night) {
        return Math.floorMod(Long.hashCode(house * 11 + night * 5), 4) == 1;
    }

    public static long night(long time) {
        return Math.floorDiv(time - 6000, 24000L);
    }

    public static int theft(int money, int roll) {
        return Math.min(money, THEFT_MIN + Math.floorMod(roll, THEFT_MAX - THEFT_MIN + 1));
    }
}
