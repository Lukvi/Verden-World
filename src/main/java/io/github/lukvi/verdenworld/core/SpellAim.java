package io.github.lukvi.verdenworld.core;

/** Onde a magia vai agir, para o círculo de mira. range 0 = em volta de quem lança. */
public record SpellAim(double range, float radius) {
    public static SpellAim of(String effect) {
        if (effect.startsWith("spell:")) return switch (effect.substring(6)) {
            case "vento", "hidrocinese", "pragas" -> new SpellAim(0, 7.0F);
            case "areia", "nevoa" -> new SpellAim(0, 6.0F);
            case "luz" -> new SpellAim(0, 9.0F);
            case "crono" -> new SpellAim(0, 10.0F);
            case "geocinese" -> new SpellAim(3, 1.6F);
            case "teletransporte" -> new SpellAim(50, 0.7F);
            case "pirocinese", "gelo", "telecinese", "hipnose", "aura_explosiva", "magia_negra" ->
                    new SpellAim(24, 0.7F);
            default -> new SpellAim(0, 1.3F);
        };
        String[] parts = effect.split(":");
        if (parts.length < 3 || !parts[0].equals("art")) return new SpellAim(18, 0.7F);
        String arg = parts.length > 3 ? parts[3] : "-";
        return switch (parts[1]) {
            case "tempest" -> new SpellAim(20, 4.0F);
            case "trap" -> new SpellAim(10, 1.8F);
            case "totem" -> new SpellAim("book".equals(arg) ? 0 : 8, 6.0F);
            case "nova" -> new SpellAim(0, 6.0F);
            case "push" -> new SpellAim(0, 5.0F);
            case "root" -> "single".equals(arg) ? new SpellAim(20, 0.7F) : new SpellAim(0, 7.0F);
            case "stunburst", "blind", "curse", "fear", "dance" -> new SpellAim(0, 7.0F);
            case "heal", "cleanse" -> new SpellAim(0, 8.0F);
            case "blink" -> new SpellAim(20, 0.7F);
            case "bolt", "drain", "charm", "swap", "barrage" -> new SpellAim(24, 0.7F);
            case "cleave", "flurry", "breath" -> new SpellAim(3, 1.6F);
            default -> new SpellAim(0, 1.3F);
        };
    }
}
