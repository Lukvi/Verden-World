package io.github.lukvi.verdenworld.core;

/**
 * Agenda determinística para figurantes de localidades.
 * Horários e destinos são adaptações de gameplay, não biografias ou costumes canônicos.
 */
public final class AmbientRoutinePlanner {
    public record Plan(DailyRoutine.Activity activity, int offsetX, int offsetZ,
                       boolean remainInPlace, double movementSpeed) { }

    private AmbientRoutinePlanner() { }

    public static Plan plan(String profileId, int minuteOfDay,
                            boolean adverseWeather, boolean communityEvent) {
        int minute = Math.floorMod(minuteOfDay, DailyRoutine.MINUTES_PER_DAY);
        // Clima perigoso sempre prevalece. Eventos comunitários, porém,
        // podem ocorrer fora do expediente comum e devem convocar moradores
        // mesmo nos horários em que normalmente estariam descansando.
        if (adverseWeather)
            return new Plan(DailyRoutine.Activity.REST, 0, 0, true, 0.0);
        if (communityEvent)
            return new Plan(DailyRoutine.Activity.SOCIAL, 8, 14, false, 0.62);
        if (minute < 360 || minute >= 1200)
            return new Plan(DailyRoutine.Activity.REST, 0, 0, true, 0.0);

        String profile = profileId == null ? "" : profileId;
        if ("traveler".equals(profile)) {
            int direction = minute < 840 ? 1 : -1;
            return new Plan(DailyRoutine.Activity.TRAVEL, direction * 48, -28, false, 0.72);
        }
        return switch (profile) {
            case "local_brief" -> minute < 720
                    ? new Plan(DailyRoutine.Activity.WORK, 22, -22, false, 0.60)
                    : minute < 960
                    ? new Plan(DailyRoutine.Activity.REST, -14, -24, false, 0.58)
                    : new Plan(DailyRoutine.Activity.SOCIAL, 8, 14, false, 0.60);
            case "local_curious" -> minute < 540
                    ? new Plan(DailyRoutine.Activity.TRAVEL, 36, -32, false, 0.68)
                    : minute < 840
                    ? new Plan(DailyRoutine.Activity.SOCIAL, 8, 14, false, 0.64)
                    : new Plan(DailyRoutine.Activity.SHOPPING, -24, 18, false, 0.60);
            case "local_cautious" -> minute < 720
                    ? new Plan(DailyRoutine.Activity.WORK, -26, -18, false, 0.58)
                    : minute < 900
                    ? new Plan(DailyRoutine.Activity.SHOPPING, -24, 18, false, 0.58)
                    : new Plan(DailyRoutine.Activity.SOCIAL, 8, 14, false, 0.58);
            default -> minute < 660
                    ? new Plan(DailyRoutine.Activity.WORK, 26, -18, false, 0.62)
                    : minute < 900
                    ? new Plan(DailyRoutine.Activity.SOCIAL, 8, 14, false, 0.62)
                    : new Plan(DailyRoutine.Activity.SHOPPING, -24, 18, false, 0.62);
        };
    }
}
