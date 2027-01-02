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
        System.out.println("OwnTavernChecks: ok");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
