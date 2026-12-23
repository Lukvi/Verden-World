package io.github.lukvi.verdenworld.core;

/** Verifica variedade, limites de horário e precedência dos fatores ambientais. */
public final class AmbientRoutinePlannerChecks {
    public static void main(String[] args) {
        expect("local_warm", 359, false, false, DailyRoutine.Activity.REST, true);
        expect("local_warm", 360, false, false, DailyRoutine.Activity.WORK, false);
        expect("local_warm", 660, false, false, DailyRoutine.Activity.SOCIAL, false);
        expect("local_warm", 900, false, false, DailyRoutine.Activity.SHOPPING, false);
        expect("local_warm", 1200, false, false, DailyRoutine.Activity.REST, true);
        expect("local_brief", 720, false, false, DailyRoutine.Activity.REST, false);
        expect("local_curious", 539, false, false, DailyRoutine.Activity.TRAVEL, false);
        expect("local_curious", 540, false, false, DailyRoutine.Activity.SOCIAL, false);
        expect("local_cautious", 720, false, false, DailyRoutine.Activity.SHOPPING, false);
        expect("traveler", 600, false, false, DailyRoutine.Activity.TRAVEL, false);
        expect("traveler", 900, false, false, DailyRoutine.Activity.TRAVEL, false);
        expect("local_curious", 600, true, true, DailyRoutine.Activity.REST, true);
        expect("local_curious", 600, false, true, DailyRoutine.Activity.SOCIAL, false);
        var morning = AmbientRoutinePlanner.plan("traveler", 600, false, false);
        var afternoon = AmbientRoutinePlanner.plan("traveler", 900, false, false);
        check(morning.offsetX() == 48 && afternoon.offsetX() == -48,
                "viajante deve inverter o sentido de deslocamento após o meio do dia");
        check(AmbientRoutinePlanner.plan(null, -1, false, false).activity() == DailyRoutine.Activity.REST,
                "horários negativos devem normalizar para o fim do dia");
        System.out.println("AmbientRoutinePlannerChecks: perfis, horários e clima OK.");
    }

    private static void expect(String profile, int minute, boolean weather, boolean event,
                               DailyRoutine.Activity activity, boolean remainInPlace) {
        var plan = AmbientRoutinePlanner.plan(profile, minute, weather, event);
        check(plan.activity() == activity, "atividade incorreta para " + profile + " em " + minute);
        check(plan.remainInPlace() == remainInPlace,
                "comportamento de deslocamento incorreto para " + profile + " em " + minute);
        check(plan.movementSpeed() >= 0.0 && plan.movementSpeed() <= 1.0,
                "velocidade fora do intervalo seguro");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
