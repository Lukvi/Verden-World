package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.RpgCanon;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Identidade de RPG de figurantes.
 * As raças especiais usadas aqui são limitadas às presenças confirmadas nos livros:
 * Tauren em Veroogh, anões nas Minas de Yettus e pandarinos em Montainezz.
 * Classe e subclasse são uma adaptação de gameplay baseada no catálogo atual do Tomo.
 */
public record ResidentIdentity(String race, String characterClass, String subclass) {
    public static ResidentIdentity generate(UUID seed) {
        return generate(seed, "");
    }

    public static ResidentIdentity generate(UUID seed, String locationId) {
        RpgCanon canon = VerdenWorldMod.rpgCanon();
        List<String> classes = new ArrayList<>(canon.classes().keySet());
        classes.sort(String::compareTo);
        if (classes.isEmpty()) return new ResidentIdentity("Humano", "Sem classe", "Sem subclasse");

        int hash = seed == null ? 0 : seed.hashCode();
        String race = raceForLocation(hash, locationId);
        String characterClass = classes.get(Math.floorMod(Integer.rotateLeft(hash, 11), classes.size()));
        List<String> subclasses = new ArrayList<>(
                canon.classes().get(characterClass).subclasses().keySet());
        subclasses.sort(String::compareTo);
        String subclass = subclasses.isEmpty() ? "Sem subclasse"
                : subclasses.get(Math.floorMod(Integer.rotateRight(hash, 7), subclasses.size()));
        return new ResidentIdentity(race, characterClass, subclass);
    }

    private static String raceForLocation(int hash, String locationId) {
        String location = locationId == null ? "" : locationId.toLowerCase(Locale.ROOT);
        // A população genérica permanece humana. Outras raças só aparecem
        // nos núcleos geográficos em que os livros efetivamente as apresentam.
        if ("minas_yettus".equals(location) && Math.floorMod(hash, 3) != 0) return "Anão";
        if ("montainezz".equals(location) && Math.floorMod(hash, 5) == 0) return "Pandarino";
        if (("veroogh".equals(location) || "geerd".equals(location))
                && Math.floorMod(hash, 6) == 0) return "Tauren";
        return "Humano";
    }
}
