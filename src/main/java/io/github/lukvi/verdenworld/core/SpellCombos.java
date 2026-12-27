package io.github.lukvi.verdenworld.core;

/** Combinações entre elementos: o primeiro golpe marca, o segundo reage. Valores de gameplay. */
public final class SpellCombos {
    public static final int MARK_TICKS = 120;

    public enum Reaction {
        NONE(""), SHATTER("Estilhaçar"), ELECTROCUTE("Eletrocutar"), WILDFIRE("Incêndio"),
        TOXIC_BLAST("Explosão tóxica"), ECLIPSE("Eclipse"), FREEZE("Congelar");

        private final String label;

        Reaction(String label) { this.label = label; }

        public String label() { return label; }
    }

    private SpellCombos() { }

    /** Elemento de um golpe ou magia; vazio quando não combina com nada. */
    public static String element(String effect) {
        return switch (effect) {
            case "fire", "fireball", "pirocinese", "thuum" -> "fire";
            case "frost", "gelo" -> "ice";
            case "water", "hidrocinese" -> "water";
            case "wind", "vento" -> "wind";
            case "earth", "areia" -> "earth";
            case "storm" -> "storm";
            case "nature", "pragas" -> "nature";
            case "shadow", "magia_negra" -> "shadow";
            case "light", "light_ray" -> "light";
            default -> "";
        };
    }

    public static Reaction react(String mark, String hit) {
        if (pair(mark, hit, "ice", "earth")) return Reaction.SHATTER;
        if (pair(mark, hit, "water", "storm")) return Reaction.ELECTROCUTE;
        if (pair(mark, hit, "fire", "wind")) return Reaction.WILDFIRE;
        if (pair(mark, hit, "nature", "fire")) return Reaction.TOXIC_BLAST;
        if (pair(mark, hit, "shadow", "light")) return Reaction.ECLIPSE;
        if (pair(mark, hit, "water", "ice")) return Reaction.FREEZE;
        return Reaction.NONE;
    }

    private static boolean pair(String mark, String hit, String a, String b) {
        return mark.equals(a) && hit.equals(b) || mark.equals(b) && hit.equals(a);
    }
}
