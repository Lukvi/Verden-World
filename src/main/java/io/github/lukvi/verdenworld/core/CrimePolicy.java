package io.github.lukvi.verdenworld.core;

/** Regras do nível de procurado: o que é crime, quantas estrelas, multa e como a guarda esquece. */
public final class CrimePolicy {
    /** @param points quanto o crime pesa no nível de procurado */
    public enum Crime {
        TRESPASS(2, "Invasão de castelo"),
        THEFT(3, "Roubo"),
        ASSAULT(4, "Agressão"),
        RESIST(8, "Agressão à guarda"),
        ESCAPE(22, "Fuga da prisão");

        public final int points;
        public final String label;

        Crime(int points, String label) {
            this.points = points;
            this.label = label;
        }
    }

    public static final int MAX_STARS = 5;
    /** Tempo sem guarda por perto até a primeira estrela cair, e entre uma estrela e a seguinte. */
    public static final int FIRST_FORGET = 1200, NEXT_FORGET = 600;
    /** Quanto o invasor tem para sair depois do aviso. */
    public static final int WARNING_TICKS = 200;
    public static final int PASS_PRICE = 15, FAME_TRUSTED = 5, MAX_POINTS = 30;
    private static final int[] FLOOR = {0, 1, 4, 8, 14, 22};

    private CrimePolicy() { }

    public static int stars(int points) {
        int stars = 0;
        while (stars < MAX_STARS && points >= FLOOR[stars + 1]) stars++;
        return stars;
    }

    public static int add(int points, Crime crime) {
        return Math.min(MAX_POINTS, Math.max(0, points) + crime.points);
    }

    /** Perde uma estrela: os pontos caem para o piso do nível de baixo. */
    public static int forget(int points) {
        int stars = stars(points);
        return stars <= 1 ? 0 : FLOOR[stars - 1];
    }

    public static int fine(int points) {
        return Math.max(0, points) * 8;
    }

    /** Até duas estrelas resolve-se com multa; daí para cima, só com fiança. */
    public static boolean needsBail(int points) {
        return stars(points) >= 3;
    }

    /** O que se paga na hora para não ser preso: a multa, ou a fiança, que sai pela metade a mais. */
    public static int payment(int points) {
        return needsBail(points) ? fine(points) * 3 / 2 : fine(points);
    }

    /** Caçadores de recompensa só se interessam por cabeça cara. */
    public static boolean hunted(int points, boolean fugitive) {
        return fugitive || stars(points) >= 4;
    }

    /** Na cela fica metade da multa, sem nunca passar do que o jogador carrega. */
    public static int confiscated(int points, int money) {
        return Math.max(0, Math.min(money, fine(points) / 2));
    }

    public static int guards(int points) {
        int stars = stars(points);
        return stars == 0 ? 0 : stars <= 2 ? 1 : stars == 3 ? 2 : 3;
    }

    public static String starsText(int points) {
        int stars = stars(points);
        return "★".repeat(stars) + "☆".repeat(MAX_STARS - stars);
    }

    /** Quem tem nome de sobra entra no castelo sem passe. */
    public static boolean trusted(int errands, int hunts, int deliveries, int blockades) {
        return errands + hunts + deliveries + blockades >= FAME_TRUSTED;
    }
}
