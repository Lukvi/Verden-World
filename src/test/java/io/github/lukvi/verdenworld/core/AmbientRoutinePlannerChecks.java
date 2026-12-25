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
        check(AmbientRoutinePlanner.scheduleOffsetMinutes(0) == -45
                        && AmbientRoutinePlanner.scheduleOffsetMinutes(90) == 45,
                "deslocamento individual deve ficar entre -45 e +45 minutos");
        check(AmbientRoutinePlanner.scheduleOffsetMinutes(13)
                        == AmbientRoutinePlanner.scheduleOffsetMinutes(13),
                "deslocamento individual deve ser determinístico");
        check(AmbientRoutinePlanner.plan("local_warm", 660, false, false, 45).activity()
                        == DailyRoutine.Activity.WORK,
                "deslocamento positivo deve atrasar uma transição");
        check(AmbientRoutinePlanner.plan("local_warm", 660, false, false, -45).activity()
                        == DailyRoutine.Activity.SOCIAL,
                "deslocamento negativo deve antecipar uma transição");
        check(AmbientRoutinePlanner.plan("local_warm", 359, false, false, -45).remainInPlace()
                        && AmbientRoutinePlanner.plan("local_warm", 1200, false, false, 45).remainInPlace(),
                "variação não pode alterar os limites da janela de descanso");
        String[] profiles = {"local", "local_warm", "local_brief", "local_curious",
                "local_cautious", "traveler", "unknown"};
        for (String profile : profiles) {
            for (int minute = 0; minute < DailyRoutine.MINUTES_PER_DAY; minute++) {
                var plan = AmbientRoutinePlanner.plan(profile, minute, false, false,
                        AmbientRoutinePlanner.scheduleOffsetMinutes(profile.hashCode()));
                check(plan.activity() != null, "atividade nula para " + profile + " em " + minute);
                check(Double.isFinite(plan.movementSpeed())
                                && plan.movementSpeed() >= 0.0 && plan.movementSpeed() <= 1.0,
                        "velocidade inválida para " + profile + " em " + minute);
                check(Math.abs(plan.offsetX()) <= 48 && Math.abs(plan.offsetZ()) <= 32,
                        "destino fora do raio de rotina para " + profile + " em " + minute);
                if (plan.remainInPlace())
                    check(plan.activity() == DailyRoutine.Activity.REST,
                            "apenas descanso pode manter o habitante parado");
            }
            for (int minute = 0; minute < DailyRoutine.MINUTES_PER_DAY; minute += 17) {
                var eventPlan = AmbientRoutinePlanner.plan(profile, minute, false, true,
                        AmbientRoutinePlanner.scheduleOffsetMinutes(profile.hashCode()));
                DailyRoutine.Activity expectedEventActivity = minute < 360 || minute >= 1200
                        ? DailyRoutine.Activity.REST : DailyRoutine.Activity.SOCIAL;
                check(eventPlan.activity() == expectedEventActivity,
                        "evento comunitário deve reunir moradores durante o período ativo e respeitar o descanso noturno");
                var weatherPlan = AmbientRoutinePlanner.plan(profile, minute, true, true,
                        AmbientRoutinePlanner.scheduleOffsetMinutes(profile.hashCode()));
                check(weatherPlan.activity() == DailyRoutine.Activity.REST
                                && weatherPlan.remainInPlace(),
                        "clima adverso deve ter precedência sobre evento");
            }
        }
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
