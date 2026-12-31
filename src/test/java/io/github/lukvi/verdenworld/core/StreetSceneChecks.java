package io.github.lukvi.verdenworld.core;

import java.util.List;

public final class StreetSceneChecks {
    public static void main(String[] args) {
        for (int roll = 0; roll < 200; roll++) {
            check(StreetScene.pick(16000, false, 6, true, roll) == null, "de noite a rua se cala");
            StreetScene.Kind wet = StreetScene.pick(5000, true, 6, true, roll);
            check(wet == StreetScene.Kind.CHAT, "na chuva só se conversa");
            check(StreetScene.pick(5000, false, 6, true, roll) != StreetScene.Kind.CRIER, "pregoeiro tem hora");
            StreetScene.Kind alone = StreetScene.pick(8000, false, 1, false, roll);
            check(alone == null || alone == StreetScene.Kind.MUSIC, "sozinho só dá para tocar");
            check(StreetScene.chat(roll * 120L, roll % 2 == 0, "", roll).size() >= 4, "conversa tem começo e fim");
            check(StreetScene.quarrel(roll).size() == 5, "discussão termina em acordo");
        }
        check(StreetScene.pick(1000, false, 4, true, 0) == StreetScene.Kind.CRIER, "de manhã há pregão");
        check(StreetScene.chat(5000, false, "Kai", 0).get(0).contains("Kai"), "o procurado vira assunto");
        List<String> news = StreetScene.news("Jord", List.of("Kai"), List.of("Feira"), 1);
        check(news.stream().anyMatch(l -> l.contains("Kai")) && news.stream().anyMatch(l -> l.contains("Feira")),
                "o pregão leva procurado e notícia");
        System.out.println("StreetSceneChecks ok");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
