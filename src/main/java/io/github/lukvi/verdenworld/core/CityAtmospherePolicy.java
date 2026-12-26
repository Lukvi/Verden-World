package io.github.lukvi.verdenworld.core;

/**
 * Atmosfera das cidades descritas em docs/AUDITORIA_FIDELIDADE.md.
 * O traço visual vem dos livros; quantidades e horários são adaptação.
 */
public final class CityAtmospherePolicy {
    public enum Mood { NONE, JORD_FOG, MONTAINEZZ_PETALS, VEROOGH_LIGHTS, RIVER_FIREFLIES }

    private CityAtmospherePolicy() { }

    public static Mood moodFor(String locationId) {
        if (locationId == null) return Mood.NONE;
        return switch (locationId) {
            case "jord" -> Mood.JORD_FOG;
            case "montainezz" -> Mood.MONTAINEZZ_PETALS;
            case "veroogh" -> Mood.VEROOGH_LIGHTS;
            case "intersecao_rios" -> Mood.RIVER_FIREFLIES;
            default -> Mood.NONE;
        };
    }

    /** Vagalumes da Interseção dos Rios e da Academia do Norte, só à noite. */
    public static int fireflies(Mood mood, int hour) {
        boolean night = hour < 5 || hour >= 18;
        boolean habitat = mood == Mood.RIVER_FIREFLIES || mood == Mood.MONTAINEZZ_PETALS;
        return night && habitat ? 6 : 0;
    }

    /** Partículas por ciclo: névoa e luzes se adensam quando escurece. */
    public static int density(Mood mood, int hour) {
        boolean dark = hour < 8 || hour >= 18;
        return switch (mood) {
            case JORD_FOG -> dark ? 14 : 8;
            case MONTAINEZZ_PETALS -> 10;
            case VEROOGH_LIGHTS -> dark ? 12 : 3;
            case RIVER_FIREFLIES -> fireflies(mood, hour);
            case NONE -> 0;
        };
    }
}
