package io.github.lukvi.verdenworld.core;

import java.nio.file.Files;
import java.nio.file.Path;

public final class OwnTavernChecks {
    public static void main(String[] args) throws Exception {
        String lang = Files.readString(Path.of("src/main/resources/assets/verden_world/lang/pt_br.json"));
        for (var dish : OwnTavernPolicy.MENU) {
            check(dish.price() > 0 && dish.name().contains(" "), "prato mal descrito: " + dish);
            if (dish.item().startsWith("verden_world:"))
                check(lang.contains("\"item.verden_world." + dish.item().substring(13) + "\""),
                        "prato que não existe: " + dish.item());
        }
        check(!OwnTavernPolicy.open(OwnTavernPolicy.OPENS - 1) && OwnTavernPolicy.open(OwnTavernPolicy.OPENS)
                && !OwnTavernPolicy.open(OwnTavernPolicy.CLOSES), "horário da casa");
        check(OwnTavernPolicy.rank(0) == 0 && OwnTavernPolicy.rank(10) == 1 && OwnTavernPolicy.rank(30) == 2
                && OwnTavernPolicy.rank(1000) == 3, "fama da casa");
        var dish = OwnTavernPolicy.MENU.get(0);
        check(OwnTavernPolicy.pay(dish, 0, 0) == dish.price() + 1
                && OwnTavernPolicy.pay(dish, OwnTavernPolicy.PATIENCE, 0) == dish.price()
                && OwnTavernPolicy.pay(dish, 0, 10) == dish.price() + 2, "paga e gorjeta");
        check(OwnTavernPolicy.perDay(1000) <= 20 && OwnTavernPolicy.seats(1000) <= 4, "teto de fregueses");
        for (int seed = -50; seed < 50; seed++)
            check(OwnTavernPolicy.dish(seed) != null && OwnTavernPolicy.gap(seed) >= 400, "sorteio " + seed);
        System.out.println("OwnTavernChecks: ok");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
