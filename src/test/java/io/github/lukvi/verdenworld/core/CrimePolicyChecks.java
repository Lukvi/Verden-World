package io.github.lukvi.verdenworld.core;

public final class CrimePolicyChecks {
    public static void main(String[] args) {
        check(CrimePolicy.stars(0) == 0, "sem pontos não há estrela");
        check(CrimePolicy.stars(CrimePolicy.Crime.TRESPASS.points) == 1, "invasão vale uma estrela");
        check(CrimePolicy.stars(CrimePolicy.Crime.ASSAULT.points) == 2, "agressão vale duas");
        check(CrimePolicy.stars(CrimePolicy.Crime.RESIST.points) == 3, "bater em guarda vale três");
        check(CrimePolicy.stars(CrimePolicy.MAX_POINTS) == CrimePolicy.MAX_STARS, "o teto são cinco estrelas");
        int points = 0;
        for (int i = 0; i < 20; i++) points = CrimePolicy.add(points, CrimePolicy.Crime.RESIST);
        check(points == CrimePolicy.MAX_POINTS, "os pontos têm teto");
        for (int steps = 0; points > 0; steps++) {
            int next = CrimePolicy.forget(points);
            check(next < points && CrimePolicy.stars(next) == CrimePolicy.stars(points) - 1,
                    "esquecer tira uma estrela por vez");
            check(steps < CrimePolicy.MAX_STARS, "a guarda acaba esquecendo");
            points = next;
        }
        check(CrimePolicy.confiscated(8, 1000) == 32, "a cela custa metade da multa");
        check(CrimePolicy.confiscated(8, 5) == 5, "ninguém perde o que não tem");
        check(CrimePolicy.guards(0) == 0 && CrimePolicy.guards(1) == 1 && CrimePolicy.guards(30) == 3,
                "mais estrelas, mais guardas");
        check(CrimePolicy.starsText(4).equals("★★☆☆☆"), "estrelas escritas");
        check(CrimePolicy.trusted(2, 2, 1, 0) && !CrimePolicy.trusted(1, 1, 1, 0), "nome feito abre portas");
        check(!CrimePolicy.needsBail(4) && CrimePolicy.payment(4) == 32, "crime leve sai na multa");
        check(CrimePolicy.needsBail(8) && CrimePolicy.payment(8) == 96, "crime grave exige fiança, mais cara");
        check(CrimePolicy.hunted(14, false) && !CrimePolicy.hunted(8, false) && CrimePolicy.hunted(1, true),
                "caçadores vão atrás de foragido e cabeça cara");
        System.out.println("Crime: regras conferidas.");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
