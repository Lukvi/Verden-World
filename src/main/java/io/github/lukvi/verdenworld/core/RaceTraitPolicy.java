package io.github.lukvi.verdenworld.core;

/** Traços visíveis de cada povo, a partir do nome da raça gravado na ficha. */
public final class RaceTraitPolicy {
    public enum Trait { NONE, TAUREN_HORNS, ELF_EARS, PANDA }

    private RaceTraitPolicy() { }

    public static Trait traitFor(String race) {
        if (race == null) return Trait.NONE;
        if (race.startsWith("Tauren")) return Trait.TAUREN_HORNS;
        if (race.startsWith("Elfo")) return Trait.ELF_EARS;
        if (race.startsWith("Pandar")) return Trait.PANDA;
        return Trait.NONE;
    }
}
