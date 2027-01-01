package io.github.lukvi.verdenworld.core;

import java.util.List;

/** Testes de fronteira e ordenação das agendas diárias dos habitantes. */
public final class DailyRoutineChecks {
    public static void main(String[] args) {
        var routine = new DailyRoutine(List.of(
                new DailyRoutine.Segment(600, 900, DailyRoutine.Activity.WORK, "workshop"),
                new DailyRoutine.Segment(0, 360, DailyRoutine.Activity.HOME, "home"),
                new DailyRoutine.Segment(360, 600, DailyRoutine.Activity.TRAVEL, "road"),
                new DailyRoutine.Segment(900, 1440, DailyRoutine.Activity.REST, "home")
        ));
        if (routine.segments().get(0).startMinute() != 0)
            throw new AssertionError("agenda não foi ordenada");
        expect(routine, 0, DailyRoutine.Activity.HOME, "home");
        expect(routine, 359, DailyRoutine.Activity.HOME, "home");
        expect(routine, 360, DailyRoutine.Activity.TRAVEL, "road");
        expect(routine, 599, DailyRoutine.Activity.TRAVEL, "road");
        expect(routine, 600, DailyRoutine.Activity.WORK, "workshop");
        expect(routine, 899, DailyRoutine.Activity.WORK, "workshop");
        expect(routine, 900, DailyRoutine.Activity.REST, "home");
        expect(routine, 1439, DailyRoutine.Activity.REST, "home");
        expect(routine, 1440, DailyRoutine.Activity.HOME, "home");
        expect(routine, -1, DailyRoutine.Activity.REST, "home");
        if (routine.segmentAt(1500) != routine.segmentAt(60))
            throw new AssertionError("consulta fora do intervalo diário não normaliza corretamente");

        // Tick 0 são 06:00, como no painel e no calendário; o meio-dia é o tick 6000.
        if (DailyRoutine.minuteOfDay(0L) != 360
                || DailyRoutine.minuteOfDay(6000L) != 720
                || DailyRoutine.minuteOfDay(12000L) != 1080
                || DailyRoutine.minuteOfDay(18000L) != 0
                || DailyRoutine.minuteOfDay(24000L) != 360
                || DailyRoutine.minuteOfDay(-1L) != 359
                || DailyRoutine.minuteOfDay(48000L + 6000L) != 720)
            throw new AssertionError("conversão do relógio Minecraft deve normalizar ciclos positivos e negativos");

        if (DailyRoutine.empty().segmentAt(600) != null)
            throw new AssertionError("agenda vazia deveria retornar null");

        boolean overlapRejected = false;
        try {
            new DailyRoutine(List.of(
                    new DailyRoutine.Segment(100, 300, DailyRoutine.Activity.WORK, "a"),
                    new DailyRoutine.Segment(299, 400, DailyRoutine.Activity.REST, "b")
            ));
        } catch (IllegalArgumentException expected) {
            overlapRejected = true;
        }
        if (!overlapRejected) throw new AssertionError("segmentos sobrepostos foram aceitos");

        boolean invalidRangeRejected = false;
        try {
            new DailyRoutine.Segment(0, 1441, DailyRoutine.Activity.REST, "home");
        } catch (IllegalArgumentException expected) {
            invalidRangeRejected = true;
        }
        if (!invalidRangeRejected) throw new AssertionError("fim após 24h foi aceito");

        System.out.println("DailyRoutineChecks: ordenação, limites, virada do dia e validação OK.");
    }

    private static void expect(DailyRoutine routine, int minute,
                               DailyRoutine.Activity activity, String destination) {
        var segment = routine.segmentAt(minute);
        if (segment == null || segment.activity() != activity
                || !destination.equals(segment.destinationId())) {
            throw new AssertionError("agenda incorreta no minuto " + minute + ": " + segment);
        }
    }
}
