package io.github.lukvi.verdenworld.core;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class NpcSheetChecks {
    public static void main(String[] args) {
        Set<String> names = new HashSet<>();
        Set<NpcSheet.Temperament> temperaments = new HashSet<>();
        for (int i = 0; i < 300; i++) {
            UUID id = UUID.nameUUIDFromBytes(("npc" + i).getBytes());
            require(NpcSheet.name(id, "Humano").equals(NpcSheet.name(id, "Humano")), "nome estável");
            names.add(NpcSheet.name(id, "Humano"));
            temperaments.add(NpcSheet.temperament(id));
            int level = NpcSheet.level(id, true);
            require(level >= 7 && level <= NpcSheet.MAX_LEVEL, "nível de quem luta");
            require(NpcSheet.level(id, false) <= 12, "nível comum");
        }
        require(names.size() > 100, "nomes variados: " + names.size());
        require(temperaments.size() == NpcSheet.Temperament.values().length, "todos os temperamentos");
        require(NpcSheet.friendship(0).equals("Desconhecido"), "estranho");
        require(NpcSheet.friendship(10).equals("Amigo"), "amigo");
        require(NpcSheet.giftValue(NpcSheet.Temperament.CURIOUS, "book", false) == 3, "gosta");
        require(NpcSheet.giftValue(NpcSheet.Temperament.CURIOUS, "bread", true) == 1, "comida");
        require(NpcSheet.giftValue(NpcSheet.Temperament.CURIOUS, "dirt", false) == 0, "recusa");
        System.out.println("NpcSheetChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
