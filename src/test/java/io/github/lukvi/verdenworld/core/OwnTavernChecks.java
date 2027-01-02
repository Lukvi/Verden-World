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
        check(OwnTavernPolicy.step(0, true, true) == OwnTavernPolicy.Step.OFFER
                && OwnTavernPolicy.step(1, false, false) == OwnTavernPolicy.Step.HOME
                && OwnTavernPolicy.step(1, true, false) == OwnTavernPolicy.Step.SIGN
                && OwnTavernPolicy.step(1, true, true) == OwnTavernPolicy.Step.SERVE
                && OwnTavernPolicy.step(2, false, false) == OwnTavernPolicy.Step.DONE, "passos da missão");
        for (var step : OwnTavernPolicy.Step.values())
            check(!OwnTavernPolicy.instruction(step, 1).isBlank(), "passo sem texto: " + step);
        for (int tone : OwnTavernPolicy.TUNE) check(tone >= -1 && tone <= 24, "nota fora do alcance: " + tone);
        check(!OwnTavernPolicy.bardTime(20 * 60, 0) && OwnTavernPolicy.bardTime(20 * 60, 10)
                && !OwnTavernPolicy.bardTime(23 * 60, 100), "hora do músico");
        for (var served : OwnTavernPolicy.MENU)
            for (int seed = 0; seed < 8; seed++) {
                String note = OwnTavernPolicy.note(served, 0, seed);
                check(note.startsWith("Dia 1: ") && note.length() < 110 && !note.contains("%"), "recado: " + note);
            }
        var towns = new java.util.HashSet<String>();
        var items = new java.util.HashSet<String>();
        for (var house : OwnTavernPolicy.MENU) items.add(house.item());
        for (var recipe : OwnTavernPolicy.RECIPES) {
            check(StampPolicy.TOWNS.contains(recipe.town()) && towns.add(recipe.town()),
                    "receita sem carimbo ou repetida: " + recipe.town());
            check(items.add(recipe.dish().item()) && recipe.dish().price() > 0 && recipe.dish().name().contains(" "),
                    "prato repetido ou mal descrito: " + recipe.dish());
        }
        var none = java.util.Set.<String>of();
        check(OwnTavernPolicy.menu(none).equals(OwnTavernPolicy.MENU)
                && OwnTavernPolicy.menu(towns).size() == OwnTavernPolicy.MENU.size() + OwnTavernPolicy.RECIPES.size(),
                "cardápio cresce com os carimbos");
        int road = 0;
        for (int seed = 0; seed < 300; seed++) {
            check(OwnTavernPolicy.MENU.contains(OwnTavernPolicy.order(seed, none)), "pedido sem receita aprendida");
            if (!OwnTavernPolicy.MENU.contains(OwnTavernPolicy.order(seed, towns))) road++;
        }
        check(road == 100, "um em cada três pede receita da estrada: " + road);
        System.out.println("OwnTavernChecks: ok");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
