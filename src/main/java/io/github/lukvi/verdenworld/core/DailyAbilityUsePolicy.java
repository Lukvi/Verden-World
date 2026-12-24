package io.github.lukvi.verdenworld.core;

/** Limite de ativações por dia de Verden, separado de recargas em ticks. */
public final class DailyAbilityUsePolicy {
    public record Usage(long day, int count) {
        public Usage {
            if (day < 1 || count < 1 || count > 10_000) {
                throw new IllegalArgumentException("Registro diário inválido");
            }
        }
    }

    public record Result(boolean allowed, Usage next) { }

    private DailyAbilityUsePolicy() { }

    public static boolean canUse(Usage current, long day, int dailyLimit) {
        if (day < 1 || dailyLimit < 1 || dailyLimit > 100) return false;
        if (current != null && current.day() > day) return false;
        int used = current != null && current.day() == day ? current.count() : 0;
        return used < dailyLimit;
    }

    public static Result consume(Usage current, long day, int dailyLimit) {
        if (!canUse(current, day, dailyLimit)) return new Result(false, current);
        int used = current != null && current.day() == day ? current.count() : 0;
        return new Result(true, new Usage(day, used + 1));
    }
}
