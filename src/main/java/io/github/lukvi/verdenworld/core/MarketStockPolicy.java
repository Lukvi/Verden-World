package io.github.lukvi.verdenworld.core;

/** Limites seguros para o estoque regional persistente, sem overflow aritmético. */
public final class MarketStockPolicy {
    public static final int MAX_STOCK = 100_000;
    public static final int MAX_ENTRIES = 4_096;
    public static final int RETAINED_DAYS = 3;

    private MarketStockPolicy() { }

    public static int initial(int value) {
        return clamp(value);
    }

    public static int adjust(int current, int delta) {
        return clamp((long) current + delta);
    }

    /** Rejeita chaves malformadas e valores que não pertencem ao formato persistido. */
    public static boolean isValidSavedEntry(String key, int stock) {
        if (key == null || key.isBlank() || key.length() > 192 || stock < 0 || stock > MAX_STOCK)
            return false;
        int first = key.indexOf('|');
        int second = first < 0 ? -1 : key.indexOf('|', first + 1);
        int last = key.lastIndexOf('|');
        if (first <= 0 || second <= first + 1 || second != last || last == key.length() - 1)
            return false;
        try {
            return Long.parseLong(key.substring(last + 1)) >= 0L;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    /** Remove somente entradas cuja data seja anterior à janela de retenção. */
    public static boolean shouldPruneEntry(String key, long currentDay, int retainedDays) {
        if (key == null || retainedDays < 0) return true;
        int separator = key.lastIndexOf('|');
        if (separator < 0 || separator == key.length() - 1) return true;
        try {
            long savedDay = Long.parseLong(key.substring(separator + 1));
            long oldestDay = Math.max(0L, currentDay - retainedDays);
            return savedDay < oldestDay;
        } catch (NumberFormatException ignored) {
            return true;
        }
    }

    private static int clamp(long value) {
        return (int) Math.max(0L, Math.min(MAX_STOCK, value));
    }
}
