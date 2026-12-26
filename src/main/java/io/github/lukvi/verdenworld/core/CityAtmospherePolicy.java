package io.github.lukvi.verdenworld.core;

/**
 * Atmosfera das cidades descritas em docs/AUDITORIA_FIDELIDADE.md.
 * O traço visual vem dos livros; quantidades e horários são adaptação.
 */
public final class CityAtmospherePolicy {
    public enum Mood { NONE, JORD_FOG, MONTAINEZZ_PETALS, VEROOGH_LIGHTS }

    private CityAtmospherePolicy() { }

    public static Mood moodFor(String locationId) {
        if (locationId == null) return Mood.NONE;
        return switch (locationId) {
            case "jord" -> Mood.JORD_FOG;
            case "montainezz" -> Mood.MONTAINEZZ_PETALS;
            case "veroogh" -> Mood.VEROOGH_LIGHTS;
            default -> Mood.NONE;
        };
    }

    /** Partículas por ciclo: névoa e luzes se adensam quando escurece. */
    public static int density(Mood mood, int hour) {
        boolean dark = hour < 8 || hour >= 18;
        return switch (mood) {
            case JORD_FOG -> dark ? 14 : 8;
            case MONTAINEZZ_PETALS -> 10;
            case VEROOGH_LIGHTS -> dark ? 12 : 3;
            case NONE -> 0;
        };
    }
}
