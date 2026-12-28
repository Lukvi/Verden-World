package io.github.lukvi.verdenworld.core;

import java.util.List;

public final class TavernNightChecks {
    public static void main(String[] args) {
        check(DicePolicy.wins(6, 5, 4, 6) && !DicePolicy.wins(3, 3, 4, 2), "empate é da casa");
        check(DicePolicy.allowed(5, 5, 0) && !DicePolicy.allowed(5, 4, 0), "aposta paga");
        check(!DicePolicy.allowed(3, 100, 0) && !DicePolicy.allowed(10, 100, 35), "limites");
        check(RumorPolicy.direction(0, -100).equals("norte") && RumorPolicy.direction(100, 0).equals("leste"), "rumo");
        check(RumorPolicy.direction(-100, 100).equals("sudoeste"), "rumo diagonal");
        check(RumorPolicy.rumor("Geerd", 300, 400, -12).contains("500 blocos"), "distância");

        boolean delivery = false, supply = false;
        for (long day = 0; day < 12; day++) {
            var job = JobPolicy.offer(77, day, "FISH", List.of(new JobPolicy.Destination(9, "Quitanda", 120)));
            if (job.delivery()) delivery = job.destination() == 9 && job.reward() == 10;
            else supply = job.item().equals("minecraft:cod") && JobPolicy.describe(job).contains("bacalhau");
        }
        check(delivery && supply, "os dois tipos de pedido");
        check(!JobPolicy.offer(1, 1, "FISH", List.of()).delivery(), "sem destino não há entrega");
        for (String trade : ShopCatalog.trades()) {
            for (var good : ShopCatalog.goods(trade))
                for (int done : new int[] {0, 3, 8, 50})
                    check(JobPolicy.price(good, done) > good.buyback() && JobPolicy.price(good, done) <= good.price(),
                            "desconto: " + good);
        }

        for (String view : new String[] {"balcao", "trabalho", "dados"}) {
            var counter = new ShopUi.Counter("Taverna", "Ana", 50, "", List.of("balcao", "trabalho"), view, List.of(), List.of("texto"),
                    List.of(new ShopUi.Action("aceitar", "Aceitar")), new int[] {1, 2, 3, 4});
            for (var button : ShopUi.buttons(0, 0, counter, 0))
                check(button.x() >= 0 && button.x() + button.w() <= PartyUi.SCREEN_W
                        && button.y() + button.h() <= PartyUi.SCREEN_H, view + " cabe: " + button.id());
        }
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
