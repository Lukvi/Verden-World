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
        return plan(profileId, minuteOfDay, adverseWeather, communityEvent, 0);
    }

    /** Deriva variação individual determinística sem alterar a janela de descanso. */
    public static int scheduleOffsetMinutes(int identityHash) {
        return Math.floorMod(identityHash, 91) - 45;
    }

    public static Plan plan(String profileId, int minuteOfDay,
                            boolean adverseWeather, boolean communityEvent,
                            int scheduleOffsetMinutes) {
        int minute = Math.floorMod(minuteOfDay, DailyRoutine.MINUTES_PER_DAY);
        // Clima adverso e descanso noturno prevalecem sobre eventos sociais.
        // A agenda comunitária reúne moradores durante o período ativo do dia.
        if (adverseWeather || minute < 360 || minute >= 1200)
            return new Plan(DailyRoutine.Activity.REST, 0, 0, true, 0.0);
        if (communityEvent)
            return new Plan(DailyRoutine.Activity.SOCIAL, 8, 14, false, 0.62);

        // Apenas transições internas variam; o descanso das 20:00 às 06:00 é fixo.
        int activeMinute = Math.max(360, Math.min(1199, minute
                - Math.max(-45, Math.min(45, scheduleOffsetMinutes))));
        String profile = profileId == null ? "" : profileId;
        if ("traveler".equals(profile)) {
            int direction = activeMinute < 840 ? 1 : -1;
            return new Plan(DailyRoutine.Activity.TRAVEL, direction * 48, -28, false, 0.72);
        }
        return switch (profile) {
            case "local_brief" -> activeMinute < 720
                    ? new Plan(DailyRoutine.Activity.WORK, 22, -22, false, 0.60)
                    : activeMinute < 960
                    ? new Plan(DailyRoutine.Activity.REST, -14, -24, false, 0.58)
                    : new Plan(DailyRoutine.Activity.SOCIAL, 8, 14, false, 0.60);
            case "local_curious" -> activeMinute < 540
                    ? new Plan(DailyRoutine.Activity.TRAVEL, 36, -32, false, 0.68)
                    : activeMinute < 840
                    ? new Plan(DailyRoutine.Activity.SOCIAL, 8, 14, false, 0.64)
                    : new Plan(DailyRoutine.Activity.SHOPPING, -24, 18, false, 0.60);
            case "local_cautious" -> activeMinute < 720
                    ? new Plan(DailyRoutine.Activity.WORK, -26, -18, false, 0.58)
                    : activeMinute < 900
                    ? new Plan(DailyRoutine.Activity.SHOPPING, -24, 18, false, 0.58)
                    : new Plan(DailyRoutine.Activity.SOCIAL, 8, 14, false, 0.58);
            default -> activeMinute < 660
                    ? new Plan(DailyRoutine.Activity.WORK, 26, -18, false, 0.62)
                    : activeMinute < 900
                    ? new Plan(DailyRoutine.Activity.SOCIAL, 8, 14, false, 0.62)
                    : new Plan(DailyRoutine.Activity.SHOPPING, -24, 18, false, 0.62);
        };
    }
}
