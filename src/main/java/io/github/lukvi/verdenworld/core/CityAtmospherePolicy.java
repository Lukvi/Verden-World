package io.github.lukvi.verdenworld.core;

/**
 * Atmosfera das cidades descritas em docs/AUDITORIA_FIDELIDADE.md.
 * O traço visual vem dos livros; quantidades e horários são adaptação.
 */
public final class CityAtmospherePolicy {
    public enum Mood { NONE, JORD_FOG, MONTAINEZZ_PETALS, VEROOGH_LIGHTS, RIVER_FIREFLIES,
                       NAGDAAR_HAZE, SWAMP_MIST, DESERT_SAND, NORTH_SNOW, FLERIN_BREEZE }

    private CityAtmospherePolicy() { }

    public static Mood moodFor(String locationId) {
        if (locationId == null) return Mood.NONE;
        return switch (locationId) {
            case "flerin" -> Mood.FLERIN_BREEZE;
            case "jord", "norona" -> Mood.JORD_FOG;
            case "montainezz" -> Mood.MONTAINEZZ_PETALS;
            case "veroogh" -> Mood.VEROOGH_LIGHTS;
            case "intersecao_rios" -> Mood.RIVER_FIREFLIES;
            case "nagdaar" -> Mood.NAGDAAR_HAZE;
            case "pantano_kapenge", "pantano_palusfor", "pantano_nadder" -> Mood.SWAMP_MIST;
            case "deserto_yettus", "minas_yettus" -> Mood.DESERT_SAND;
            case "geerd", "koold" -> Mood.NORTH_SNOW;
            default -> Mood.NONE;
        };
    }

    /** Vagalumes da Interseção dos Rios e da Academia do Norte, só à noite. */
    public static int fireflies(Mood mood, int hour) {
        boolean night = hour < 5 || hour >= 18;
        boolean habitat = mood == Mood.RIVER_FIREFLIES || mood == Mood.MONTAINEZZ_PETALS;
        return night && habitat ? 6 : 0;
    }

    /** Flocos por ciclo nas terras do Norte. */
    public static int snow(Mood mood) {
        return switch (mood) {
            case NORTH_SNOW -> 24;
            case VEROOGH_LIGHTS, MONTAINEZZ_PETALS -> 12;
            default -> 0;
        };
    }

    /** Partículas por ciclo: névoa e luzes se adensam quando escurece. */
    public static int density(Mood mood, int hour) {
        boolean dark = hour < 8 || hour >= 18;
        return switch (mood) {
            case JORD_FOG -> dark ? 14 : 8;
            case MONTAINEZZ_PETALS -> 10;
            case VEROOGH_LIGHTS -> dark ? 12 : 3;
            case RIVER_FIREFLIES -> fireflies(mood, hour);
            // Neblina espessa no começo do dia, como no Prelúdio.
            case NAGDAAR_HAZE -> hour >= 5 && hour < 10 ? 18 : 5;
            case SWAMP_MIST -> 14;
            case DESERT_SAND -> 16;
            // Areia leve ao vento, mais rara que no deserto.
            case FLERIN_BREEZE -> 6;
            case NORTH_SNOW -> 0;
            case NONE -> 0;
        };
    }
}
