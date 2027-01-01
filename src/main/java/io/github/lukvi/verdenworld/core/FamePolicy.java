package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

/** Fama regional e títulos ganhos por feitos. Nomes e limiares são regras de jogo, não dos livros. */
public final class FamePolicy {
    /** O que o jogador já fez; a reputação é a maior entre as regiões. */
    public record Deeds(int errands, int hunts, int deliveries, int blockades, int thieves, int duels,
                        int children, int tourneys, int reputation) { }

    public static final int KNOWN = 10, RESPECTED = 25, HONOURED = 50, HERO = 75;
    public static final List<String> TITLES = List.of(
            "Mão Amiga", "Caçador", "Mensageiro", "Libertador da Interseção", "Figura Ilustre", "Herói do Povo",
            "Pega-Ladrão", "Campeão da Praça", "Anjo da Guarda",
            "Campeão do Torneio");
    private static final List<String> HOW = List.of(
            "conclua 5 encargos", "conclua 3 caçadas", "conclua 3 entregas", "desfaça um bloqueio de Nagdaar",
            "seja Honrado numa região", "seja Herói numa região",
            "apanhe 3 ladrões", "vença 3 duelos de praça", "devolva 3 crianças", "vença um torneio da praça");

    private FamePolicy() { }

    public static String rank(int reputation) {
        if (reputation >= HERO) return "Herói";
        if (reputation >= HONOURED) return "Honrado";
        if (reputation >= RESPECTED) return "Respeitado";
        return reputation >= KNOWN ? "Conhecido" : "Desconhecido";
    }

    public static List<String> unlocked(Deeds deeds) {
        boolean[] earned = {deeds.errands() >= 5, deeds.hunts() >= 3, deeds.deliveries() >= 3,
                deeds.blockades() >= 1, deeds.reputation() >= HONOURED, deeds.reputation() >= HERO,
                deeds.thieves() >= 3, deeds.duels() >= 3, deeds.children() >= 3, deeds.tourneys() >= 1};
        List<String> titles = new ArrayList<>();
        for (int i = 0; i < earned.length; i++) if (earned[i]) titles.add(TITLES.get(i));
        return titles;
    }

    public static String howToEarn(String title) {
        int index = TITLES.indexOf(title);
        return index < 0 ? "" : HOW.get(index);
    }

    /** Um morador paga um pouco mais a quem é conhecido: +10% a cada patamar. */
    public static int reward(int base, int reputation) {
        int tier = reputation >= HERO ? 4 : reputation >= HONOURED ? 3
                : reputation >= RESPECTED ? 2 : reputation >= KNOWN ? 1 : 0;
        return base + base * tier / 10;
    }

    /** O que o morador acrescenta ao cumprimento; vazio para um desconhecido. */
    public static String greeting(int reputation, String title, boolean guard) {
        if (reputation < KNOWN) return "";
        String name = title == null || title.isEmpty() ? "viajante" : title;
        if (guard) {
            return reputation >= HONOURED ? "O guarda se endireita. \"" + name + "! Passe quando quiser.\""
                    : "\"Já ouvi falar de você. Siga em paz.\"";
        }
        if (reputation >= HERO) return "\"É " + name + "! Esta terra deve muito a você.\"";
        if (reputation >= HONOURED) return "\"" + name + ", é uma honra ter você aqui.\"";
        if (reputation >= RESPECTED) return "\"Falam bem de você por aqui, " + name + ".\"";
        return "\"Você é quem andou ajudando o pessoal, não é?\"";
    }
}
