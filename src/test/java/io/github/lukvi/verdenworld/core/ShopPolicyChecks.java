package io.github.lukvi.verdenworld.core;

public final class ShopPolicyChecks {
    public static void main(String[] args) {
        check(ShopPolicy.open("SHOP", 9 * 60) && !ShopPolicy.open("SHOP", 22 * 60), "horário da loja");
        check(ShopPolicy.open("TAVERN", 23 * 60) && ShopPolicy.open("TAVERN", 60), "taverna à noite");
        check(!ShopPolicy.open("TAVERN", 5 * 60), "taverna fecha de madrugada");
        for (int seed = -5; seed < 6; seed++) {
            check(ShopPolicy.customers("TAVERN", 20 * 60, seed) >= 3, "taverna cheia à noite");
            check(ShopPolicy.customers("SHOP", 13 * 60, seed) >= 1, "sempre passa alguém");
            check(ShopPolicy.customers("SHOP", 22 * 60, seed) == 0, "loja fechada sem fila");
            check(!ShopPolicy.keeper("SHOP", seed).isBlank(), "nome");
        }
        check(ShopPolicy.children(30, 12 * 60) == 3 && ShopPolicy.children(2, 12 * 60) == 0, "crianças por adulto");
        check(ShopPolicy.children(30, 22 * 60) == 0, "à noite, em casa");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
