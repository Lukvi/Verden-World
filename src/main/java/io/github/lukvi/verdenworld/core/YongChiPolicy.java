package io.github.lukvi.verdenworld.core;

/** A provação de concentração do Mestre Yonjii e os números do golpe. Valores de gameplay. */
public final class YongChiPolicy {
    public static final int DURATION = 600, WINDOW = 30, COOLDOWN = 160;
    public static final float DAMAGE = 6.0F;
    public static final double MAX_DRIFT = 1.2D;
    /** Quando cada jorro de água vem. */
    private static final int[] WAVES = {90, 210, 320, 450, 540};
    /** Folga para agachar um pouco antes ou levantar um pouco depois. */
    private static final int GRACE = 20;

    public enum Result { GOING, PASSED, MOVED, WET, CROUCHED }

    /** Uma tentativa em andamento. */
    public static final class Trial {
        private int tick, crouched;
        private boolean dodged;

        public int tick() {
            return tick;
        }

        public Result step(boolean sneaking, double drift) {
            tick++;
            if (drift > MAX_DRIFT) return Result.MOVED;
            boolean near = false;
            for (int wave : WAVES) {
                if (tick == wave) dodged = false;
                if (tick >= wave && tick < wave + WINDOW && sneaking) dodged = true;
                if (tick == wave + WINDOW - 1 && !dodged) return Result.WET;
                near |= tick >= wave - GRACE && tick < wave + WINDOW + GRACE;
            }
            crouched = sneaking && !near ? crouched + 1 : 0;
            if (crouched > GRACE) return Result.CROUCHED;
            return tick >= DURATION ? Result.PASSED : Result.GOING;
        }
    }

    private YongChiPolicy() { }

    public static boolean waveStarts(int tick) {
        for (int wave : WAVES) if (tick == wave) return true;
        return false;
    }
}
