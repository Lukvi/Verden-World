package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Os acontecimentos de rua e a fama que eles rendem: quando há um, quanto vale e o que a cidade
 * passa a dizer. São regras de jogo e versos da adaptação, não fatos dos livros. Java puro.
 */
public final class EventPolicy {
    public enum Kind {
        THIEF("PEGA LADRÃO!", "thieves", 4), DUEL("DUELO NA PRAÇA", "duels", 5),
        CHILD("CRIANÇA PERDIDA", "children", 4),
        /** Alguém que você ajudou vem agradecer; nunca é sorteada por pick. */
        VISIT("UMA VISITA", "visits", 0),
        /** Três lutas seguidas, só em dia de torneio. */
        TOURNEY("TORNEIO DA PRAÇA", "tourneys", 10);

        public final String title;
        /** Nome do feito guardado na fama. */
        public final String deed;
        public final int reputation;

        Kind(String title, String deed, int reputation) {
            this.title = title;
            this.deed = deed;
            this.reputation = reputation;
        }
    }

    /** Primeiro acontecimento depois de chegar, e o descanso entre um e outro. */
    public static final long FIRST = 1200, REST = 6000;

    private EventPolicy() { }

    /** De noite só há duelo; de manhã ninguém está bêbado o bastante para desafiar. */
    public static Kind pick(long time, boolean rain, int roll) {
        long hour = Math.floorMod(time, 24000L);
        if (rain || hour >= 16000 && hour < 23500) return null;
        if (hour >= 12500) return Kind.DUEL;
        int slot = Math.floorMod(roll, 10);
        if (hour < 4000) return slot < 6 ? Kind.THIEF : Kind.CHILD;
        return slot < 4 ? Kind.THIEF : slot < 7 ? Kind.CHILD : Kind.DUEL;
    }

    public static int reward(Kind kind, int roll) {
        int base = kind == Kind.TOURNEY ? 40 : kind == Kind.DUEL ? 12 : kind == Kind.THIEF ? 8 : 5;
        return base + Math.floorMod(roll, 5);
    }

    /** O que se cochicha quando o jogador passa; vazio se ele não fez nada. */
    public static String whisper(String name, int thieves, int duels, int children, int roll) {
        List<String> lines = new ArrayList<>();
        if (thieves > 0) {
            lines.add("Olha, é " + name + "! Pegou um ladrão no meio da rua.");
            lines.add("Segure a bolsa... ah, é " + name + ". Pode soltar.");
        }
        if (duels > 0) {
            lines.add("É " + name + ", da praça. Não discuta com essa pessoa.");
            lines.add("Eu apostei contra " + name + " uma vez. Uma.");
        }
        if (children > 0) {
            lines.add(name + " trouxe o menino de volta. A mãe ainda chora contando.");
            lines.add("As crianças agora brincam de ser " + name + ".");
        }
        return lines.isEmpty() ? "" : lines.get(Math.floorMod(roll, lines.size()));
    }

    /** Os versos do músico sobre os feitos do jogador; vazio se ainda não há o que cantar. */
    public static List<String> ballad(String name, int thieves, int duels, int children) {
        List<String> verses = new ArrayList<>();
        if (thieves > 0) {
            verses.add("♪ Correu o larápio com ouro na mão...");
            verses.add("♪ ..." + name + " correu mais, e o pôs no chão!");
        }
        if (duels > 0) {
            verses.add("♪ Na roda da praça o aço cantou...");
            verses.add("♪ ...e só " + name + " de pé ficou!");
        }
        if (children > 0) {
            verses.add("♪ Chorava uma mãe ao cair do dia...");
            verses.add("♪ ..." + name + " voltou, e com quem ela queria!");
        }
        return verses;
    }

    /** Quanto tempo, no mundo, até quem foi ajudado aparecer: meio dia. */
    public static final long THANKS_AFTER = 12000;

    /** O que diz quem vem agradecer. */
    public static String thanks(boolean reformed, String player) {
        return reformed ? player + "! Arranjei serviço na padaria. O primeiro pão é seu."
                : player + "! Fiz biscoito com a mamãe. Guardei os melhores!";
    }

    /** As etapas do torneio e a força de quem se enfrenta em cada uma (a mesma escala dos rivais). */
    public static final String[] ROUNDS = {"Quartas", "Semifinal", "Final"};
    private static final int[] STRENGTH = {0, 1, 3};

    public static int strength(int round) {
        return STRENGTH[Math.max(0, Math.min(round, STRENGTH.length - 1))];
    }

    /** Um dia em cada sete há torneio; o primeiro é o terceiro do mundo. */
    public static boolean tourneyDay(long day) {
        return Math.floorMod(day, 7L) == 2;
    }

    /** A inscrição é de manhã até o meio da tarde. */
    public static boolean tourneyHours(long time) {
        return Math.floorMod(time, 24000L) < 9000;
    }

    /** O que a praça grita para quem vence o torneio. */
    public static String[] chants(String name) {
        return new String[]{name + "! " + name + "!", "Campeão! Campeão!", "Eu apostei certo!",
                "Vai ter música sobre isso!"};
    }

    /** A manchete do pregoeiro. */
    public static String headline(Kind kind, String name) {
        return switch (kind) {
            case THIEF -> name + " apanhou um ladrão em plena rua";
            case DUEL -> name + " venceu um duelo na praça";
            case CHILD -> name + " devolveu uma criança perdida à família";
            case VISIT -> "";
            case TOURNEY -> name + " é quem manda no torneio da praça";
        };
    }
}
