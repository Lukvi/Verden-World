package io.github.lukvi.verdenworld.core;

/** Cartas de agradecimento por trabalhos feitos. São textos de jogo, sem fatos novos sobre o mundo. */
public final class MailPolicy {
    public enum Kind { SHOP_DELIVERY, SHOP_GOODS, DELIVERY, HUNT, FETCH }

    /** Presente dentro do envelope: um item do mod e quantos. */
    public record Gift(String item, int count) { }

    /** O mensageiro só anda de dia: das 8h às 19h do relógio do painel. */
    public static final int FROM = 8 * 60, UNTIL = 19 * 60;
    public static final int QUEUE = 5;

    private MailPolicy() { }

    public static boolean onDuty(int minuteOfDay) {
        return minuteOfDay >= FROM && minuteOfDay < UNTIL;
    }

    /**
     * @param detail o destino da entrega, ou vazio
     * @param seed escolhe entre as formas de dizer
     */
    public static String body(Kind kind, String from, String place, String detail, String player, int seed) {
        String[] texts = switch (kind) {
            case SHOP_DELIVERY -> new String[] {
                    "Soubemos que o pacote chegou inteiro em " + detail + ". Por aqui o dia ficou mais leve.",
                    detail + " mandou dizer que recebeu tudo. Quando quiser outro frete, o balcão é seu.",
                    "O freguês de " + detail + " perguntou quem fez a entrega. Dissemos o seu nome com gosto."};
            case SHOP_GOODS -> new String[] {
                    "A mercadoria que você trouxe já está nas prateleiras. Passe para ver.",
                    "Com o que você trouxe, não precisamos mandar ninguém embora de mãos vazias.",
                    "Chegou em boa hora: o estoque estava no fim. Guardamos um agrado para você."};
            case DELIVERY -> new String[] {
                    "Li a encomenda com calma depois que você saiu. Obrigado por trazê-la até aqui.",
                    "Fazia tempo que eu esperava por aquilo. Não esqueço quem atravessa o caminho por mim.",
                    "Se voltar a " + place + ", me procure. Quero ouvir como foi a viagem."};
            case HUNT -> new String[] {
                    "Ontem a noite passou quieta. É bom dormir sem escutar nada lá fora.",
                    "As crianças voltaram a brincar perto da saída de " + place + ". Devemos isso a você.",
                    "Fui até o campo hoje cedo: nenhum sinal. Fez um trabalho limpo."};
            case FETCH -> new String[] {
                    "Já usei boa parte do que você me trouxe. Era exatamente o que faltava.",
                    "Eu teria levado dias para juntar aquilo sozinho. Obrigado pela mão.",
                    "Deu certo, graças a você. Mando um agrado, que é pouco mas é de coração."};
        };
        return "Para " + player + ",\n\n" + texts[Math.floorMod(seed, texts.length)] + "\n\n" + from + "\n" + place;
    }

    public static Gift gift(Kind kind, int seed) {
        Gift[] gifts = switch (kind) {
            case SHOP_DELIVERY, SHOP_GOODS -> new Gift[] {new Gift("monter", 6), new Gift("travelers_tea", 1)};
            case DELIVERY -> new Gift[] {new Gift("travelers_tea", 2), new Gift("monter", 8)};
            case HUNT -> new Gift[] {new Gift("monter", 10), new Gift("trail_marker", 1)};
            case FETCH -> new Gift[] {new Gift("travelers_tea", 1), new Gift("traveler_rope", 1)};
        };
        return gifts[Math.floorMod(seed / 7, gifts.length)];
    }
}
