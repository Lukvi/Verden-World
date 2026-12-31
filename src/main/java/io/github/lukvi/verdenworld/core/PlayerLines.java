package io.github.lukvi.verdenworld.core;

import java.util.List;
import java.util.Map;

/** O que o jogador diz ao escolher cada resposta. Vazio quando a escolha é só um gesto de menu. Java puro. */
public final class PlayerLines {
    private static final Map<String, List<String>> LINES = Map.ofEntries(
            Map.entry("lugar", List.of("O que pode me contar sobre este lugar?", "Sou novo por aqui. Como é este lugar?")),
            Map.entry("novidades", List.of("Alguma novidade por estas bandas?", "O que andam comentando?")),
            Map.entry("pessoa", List.of("E você, quem é?", "Fale um pouco de você.")),
            Map.entry("ajuda", List.of("Precisa de ajuda com alguma coisa?", "Posso fazer algo por você?")),
            Map.entry("aceitar", List.of("Pode contar comigo.", "Deixe comigo.")),
            Map.entry("entregar", List.of("Fiz o que você pediu.", "Está feito. Veja.")),
            Map.entry("entregar_carta", List.of("Trouxe uma coisa para você.", "Isto é seu, mandaram entregar.")),
            Map.entry("abandonar", List.of("Não vou conseguir fazer aquilo.", "Preciso desistir do que combinamos.")),
            Map.entry("presentear", List.of("Trouxe um presente.", "Vi isto e pensei em você.")),
            Map.entry("convidar", List.of("Quer vir comigo?", "A estrada é melhor com companhia. Vem?")),
            Map.entry("conversar", List.of("Tem um tempo para conversar?", "Vamos prosear um pouco.")),
            Map.entry("historia", List.of("Deixe eu contar o que me aconteceu na estrada.",
                    "Já ouviu a do viajante que dormiu no poço?")),
            Map.entry("piada", List.of("Por que o anão levou uma escada à taverna? A conta estava alta.",
                    "Sabe o que um mago diz quando erra o feitiço? “Era para ser assim.”")),
            Map.entry("elogio", List.of("Você é das pessoas que fazem um lugar valer a visita.",
                    "Gosto do jeito como você leva as coisas.")),
            Map.entry("vida", List.of("Como tem passado?", "E a vida, como vai?")),
            Map.entry("conselho", List.of("Queria um conselho seu.", "No meu lugar, o que você faria?")),
            Map.entry("flerte", List.of("Vim pela estrada, mas fiquei por sua causa.",
                    "Alguém já disse que a praça fica mais bonita com você nela?")),
            Map.entry("vinculo", List.of("Queria falar sobre nós dois.")),
            Map.entry("namorar", List.of("Quer namorar comigo?")),
            Map.entry("noivar", List.of("Quer se casar comigo?")),
            Map.entry("casar", List.of("Está na hora. Vamos celebrar o nosso casamento.")),
            Map.entry("morar", List.of("Vamos morar juntos aqui?")),
            Map.entry("terminar", List.of("Precisamos conversar. Acho que acabou.")),
            Map.entry("terminar_sim", List.of("Sim. Tenho certeza.")),
            Map.entry("adeus", List.of("Até logo.", "Nos vemos por aí.")));

    private PlayerLines() { }

    public static String of(String option, int roll) {
        List<String> lines = LINES.get(option);
        return lines == null ? "" : lines.get(Math.floorMod(roll, lines.size()));
    }
}
