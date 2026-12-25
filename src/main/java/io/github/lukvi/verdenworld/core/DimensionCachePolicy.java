package io.github.lukvi.verdenworld.core;

import java.util.Objects;

/** Evita reutilizar caches de entidades entre dimensões diferentes. */
public final class DimensionCachePolicy {
    private DimensionCachePolicy() { }

    public static boolean matches(String cachedDimension, String currentDimension) {
        return cachedDimension != null && currentDimension != null
                && Objects.equals(cachedDimension, currentDimension);
    }
}
