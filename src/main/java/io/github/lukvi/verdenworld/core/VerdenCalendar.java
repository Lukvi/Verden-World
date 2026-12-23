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

    public record Date(long dayOfWorld, long monthNumber, int dayOfMonth) { }
}
