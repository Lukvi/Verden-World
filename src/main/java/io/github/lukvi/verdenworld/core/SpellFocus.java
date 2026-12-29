package io.github.lukvi.verdenworld.core;

/** Itens de conjuração: segurar um fortalece as magias da sua escola. Valores de gameplay. */
public final class SpellFocus {
    private SpellFocus() { }

    public static float bonus(String itemPath, String school) {
        return switch (itemPath) {
            case "rune_staff" -> 1.10F;
            case "seal_blade" -> 1.15F;
            case "razor_hat" -> school.equals("shadow") ? 1.30F : 1.0F;
            case "marie_presilha" -> school.equals("blood") ? 1.30F : 1.0F;
            case "casthiel_seal" -> school.equals("light") ? 1.30F : 1.0F;
            case "ember_staff" -> school.equals("fire") ? 1.30F : 1.0F;
            case "glacial_staff" -> school.equals("frost") ? 1.30F : 1.0F;
            case "storm_orb" -> school.equals("storm") || school.equals("wind") ? 1.25F : 1.0F;
            case "shadow_catalyst" -> school.equals("shadow") || school.equals("blood") ? 1.25F : 1.0F;
            default -> 1.0F;
        };
    }
}
