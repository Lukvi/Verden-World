package io.github.lukvi.verdenworld.core;

public final class VerdenCalendarChecks {
    public static void main(String[] args) {
        VerdenCalendar.Date first = VerdenCalendar.atWorldTicks(0L);
        require(first.dayOfWorld() == 1L && first.monthNumber() == 1L
                && first.dayOfMonth() == 1, "calendário deve começar no primeiro dia do primeiro mês");

        VerdenCalendar.Date lastDay = VerdenCalendar.atWorldTicks(27L * VerdenCalendar.TICKS_PER_DAY);
        require(lastDay.monthNumber() == 1L && lastDay.dayOfMonth() == 28,
                "mês deve conter exatamente 28 dias");

        VerdenCalendar.Date nextMonth = VerdenCalendar.atWorldTicks(28L * VerdenCalendar.TICKS_PER_DAY);
        require(nextMonth.dayOfWorld() == 29L && nextMonth.monthNumber() == 2L
                && nextMonth.dayOfMonth() == 1, "virada do mês deve preservar o dia global");

        VerdenCalendar.Date negative = VerdenCalendar.atWorldTicks(-1L);
        require(negative.dayOfWorld() == 1L && negative.monthNumber() == 1L,
                "tempo negativo deve ser limitado ao início do calendário");

        require(VerdenCalendar.atDayTicks(0L).formatted().equals("06:00"),
                "tick zero deve corresponder a 06:00");
        require(VerdenCalendar.atDayTicks(1_000L).formatted().equals("07:00"),
                "mil ticks devem avançar uma hora");
        require(VerdenCalendar.atDayTicks(18_000L).formatted().equals("00:00"),
                "tick 18000 deve corresponder à meia-noite");
        require(VerdenCalendar.atDayTicks(23_999L).formatted().equals("05:59"),
                "último tick do dia deve corresponder a 05:59");

        System.out.println("VerdenCalendarChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
