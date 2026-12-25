package io.github.lukvi.verdenworld.core;

/** Política temporal para alertas locais de patrulhas; não define leis ou hierarquias canônicas. */
public final class GuardAlertPolicy {
    private GuardAlertPolicy() { }

    public static boolean shouldAlert(long now, long lastAlert, long cooldownTicks) {
        if (cooldownTicks < 0) throw new IllegalArgumentException("Recarga negativa");
        return lastAlert == Long.MIN_VALUE || now < lastAlert || now - lastAlert >= cooldownTicks;
    }
}
