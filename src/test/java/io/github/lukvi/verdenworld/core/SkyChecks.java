package io.github.lukvi.verdenworld.core;

import java.util.HashSet;
import java.util.Set;

/** O céu: ordem das estrelas, pontos e a tela cabendo nas telas pequenas. */
public final class SkyChecks {
    public static void main(String[] args) {
        var ids = new HashSet<String>();
        for (var sign : SkyPolicy.Sign.values()) {
            check(sign.stars.size() == 3, "três estrelas");
            for (var star : sign.stars) check(ids.add(star.id()) && star.effect().length() <= 70, "estrela " + star.id());
        }
        var war = SkyPolicy.Sign.GUERREIRO;
        check(SkyPolicy.state(war, 0, 0, Set.of(), 1) == SkyPolicy.State.LOCKED, "sem nível não acende");
        check(SkyPolicy.state(war, 0, 1, Set.of(), 1) == SkyPolicy.State.READY, "primeira pronta");
        check(SkyPolicy.state(war, 1, 9, Set.of(), 3) == SkyPolicy.State.LOCKED, "de baixo para cima");
        check(SkyPolicy.state(war, 1, 4, Set.of("braco"), 0) == SkyPolicy.State.NO_POINT, "sem ponto");
        check(SkyPolicy.points(0, 0) == 1 && SkyPolicy.points(6, 2) == 2 && SkyPolicy.points(0, 5) == 0, "pontos");
        for (int[] screen : new int[][] {{427, 240}, {320, 240}, {640, 360}})
            for (int s = 0; s < SkyPolicy.Sign.values().length; s++)
                for (int t = 0; t < 3; t++) {
                    int[] at = SkyUi.starAt(s, t, screen[0], screen[1]);
                    check(at[0] > 8 && at[0] < screen[0] - 8 && at[1] > 55 && at[1] < screen[1] - 66, "estrela na tela");
                    int[] hit = SkyUi.hit(at[0], at[1], screen[0], screen[1]);
                    check(hit != null && hit[0] == s && hit[1] == t, "clique na estrela");
                }
        System.out.println("SkyChecks: ok");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
