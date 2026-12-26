package io.github.lukvi.verdenworld.core;

public final class CityAtmospherePolicyChecks {
    public static void main(String[] args) {
        check(CityAtmospherePolicy.moodFor("jord") == CityAtmospherePolicy.Mood.JORD_FOG);
        check(CityAtmospherePolicy.moodFor("porto_jord") == CityAtmospherePolicy.Mood.NONE);
        check(CityAtmospherePolicy.moodFor(null) == CityAtmospherePolicy.Mood.NONE);
        check(CityAtmospherePolicy.density(CityAtmospherePolicy.Mood.VEROOGH_LIGHTS, 22)
                > CityAtmospherePolicy.density(CityAtmospherePolicy.Mood.VEROOGH_LIGHTS, 12));
        check(CityAtmospherePolicy.moodFor("pantano_nadder") == CityAtmospherePolicy.Mood.SWAMP_MIST);
        check(CityAtmospherePolicy.snow(CityAtmospherePolicy.moodFor("geerd")) > 0);
        check(CityAtmospherePolicy.snow(CityAtmospherePolicy.moodFor("deserto_yettus")) == 0);
        System.out.println("CityAtmospherePolicyChecks: OK");
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
}
