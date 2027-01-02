package io.github.lukvi.verdenworld.core;

/** Os primeiros objetivos e a grade de nascimento. */
public final class JourneyChecks {
    public static void main(String[] args) {
        var nothing = new JourneyPolicy.Facts(false, 0, false, false, false);
        var all = new JourneyPolicy.Facts(true, 3, true, true, true);
        for (int i = 0; i < JourneyPolicy.STEPS.size(); i++) {
            check(!JourneyPolicy.done(i, nothing), "quem chega sem nada não cumpriu o passo " + i);
            check(JourneyPolicy.done(i, all), "o passo " + i + " pode ser cumprido");
        }
        for (int[] screen : new int[][] {{427, 240}, {320, 240}}) {
            for (int i = 0; i < JourneyPolicy.BIRTHPLACES.size(); i++) {
                int[] at = JourneyUi.cardAt(i, screen[0], screen[1]);
                check(at[0] >= 0 && at[0] + JourneyUi.CARD_W <= screen[0] && at[1] >= 0
                        && at[1] + JourneyUi.CARD_H <= screen[1], "cartão " + i + " cabe em " + screen[0]);
                check(JourneyUi.hit(at[0] + 4, at[1] + 4, screen[0], screen[1]) == i, "clique no cartão " + i);
            }
        }
        System.out.println("JourneyChecks: ok");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
