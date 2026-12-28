package io.github.lukvi.verdenworld.core;

/** Vento comum a folhas, sementes e névoa: muda de direção devagar, com rajadas. */
public final class WindPolicy {
    private WindPolicy() { }

    public static double windX(long time) {
        return Math.cos(time / 1700.0) * strength(time);
    }

    public static double windZ(long time) {
        return Math.sin(time / 1700.0) * strength(time);
    }

    /** Blocos por tick: brisa constante com rajadas ocasionais. */
    public static double strength(long time) {
        double gust = Math.max(0, Math.sin(time / 130.0) * Math.sin(time / 47.0));
        return 0.025 + gust * 0.07;
    }

    /** Névoa rasteira entre o fim da madrugada e o começo da manhã. */
    public static boolean dawn(long timeOfDay) {
        long time = Math.floorMod(timeOfDay, 24000L);
        return time >= 22500L || time < 1800L;
    }

    public static boolean day(long timeOfDay) {
        return Math.floorMod(timeOfDay, 24000L) < 12000L;
    }
}
