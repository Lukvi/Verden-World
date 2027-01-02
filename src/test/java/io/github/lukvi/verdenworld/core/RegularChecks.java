package io.github.lukvi.verdenworld.core;

import java.util.HashMap;

public final class RegularChecks {
    public static void main(String[] args) {
        for (var regular : RegularPolicy.ALL) {
            check(regular.story().size() == RegularPolicy.CHAPTERS && regular.count() > 0
                    && regular.gift().contains(":"), "freguês incompleto: " + regular.id());
            check(OwnTavernPolicy.MENU.stream().anyMatch(d -> d.item().equals(regular.dish())),
                    "prato fora do cardápio da casa: " + regular.dish());
            check(regular.letter().length() < 220, "carta não cabe na página: " + regular.id());
        }
        var told = new HashMap<String, Integer>();
        check(RegularPolicy.next(0, told) == null, "casa nova ainda não tem freguês fixo");
        check(RegularPolicy.next(6, told).id().equals("cartografa"), "a primeira é a cartógrafa");
        told.put("cartografa", 2);
        check(RegularPolicy.next(14, told).id().equals("pescador"), "o mais atrasado vem primeiro");
        int visits = 0;
        told.clear();
        for (var who = RegularPolicy.next(100, told); who != null; who = RegularPolicy.next(100, told)) {
            told.merge(who.id(), 1, Integer::sum);
            visits++;
        }
        check(visits == RegularPolicy.ALL.size() * RegularPolicy.CHAPTERS, "todas as histórias terminam");
        System.out.println("RegularChecks: ok");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
