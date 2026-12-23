package io.github.lukvi.verdenworld.core.sim;

/** Calendário derivado do relógio do mundo. Meses são numerados: o mod não inventa nomes. */
public record GameCalendar(int daysPerMonth, int monthsPerYear, int firstYear) {
    public record Date(int day, int month, int year, int hour, int minute) {
        @Override public String toString() { return String.format("Dia %d do mês %d, ano %d — %02d:%02d", day, month, year, hour, minute); }
    }
    /** timeOfDay do Minecraft: 0 = 06:00; 24000 ticks = 1 dia (a data vira à meia-noite). */
    public Date at(long timeOfDay) {
        long t = Math.max(0, timeOfDay) + 6000;
        long days = t / 24000, rest = t % 24000;
        int perYear = daysPerMonth * monthsPerYear;
        int inYear = (int) (days % perYear);
        return new Date(inYear % daysPerMonth + 1, inYear / daysPerMonth + 1, (int) (days / perYear) + firstYear,
                (int) (rest / 1000), (int) (rest % 1000 * 60 / 1000));
    }
    /** Hora do dia (0..24, fracionária). */
    public static double hourOf(long timeOfDay) { return ((Math.max(0, timeOfDay) + 6000) % 24000) / 1000.0; }
}
