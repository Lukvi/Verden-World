package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

public final class SocialPolicyChecks {
    public static void main(String[] args) {
        var strangers = pair(false, BondPolicy.Status.NONE, false, false);
        var friends = pair(true, BondPolicy.Status.NONE, false, false);
        check(SocialPolicy.allowed(SocialPolicy.Ask.FRIEND, strangers), "amizade");
        check(!SocialPolicy.allowed(SocialPolicy.Ask.DATE, strangers), "namoro pede amizade antes");
        check(SocialPolicy.allowed(SocialPolicy.Ask.DATE, friends), "namoro");
        check(!SocialPolicy.allowed(SocialPolicy.Ask.DATE, pair(true, BondPolicy.Status.NONE, true, false)),
                "um par por vez");
        check(SocialPolicy.allowed(SocialPolicy.Ask.ENGAGE, pair(true, BondPolicy.Status.DATING, true, false)), "noivado");
        check(!SocialPolicy.allowed(SocialPolicy.Ask.WED, pair(true, BondPolicy.Status.DATING, true, false)), "casar antes da hora");
        for (var ask : SocialPolicy.Ask.values())
            check(!SocialPolicy.allowed(ask, pair(true, BondPolicy.Status.NONE, false, true)), "bloqueado: " + ask);

        // Nenhuma combinação pode passar da altura do painel.
        for (var status : BondPolicy.Status.values())
            for (boolean friend : new boolean[] {false, true}) {
                var actions = SocialPolicy.actions(new SocialPolicy.Pair(friend, status, false, false, true, false));
                var other = new PlayersUi.Other("a", "Ana", "", "", status.name(), friend, false, "quer algo", actions);
                var buttons = PlayersUi.buttons(0, 0, List.of(other), 0, 0);
                var seen = new ArrayList<PartyUi.Button>();
                for (var button : buttons) {
                    check(button.x() >= 0 && button.y() >= 0 && button.x() + button.w() <= PartyUi.SCREEN_W
                            && button.y() + button.h() <= PartyUi.SCREEN_H, "cabe: " + button.id());
                    for (var old : seen) check(button.x() >= old.x() + old.w() || old.x() >= button.x() + button.w()
                            || button.y() >= old.y() + old.h() || old.y() >= button.y() + button.h(),
                            "sobreposto: " + button.id() + " " + old.id());
                    seen.add(button);
                }
            }
    }

    private static SocialPolicy.Pair pair(boolean friends, BondPolicy.Status status, boolean taken, boolean blocked) {
        return new SocialPolicy.Pair(friends, status, taken, false, false, blocked);
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
