package io.github.lukvi.verdenworld.core;

import io.github.lukvi.verdenworld.core.YongChiPolicy.Result;

public final class MentorPolicyChecks {
    public static void main(String[] args) {
        check(run(true, 0.0D) == Result.PASSED, "quem agacha só na água passa");
        check(run(false, 0.0D) == Result.WET, "quem não agacha se molha");
        check(run(true, 2.0D) == Result.MOVED, "quem anda falha");
        YongChiPolicy.Trial squat = new YongChiPolicy.Trial();
        Result result = Result.GOING;
        while (result == Result.GOING) result = squat.step(true, 0.0D);
        check(result == Result.CROUCHED, "agachado o tempo todo não vale");
        check(MarkPolicy.byId("vigor") == MarkPolicy.Mark.VIGOR && MarkPolicy.byId("x") == null, "marcas");
        System.out.println("MentorPolicyChecks: ok");
    }

    /** Agacha meio segundo depois de cada jorro, se {@code dodge}. */
    private static Result run(boolean dodge, double drift) {
        YongChiPolicy.Trial trial = new YongChiPolicy.Trial();
        Result result = Result.GOING;
        int since = 1000;
        while (result == Result.GOING) {
            since = YongChiPolicy.waveStarts(trial.tick() + 1) ? 0 : since + 1;
            result = trial.step(dodge && since >= 10 && since < 20, drift);
        }
        return result;
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
