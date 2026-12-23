package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.RpgCanon;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Identidade de RPG de um habitante gerada apenas a partir do catálogo canônico.
 * Raças ocultas não são distribuídas à população comum por geração aleatória.
 */
public record ResidentIdentity(String race, String characterClass, String subclass) {
    public static ResidentIdentity generate(UUID seed) {
        RpgCanon canon = VerdenWorldMod.rpgCanon();
        List<String> races = canon.races().values().stream()
                .filter(race -> "comum".equalsIgnoreCase(race.group()))
                .map(RpgCanon.Race::name).sorted().toList();
        List<String> classes = new ArrayList<>(canon.classes().keySet());
        classes.sort(String::compareTo);
        if (races.isEmpty() || classes.isEmpty())
            return new ResidentIdentity("Humano", "Aventureiro", "Geral");

        int hash = seed == null ? 0 : seed.hashCode();
        String race = races.get(Math.floorMod(hash, races.size()));
        String characterClass = classes.get(Math.floorMod(Integer.rotateLeft(hash, 11), classes.size()));
        List<String> subclasses = new ArrayList<>(
                canon.classes().get(characterClass).subclasses().keySet());
        subclasses.sort(String::compareTo);
        String subclass = subclasses.isEmpty() ? "Geral"
                : subclasses.get(Math.floorMod(Integer.rotateRight(hash, 7), subclasses.size()));
        return new ResidentIdentity(race, characterClass, subclass);
    }
}
