package io.github.lukvi.verdenworld.core;

/** Regras da prisão: pena, rotina do dia, trabalho e o que um carcereiro enxerga. */
public final class PrisonPolicy {
    /** Um trecho do dia. {@code open} diz se o portão da cela fica aberto. */
    public enum Phase {
        CHAMADA("Chamada", "Fique na cela para a contagem.", false),
        CAFE("Café", "Pegue a ração no barril do rancho.", true),
        TRABALHO("Trabalho", "Quebre pedra na pedreira para abater a pena.", true),
        PATIO("Pátio", "Converse com os outros presos.", true),
        JANTA("Janta", "Pegue a ração no barril do rancho.", true),
        RECOLHER("Recolher", "Cela trancada. Clique no feno para dormir.", false);

        public final String label, order;
        public final boolean open;

        Phase(String label, String order, boolean open) {
            this.label = label;
            this.order = order;
            this.open = open;
        }
    }

    /** Pena por estrela, em ticks; Motry começa bem mais pesada. */
    public static final int PER_STAR = 4800, MOTRY_BASE = 9600, CURFEW_TICKS = 400;
    public static final int STRIKES_PER_LOAD = 5, LOADS_PER_DAY = 12, LOAD_CREDIT = 250, SLEEP_CREDIT = 2400;
    public static final int PICK_PRICE = 3, PICK_TRIES = 8, BROKE_RULE = 2400;
    /** Tempo para esconder a colher depois do grito de revista, e quanto dura a solitária. */
    public static final int INSPECTION_TICKS = 200, SOLITARY_TICKS = 2400;
    /** Dias de jogo até a guarda desistir de um foragido. */
    public static final int FUGITIVE_DAYS = 3;
    /** Quanto o alerta precisa encher para o fugitivo ser pego. */
    public static final int ALERT_FULL = 30;

    private PrisonPolicy() { }

    /** @param timeOfDay hora do mundo; 0 é o amanhecer */
    public static Phase phase(long timeOfDay) {
        long time = Math.floorMod(timeOfDay, 24000L);
        if (time >= 23500 || time < 1000) return Phase.CHAMADA;
        if (time < 2000) return Phase.CAFE;
        if (time < 7000) return Phase.TRABALHO;
        if (time < 11000) return Phase.PATIO;
        if (time < 13000) return Phase.JANTA;
        return Phase.RECOLHER;
    }

    public static int sentence(int stars) {
        return Math.max(1, Math.min(CrimePolicy.MAX_STARS, stars)) * PER_STAR;
    }

    public static int motrySentence(int stars) {
        return MOTRY_BASE + sentence(stars);
    }

    public static String clock(int ticks) {
        int seconds = Math.max(0, ticks + 19) / 20;
        return seconds / 60 + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
    }

    /**
     * Alcance da vista de um carcereiro.
     *
     * @param facing cosseno entre o olhar dele e a direção do preso
     */
    public static boolean sees(double distance, double facing, boolean sneaking) {
        if (distance <= 2.0) return true;
        double range = sneaking ? 6.0 : 13.0;
        return distance <= range && facing > 0.35;
    }
}
