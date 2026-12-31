package io.github.lukvi.verdenworld.core;

/** Quanto dos efeitos de ambiente o jogador quer ver. */
public enum AmbienceLevel {
    COMPLETOS, LEVES, DESLIGADOS;

    /** No nível leve, os efeitos rodam em metade do tempo. */
    public boolean runs(long time) {
        return switch (this) {
            case COMPLETOS -> true;
            case LEVES -> (time & 2) == 0;
            case DESLIGADOS -> false;
        };
    }

    public static AmbienceLevel parse(String text) {
        for (AmbienceLevel level : values()) {
            if (level.name().equalsIgnoreCase(text.trim())) return level;
        }
        return COMPLETOS;
    }
}
