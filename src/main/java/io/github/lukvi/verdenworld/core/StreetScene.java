package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

/**
 * As cenas de rua: que cena cabe agora e o que é dito nela. Java puro.
 * São falas do cotidiano da adaptação, não fatos dos livros.
 */
public final class StreetScene {
    public enum Kind { CHAT, QUARREL, MUSIC, CRIER }

    private static final String[][] CHATS = {
            {"Viu o preço do pão hoje?", "Nem me fale. O padeiro culpa a estrada.", "A estrada leva culpa de tudo.", "Porque quase sempre merece."},
            {"Sonhei que achava um baú de Mønters.", "E aí?", "Acordei na hora de abrir.", "Típico. Volte a dormir e me traga metade."},
            {"Meu primo jura que viu um lobo do tamanho de um boi.", "Seu primo também jurou que não bebia.", "Dessa vez ele tremia.", "Então hoje ninguém sai da cidade sozinho."},
            {"Vai à taverna mais tarde?", "Só se não houver briga como da outra vez.", "Sem briga não tem graça.", "Para você, que sai pela janela."},
            {"Dizem que a academia abriu vagas.", "Para quem sabe fazer o quê?", "Qualquer coisa que não exploda o alojamento.", "Então meu filho está fora."},
            {"Chegou carroça nova no mercado.", "Trazendo o quê?", "Sal, couro e muita história mal contada.", "Fico com o sal."},
    };
    private static final String[][] MORNING = {
            {"Bom dia! Acordou cedo.", "O galo não me deu escolha.", "Então aproveite: o pão ainda está quente.", "Essa é a melhor notícia do dia."},
    };
    private static final String[][] EVENING = {
            {"Já está escurecendo.", "Feche bem a janela hoje.", "Ouviu alguma coisa ontem?", "Ouvi. Preferia não ter ouvido."},
    };
    private static final String[][] RAIN = {
            {"Essa chuva não para.", "A horta agradece.", "Meu telhado, não.", "Ponha um balde e chame de fonte."},
    };
    private static final String[][] QUARRELS = {
            {"Essa cesta era minha!", "Sua? Ela estava largada no meio da rua!", "Largada não, descansando!", "Então descanse as duas e leve embora!", "...Tá. Me ajuda a carregar?"},
            {"Você me deve cinco Mønters.", "Eu paguei com um queijo.", "O queijo andava sozinho!", "Era queijo curado!", "Três Mønters e esquecemos o queijo."},
            {"Seu bode comeu meu varal.", "Ele é sensível, não grite.", "Sensível? Ele comeu minha melhor camisa!", "Então ele tem bom gosto.", "Saia daqui antes que eu peça o bode de volta."},
    };

    private StreetScene() { }

    /**
     * Escolhe a cena. Com chuva só há conversa; o pregoeiro trabalha de manhã e no fim da tarde,
     * e o músico do meio-dia ao anoitecer. De noite a rua se cala.
     */
    public static Kind pick(long time, boolean rain, int adults, boolean nearSquare, int roll) {
        long hour = Math.floorMod(time, 24000L);
        if (adults < 1 || hour >= 14000 && hour < 23500) return null;
        if (rain) return adults >= 2 ? Kind.CHAT : null;
        boolean crier = nearSquare && (hour < 3000 || hour >= 10000 && hour < 12500);
        boolean music = hour >= 6000;
        int slot = Math.floorMod(roll, 10);
        if (slot == 0 && crier) return Kind.CRIER;
        if (slot <= 2 && music) return Kind.MUSIC;
        if (adults < 2) return null;
        return slot == 3 ? Kind.QUARREL : Kind.CHAT;
    }

    /** As falas de uma conversa, alternando entre os dois. */
    public static List<String> chat(long time, boolean rain, String wanted, int roll) {
        if (wanted != null && !wanted.isEmpty() && Math.floorMod(roll, 3) == 0)
            return List.of("Viu o cartaz de " + wanted + "?", "Vi. Dizem que a recompensa é boa.",
                    "Boa o bastante para você tentar?", "Boa o bastante para eu trancar a porta.");
        long hour = Math.floorMod(time, 24000L);
        String[][] pool = rain ? RAIN : hour < 3000 && Math.floorMod(roll, 2) == 0 ? MORNING
                : hour >= 11500 && Math.floorMod(roll, 2) == 0 ? EVENING : CHATS;
        return List.of(pool[Math.floorMod(roll / 7, pool.length)]);
    }

    public static List<String> quarrel(int roll) {
        return List.of(QUARRELS[Math.floorMod(roll, QUARRELS.length)]);
    }

    /** O que o pregoeiro anuncia: procurados, notícias do dia e um recado. */
    public static List<String> news(String city, List<String> wanted, List<String> events, int roll) {
        List<String> lines = new ArrayList<>();
        lines.add("Ouçam, ouçam! Notícias de " + city + "!");
        for (int i = 0; i < Math.min(2, wanted.size()); i++)
            lines.add("Procura-se " + wanted.get(i) + "! A guarda paga por notícias!");
        for (int i = 0; i < Math.min(2, events.size()); i++) lines.add("Hoje: " + events.get(i) + "!");
        String[] notes = {"Quem perdeu um bode, procure no varal do vizinho!",
                "Água do poço se ferve antes de reclamar!", "Carroça parada na praça paga multa!",
                "Aprendizes: feitiço dentro de casa, não!"};
        lines.add(notes[Math.floorMod(roll, notes.length)]);
        lines.add("É tudo por hoje. Circulando!");
        return lines;
    }
}
