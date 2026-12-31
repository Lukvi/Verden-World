package io.github.lukvi.verdenworld.core;

public final class LanternFestivalChecks {
    public static void main(String[] args) {
        int nights = 0;
        for (long day = 0; day < 7; day++) {
            if (LanternFestival.active("jord", day * 24000 + 17000)) nights++;
            if (LanternFestival.active("jord", day * 24000 + 6000)) throw new AssertionError("de dia");
        }
        if (nights != 1) throw new AssertionError("uma noite por semana: " + nights);
        System.out.println("LanternFestivalChecks: OK");
    }
}
