package io.github.lukvi.verdenworld.core;

/**
 * Os rivais de rua: quem volta, mais forte, lembrando o que aconteceu, até virar amigo. São
 * personagens da adaptação, sorteados para cada jogador, não gente dos livros. Java puro.
 */
public final class RivalPolicy {
    /** Quantas vezes é preciso vencer o mesmo rival para ele desistir de ser rival. */
    public static final int FRIEND_AT = 3;

    private static final String[] NAMES = {"Brann", "Dera", "Holt", "Ysa", "Korin", "Malva", "Teodric", "Nessa"};
    private static final String[] FIGHTERS = {"o Punho Torto", "da Lâmina Cega", "Quebra-Mesa", "o Teimoso",
            "Sem-Recuo", "a Muralha"};
    private static final String[] THIEVES = {"Dedos-Leves", "o Rato de Feira", "Pé-de-Vento", "a Sombra Curta",
            "Bolso-Fundo", "o Escorregadio"};

    private RivalPolicy() { }

    public static String name(boolean thief, int roll) {
        String[] epithets = thief ? THIEVES : FIGHTERS;
        int r = Math.floorMod(roll, NAMES.length * epithets.length);
        return NAMES[r % NAMES.length] + ", " + epithets[r / NAMES.length];
    }

    public static String first(String full) {
        int comma = full.indexOf(',');
        return comma < 0 ? full : full.substring(0, comma);
    }

    public static float health(int beaten) {
        return 60.0F + 12.0F * Math.min(beaten, FRIEND_AT);
    }

    /** Ele se rende quando a vida cai a esta marca. */
    public static float yieldAt(int beaten) {
        return health(beaten) * 0.6F;
    }

    public static float damage(int beaten) {
        return 3.0F + 0.5F * Math.min(beaten, FRIEND_AT);
    }

    public static int pause(int beaten) {
        return 25 - 2 * Math.min(beaten, FRIEND_AT);
    }

    /** O passo do ladrão: quanto mais escapou, mais confiante e rápido. */
    public static double pace(int escapes) {
        return 0.92 + 0.04 * Math.min(escapes, 3);
    }

    /** O prêmio pela cabeça de um ladrão que já escapou. */
    public static int bounty(int escapes) {
        return 4 * Math.min(escapes, 4);
    }

    public static String rank(boolean thief, int won, int lost) {
        if (thief) return lost >= 3 ? "Lenda das feiras" : lost > 0 ? "Procurado" : "Mão ligeira";
        return won == 0 && lost == 0 ? "Desconhecido" : won > lost ? "Quer a revanche" : "Confiante";
    }

    /** @param beaten vezes que o jogador o venceu @param lost vezes que o jogador perdeu para ele */
    public static String challenge(int beaten, int lost) {
        if (beaten == 0 && lost == 0) return "Você! Soube que se acha bom de briga. Encara?";
        if (beaten == 0) return "Voltou para apanhar de novo? Gosto disso.";
        if (beaten == 1) return "Da última vez você me derrubou. Treinei. Encara?";
        return "Não durmo direito desde a última. Hoje é o dia!";
    }

    public static String yielding(int beatenNow) {
        if (beatenNow >= FRIEND_AT) return "Chega. Não vou te vencer nunca... aceita um amigo?";
        return beatenNow == 1 ? "Chega! Eu me rendo... por hoje." : "De novo?! Na próxima você não escapa.";
    }

    /** O que o ladrão grita enquanto foge. */
    public static String taunt(int escapes, int caught, int roll) {
        if (caught > 0 && escapes == 0) return "Você de novo não!";
        if (escapes > 0) return Math.floorMod(roll, 2) == 0 ? "Lembra de mim? Escapei uma vez!"
                : "Correu pouco da outra vez!";
        return "Não vai me pegar!";
    }

    public static String redemption() {
        return "Três vezes... Tá bom. Vou arranjar trabalho honesto.";
    }
}
