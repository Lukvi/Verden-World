package io.github.lukvi.verdenworld.core;

import java.util.List;

public final class PartyPolicyChecks {
    public static void main(String[] args) {
        for (var temperament : NpcSheet.Temperament.values()) {
            check(PartyPolicy.requiredAffinity(temperament) >= 5, "convite pede amizade");
            check(!PartyPolicy.refusal(temperament).isBlank() && !PartyPolicy.acceptance(temperament).isBlank(), "falas");
        }
        check(PartyPolicy.retreatHealth(NpcSheet.Temperament.BRAVE)
                < PartyPolicy.retreatHealth(NpcSheet.Temperament.CAUTIOUS), "corajoso recua depois");
        check(PartyPolicy.fightsUnarmed(NpcSheet.Temperament.BRAVE, 0), "corajoso");
        check(PartyPolicy.fightsUnarmed(NpcSheet.Temperament.KIND, 25), "amigo de confiança defende");
        check(!PartyPolicy.fightsUnarmed(NpcSheet.Temperament.KIND, 10), "os demais fogem");
        check(PartyPolicy.engages(PartyPolicy.Stance.ATTACK, 12, false), "atacar");
        check(!PartyPolicy.engages(PartyPolicy.Stance.DEFEND, 12, false), "defender não caça");
        check(PartyPolicy.engages(PartyPolicy.Stance.DEFEND, 12, true), "defender reage");
        check(!PartyPolicy.engages(PartyPolicy.Stance.PASSIVE, 1, true), "não lutar");
        check(PartyPolicy.Stance.PASSIVE.next() == PartyPolicy.Stance.ATTACK, "postura gira");

        var member = new PartyUi.Member("a", "Bram", "Humano", "Mago", "Elemental", 7, "Gentil", "Amigo", 10, 34,
                "Seguindo", "Defender", "bolt", "fire", List.of("Chama"), "", false, false);
        var buttons = PartyUi.buttons(0, 0, List.of(member), 0);
        check(buttons.size() == 8, "três abas, um membro e quatro ações");
        for (var button : buttons) check(button.x() >= 0 && button.y() >= 0
                && button.x() + button.w() <= PartyUi.SCREEN_W && button.y() + button.h() <= PartyUi.SCREEN_H, "cabe");
        check(PartyUi.buttons(0, 0, List.of(), 0).size() == 3, "grupo vazio só tem as abas");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
