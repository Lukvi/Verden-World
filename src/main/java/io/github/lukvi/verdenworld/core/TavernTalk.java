package io.github.lukvi.verdenworld.core;

import java.util.List;

/**
 * O que se ouve numa taverna. Falas originais de gameplay, sem acrescentar fatos ao cânone.
 * Nas cenas, as linhas se alternam entre duas pessoas.
 */
public final class TavernTalk {
    public enum Kind { CHAT, DEAL, SHADY }

    private static final List<List<String>> CHAT = List.of(
            List.of("Viu o preço do pão hoje?", "Nem me fale. O padeiro jura que é a farinha.",
                    "Jura porque não é ele que paga."),
            List.of("Minha perna diz que vem chuva.", "Sua perna disse isso ontem.", "E ontem ela estava treinando."),
            List.of("Peguei um peixe deste tamanho.", "Da última vez era menor.", "Cresceu desde então."),
            List.of("Você ainda me deve uma rodada.", "Devo? Que memória terrível a sua.",
                    "Terrível é a sua, que esquece."),
            List.of("Ouvi uivos na estrada ontem.", "Era o vento.", "O vento não me seguiu até em casa."),
            List.of("Meu filho quer ser aventureiro.", "E você?", "Quero que ele aprenda um ofício que volte para o jantar."),
            List.of("Esse bardo está afinado hoje.", "Então você já bebeu o bastante."),
            List.of("Amanhã eu começo cedo.", "Você disse isso há três canecas."));

    private static final List<List<String>> DEAL = List.of(
            List.of("Três sacas de trigo, preço de amigo.", "Seu amigo é rico?", "Tá bom. Tiro um Monter por saca.",
                    "Agora somos amigos. Fechado!"),
            List.of("Vendo uma mula forte.", "Ela anda?", "Quando quer.", "Metade do preço, então.", "...Fechado."),
            List.of("Preciso de lenha antes do frio.", "Entrego em dois dias.", "Pago na entrega.",
                    "Paga metade agora.", "Feito. Aperte aqui."),
            List.of("Faz um telhado por quanto?", "Depende do tamanho do buraco.", "Do tamanho do céu.",
                    "Então traga mais Monters. Fechado?", "Fechado."),
            List.of("Fico com o barril inteiro.", "Inteiro custa caro.", "Caro é voltar aqui toda noite.",
                    "Negócio fechado."));

    private static final List<List<String>> SHADY = List.of(
            List.of("Trouxe o pacote?", "Fala baixo.", "Ninguém está ouvindo.", "Aquele ali está. Disfarça."),
            List.of("O portão fica sem guarda depois da troca.", "E quem te contou?", "Alguém que já foi pago."),
            List.of("Isso veio de onde?", "De um lugar que não sente falta.", "Não quero saber o resto."),
            List.of("O capitão anda fazendo perguntas.", "Então hoje a gente só bebe.", "Só bebe."),
            List.of("Sua parte.", "Falta um pouco.", "Falta o que você falou demais."));

    private static final List<String> INSULTS = List.of(
            "Repete o que você disse!", "Essa cadeira era minha!", "Você trapaceou nos dados!",
            "Derramou a minha bebida!", "Falou da minha mãe?!");
    private static final List<String> SHOUTS = List.of(
            "Toma essa!", "Vem!", "Ai!", "Segura!", "Meu nariz!", "Cuidado a caneca!", "Por Verden!",
            "Quem foi que me bateu?", "Eu só vim jantar!", "Isso é pela semana passada!");
    private static final List<String> DOWN = List.of(
            "Chega... chega...", "Vi estrelas.", "Vou ficar aqui no chão um pouco.", "Minhas costelas...");

    private TavernTalk() { }

    public static List<String> scene(Kind kind, int seed) {
        List<List<String>> pool = switch (kind) {
            case CHAT -> CHAT;
            case DEAL -> DEAL;
            case SHADY -> SHADY;
        };
        return pool.get(Math.floorMod(seed, pool.size()));
    }

    /** Conversa comum é o mais frequente; negócio aparece bastante; cochicho suspeito é raro. */
    public static Kind kind(int roll) {
        int r = Math.floorMod(roll, 10);
        return r < 6 ? Kind.CHAT : r < 9 ? Kind.DEAL : Kind.SHADY;
    }

    public static String insult(int seed) {
        return INSULTS.get(Math.floorMod(seed, INSULTS.size()));
    }

    public static String shout(int seed) {
        return SHOUTS.get(Math.floorMod(seed, SHOUTS.size()));
    }

    public static String down(int seed) {
        return DOWN.get(Math.floorMod(seed, DOWN.size()));
    }

    static List<List<String>> all() {
        var all = new java.util.ArrayList<List<String>>();
        all.addAll(CHAT);
        all.addAll(DEAL);
        all.addAll(SHADY);
        all.add(INSULTS);
        all.add(SHOUTS);
        all.add(DOWN);
        return all;
    }
}
