package io.github.lukvi.verdenworld.core;

/**
 * Calendário mecânico provisório de Verden.
 *
 * A duração de um mês (28 dias) é conhecida. Nomes dos meses e duração do ano
 * não são definidos aqui para não transformar lacunas do cânone em fatos.
 */
public final class VerdenCalendar {
    public static final long TICKS_PER_DAY = 24_000L;
    public static final int DAYS_PER_MONTH = 28;

    private VerdenCalendar() { }

    public static Date atWorldTicks(long worldTicks) {
        long safeTicks = Math.max(0L, worldTicks);
        long dayIndex = safeTicks / TICKS_PER_DAY;
        long monthIndex = dayIndex / DAYS_PER_MONTH;
        int dayOfMonth = (int) (dayIndex % DAYS_PER_MONTH) + 1;
        return new Date(dayIndex + 1, monthIndex + 1, dayOfMonth);
    }

    /**
     * Converte o horário diário do Minecraft para um relógio de 24 horas.
     * No Minecraft, o tick 0 corresponde às 06:00.
     */
    public static ClockTime atDayTicks(long dayTicks) {
        long ticks = Math.floorMod(dayTicks, TICKS_PER_DAY);
        int hour = (int) ((ticks / 1_000L + 6L) % 24L);
        int minute = (int) ((ticks % 1_000L) * 60L / 1_000L);
        return new ClockTime(hour, minute);
    }

    /** Minutos desde 00:00, no mesmo relógio usado pelas agendas dos habitantes. */
    public static int minuteOfDayAtDayTicks(long dayTicks) {
        ClockTime time = atDayTicks(dayTicks);
        return time.hour() * 60 + time.minute();
    }

    public record Date(long dayOfWorld, long monthNumber, int dayOfMonth) { }
    public record ClockTime(int hour, int minute) {
        public String formatted() {
            return String.format("%02d:%02d", hour, minute);
        }
    }
}
