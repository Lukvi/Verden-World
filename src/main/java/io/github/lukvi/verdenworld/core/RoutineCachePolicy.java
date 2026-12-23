package io.github.lukvi.verdenworld.core;

/** Define durações distintas para resultados positivos e negativos de buscas de rotina. */
public final class RoutineCachePolicy {
    public static final long NEGATIVE_CACHE_TTL = 120L;

    private RoutineCachePolicy() { }

    /**
     * Resultados ausentes expiram rapidamente para perceber camas/oficinas
     * construídas ou chunks que se tornaram acessíveis durante o jogo.
     */
    public static long cacheDuration(long requestedTtl, boolean found) {
        if (requestedTtl < 0L) throw new IllegalArgumentException("TTL não pode ser negativo");
        return found ? requestedTtl : Math.min(requestedTtl, NEGATIVE_CACHE_TTL);
    }
}
