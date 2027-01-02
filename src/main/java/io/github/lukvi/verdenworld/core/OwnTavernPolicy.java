package io.github.lukvi.verdenworld.core;

import java.util.List;

/** A taverna do jogador: cardápio, horário, paga e fama da casa. São regras de jogo, sem fatos novos. */
public final class OwnTavernPolicy {
    /** Um prato que os fregueses pedem: identificador do item, nome para a fala e paga em Mønters. */
    public record Dish(String item, String name, int price) { }

    public static final List<Dish> MENU = List.of(
            new Dish("minecraft:bread", "um pão", 2),
            new Dish("minecraft:baked_potato", "uma batata assada", 2),
            new Dish("minecraft:cooked_chicken", "um frango assado", 4),
            new Dish("minecraft:cooked_beef", "um bife", 4),
            new Dish("minecraft:mushroom_stew", "uma sopa de cogumelos", 5),
            new Dish("minecraft:pumpkin_pie", "uma torta de abóbora", 5),
            new Dish("verden_world:travel_stew", "um ensopado de viagem", 5),
            new Dish("verden_world:berry_porridge", "um mingau de frutas", 5),
            new Dish("verden_world:apple_preserves", "uma compota de maçã", 4),
            new Dish("verden_world:berry_juice", "um suco de frutas", 4));

    /** Abre das 11h às 23h do relógio do painel. */
    public static final int OPENS = 11 * 60, CLOSES = 23 * 60;
    /** Ticks que o freguês espera antes de desistir, e até quando a pressa rende gorjeta. */
    public static final int PATIENCE = 20 * 150, QUICK = 20 * 45;

    /** Fregueses servidos até o gato se mudar para a casa. */
    public static final int CAT_AFTER = 5;
    /** O músico aparece entre 19h e 22h, quando a casa já é conhecida. */
    public static final int BARD_FROM = 19 * 60, BARD_UNTIL = 22 * 60, BARD_RANK = 1;
    /** Quanto tempo ele toca. */
    public static final int SET_TICKS = 20 * 90;
    /** Recados que cabem no livro; os mais velhos dão lugar. */
    public static final int BOOK_LINES = 12;

    /**
     * A melodia da casa, composta para o mod: semitons de 0 a 24 do bloco musical, com -1 de pausa.
     * Toca em laço, uma nota a cada quatro ticks.
     */
    public static final int[] TUNE = {
            6, -1, 10, 13, 15, -1, 13, 10, 11, -1, 15, 18, 15, -1, -1, -1,
            13, -1, 10, 6, 8, -1, 11, 10, 8, -1, 5, 8, 6, -1, -1, -1,
            18, -1, 17, 15, 13, -1, 15, 10, 11, 13, 15, 11, 13, -1, -1, -1,
            15, -1, 13, 10, 11, -1, 10, 8, 5, 8, 10, 5, 6, -1, -1, -1};

    private static final String[] NOTES = {
            "Comi %s e saí outro. Volto com os amigos.",
            "A estrada foi comprida. %s e um canto seco eram tudo o que eu queria.",
            "Pedi %s sem esperar muito. Enganei-me, e com gosto.",
            "Anotem: aqui se serve %s como deve ser.",
            "Minha mãe fazia %s melhor. Mas só ela.",
            "Obrigado pela mesa. %s caiu bem depois da chuva.",
            "Se eu morasse por perto, almoçava %s todo dia.",
            "Paguei %s com o coração leve."};

    /** O recado de um freguês no livro da casa. */
    public static String note(Dish dish, long day, int seed) {
        String text = String.format(NOTES[Math.floorMod(seed, NOTES.length)], dish.name());
        return "Dia " + (day + 1) + ": " + Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    /** Se o músico pode chegar agora. */
    public static boolean bardTime(int minuteOfDay, int served) {
        return rank(served) >= BARD_RANK && minuteOfDay >= BARD_FROM && minuteOfDay < BARD_UNTIL;
    }

    private static final int[] RANKS = {0, 10, 30, 75};
    private static final String[] TITLES = {"Casa nova", "Taverna conhecida", "Taverna querida", "Parada obrigatória"};

    private OwnTavernPolicy() { }

    /** A missão opcional “Abra uma taverna”, que o taverneiro oferece. */
    public enum Step { OFFER, HOME, SIGN, SERVE, DONE }

    /** Estados guardados da missão. */
    public static final int NOT_ASKED = 0, ACCEPTED = 1, FINISHED = 2;
    /** Quantos fregueses cumprem a missão, e o que ela paga. */
    public static final int GOAL = 3, REWARD = 20;

    public static Step step(int quest, boolean hasHome, boolean open) {
        if (quest == FINISHED) return Step.DONE;
        if (quest == NOT_ASKED) return Step.OFFER;
        if (!hasHome) return Step.HOME;
        return open ? Step.SERVE : Step.SIGN;
    }

    /** O que fazer agora, para o balcão, o aviso e o mapa. */
    public static String instruction(Step step, int served) {
        return switch (step) {
            case OFFER -> "Quer tocar a sua própria taverna? Eu explico o caminho e empresto uma tabuleta.";
            case HOME -> "Arranje um teto: compre uma casa ou um lote num cartaz de casas e lotes, ou pelo diário (tecla J).";
            case SIGN -> "Na sua casa, use a Tabuleta de taverna no chão, onde quer o balcão.";
            case SERVE -> "Sirva " + GOAL + " fregueses (" + Math.min(served, GOAL) + "/" + GOAL
                    + "): com o prato na mão, clique em quem pediu. Eles vêm das 11h às 23h.";
            case DONE -> "A sua taverna já anda sozinha. Quanto mais gente servida, mais a casa fica conhecida.";
        };
    }

    public static boolean open(int minuteOfDay) {
        return minuteOfDay >= OPENS && minuteOfDay < CLOSES;
    }

    /** 0 a 3, conforme quantos fregueses já saíram servidos. */
    public static int rank(int served) {
        int rank = 0;
        while (rank + 1 < RANKS.length && served >= RANKS[rank + 1]) rank++;
        return rank;
    }

    public static String title(int served) {
        return TITLES[rank(served)];
    }

    /** Lugares ocupados ao mesmo tempo. */
    public static int seats(int served) {
        return rank(served) >= 2 ? 4 : 3;
    }

    /** Quantos fregueses aparecem num dia; o teto impede que a casa vire fábrica de moedas. */
    public static int perDay(int served) {
        return 12 + 2 * rank(served);
    }

    /** Quanto o freguês deixa: o prato, a gorjeta da pressa e um agrado pela fama da casa. */
    public static int pay(Dish dish, int waitedTicks, int served) {
        return dish.price() + (waitedTicks <= QUICK ? 1 : 0) + (rank(served) >= 1 ? 1 : 0);
    }

    public static Dish dish(int seed) {
        return MENU.get(Math.floorMod(seed, MENU.size()));
    }

    /** Ticks até o próximo freguês entrar. */
    public static int gap(int seed) {
        return 20 * (20 + Math.floorMod(seed, 25));
    }
}
