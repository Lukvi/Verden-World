package io.github.lukvi.verdenworld.core;

/** A "Noite das lanternas" do calendário comunitário, nas capitais. */
public final class LanternFestival {
    private LanternFestival() { }

    /** Verdadeiro durante o horário do evento, no dia em que ele cai naquela localidade. */
    public static boolean active(String locationId, long timeOfDay) {
        if (timeOfDay < 0) return false;
        CommunityEventCalendar.Event event = CommunityEventCalendar.forDay(locationId, timeOfDay / 24000L);
        return event.id().equals("lantern_evening") && event.activeAt(timeOfDay % 24000L);
    }
}
