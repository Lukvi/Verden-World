package io.github.lukvi.verdenworld.core;

/**
 * Limita a frequência de buscas físicas por oficinas sem impedir que
 * moradores encontrem estações construídas posteriormente.
 */
public final class WorkshopSearchPolicy {
    private WorkshopSearchPolicy() { }

    public static boolean shouldSearch(long worldTick, long lastFailedSearchTick, long retryTicks) {
        if (retryTicks <= 0L) return false;
        if (lastFailedSearchTick == Long.MIN_VALUE || worldTick < lastFailedSearchTick) return true;
        if (lastFailedSearchTick > Long.MAX_VALUE - retryTicks) return false;
        return worldTick >= lastFailedSearchTick + retryTicks;
    }
}
