package io.github.lukvi.verdenworld.core;

import java.util.List;
import java.util.Map;

/**
 * Os fregueses fixos da taverna do jogador: gente comum que volta, conta a própria história aos poucos
 * e um dia escreve. São personagens do jogo, sem nome próprio e sem fatos do mundo dos livros.
 */
public final class RegularPolicy {
    /** @param after fregueses servidos até a primeira visita; dish é um prato do cardápio da casa. */
    public record Regular(String id, String title, int after, String dish, List<String> story,
                          String letter, String gift, int count) { }

    public static final int CHAPTERS = 4;
    /** Um freguês fixo paga este agrado além do prato. */
    public static final int EXTRA = 2;

    public static final List<Regular> ALL = List.of(
            new Regular("cartografa", "Cartógrafa", 6, "minecraft:pumpkin_pie", List.of(
                    "Desenho estradas. A sua porta acaba de entrar no meu mapa.",
                    "Passei a noite corrigindo um rio que pus no lugar errado. Ninguém notaria. Eu notaria.",
                    "Minha mãe dizia que mapa bom é o que leva alguém de volta. Faz tempo que não volto.",
                    "Decidi: vou para casa. A torta ajudou na coragem."),
                    "Cheguei. Minha mãe abriu a porta antes de eu bater.\n\nFique com a minha luneta: já achei o que "
                            + "procurava.",
                    "minecraft:spyglass", 1),
            new Regular("pescador", "Pescador", 14, "minecraft:mushroom_stew", List.of(
                    "Sopa, por favor. Peixe eu já vejo o dia inteiro.",
                    "Há trinta anos saio antes do sol. O sol nunca agradeceu.",
                    "Meu neto quer aprender. Tenho pouca paciência e muita linha embaraçada.",
                    "Ele pegou o primeiro. Pequeno assim. Chorou os dois."),
                    "O menino pesca melhor que eu, mas não conte a ele.\n\nVai junto a minha vara antiga. "
                            + "Ela sabe o caminho da água.",
                    "minecraft:fishing_rod", 1),
            new Regular("jardineira", "Jardineira", 24, "verden_world:apple_preserves", List.of(
                    "Essa compota tem gosto de quintal. Quem colheu as maçãs?",
                    "Plantei um canteiro na janela. Morreu tudo. Vou tentar de novo.",
                    "Brotou uma coisa. Não é o que plantei, mas é verde e é minha.",
                    "Era abóbora! Na janela! Os vizinhos estão preocupados."),
                    "A abóbora venceu a janela e tomou a escada.\n\nGuardei sementes para você. "
                            + "Plante no chão, aprenda comigo.",
                    "minecraft:pumpkin_seeds", 16),
            new Regular("soldado", "Soldado de folga", 36, "minecraft:cooked_beef", List.of(
                    "Um bife e silêncio, se tiver os dois.",
                    "Não durmo bem no quartel. Aqui cochilei na cadeira.",
                    "Pedi baixa. Ninguém acredita, nem eu.",
                    "Vou abrir uma oficina. Consertar coisas em vez de quebrar."),
                    "A oficina abriu. O primeiro conserto foi uma cadeira, em sua homenagem.\n\nO escudo é seu. "
                            + "Espero que não precise.",
                    "minecraft:shield", 1));

    private RegularPolicy() { }

    /** Quem aparece hoje: entre os que já conhecem a casa e têm o que contar, o de história mais atrasada. */
    public static Regular next(int served, Map<String, Integer> chapters) {
        Regular best = null;
        for (Regular regular : ALL) {
            int told = chapters.getOrDefault(regular.id(), 0);
            if (served < regular.after() || told >= CHAPTERS) continue;
            if (best == null || told < chapters.getOrDefault(best.id(), 0)) best = regular;
        }
        return best;
    }
}
