package io.github.lukvi.verdenworld.core;

/** Verifica a expiração rápida de buscas sem destino e a preservação do cache positivo. */
public final class RoutineCachePolicyChecks {
    public static void main(String[] args) {
        check(RoutineCachePolicy.cacheDuration(600L, true) == 600L,
                "resultados positivos devem preservar o TTL completo");
        check(RoutineCachePolicy.cacheDuration(600L, false) == 99L,
                "buscas negativas de cama devem expirar em até 99 ticks");
        check(RoutineCachePolicy.cacheDuration(200L, false) == 99L,
                "buscas negativas de oficina devem expirar em até 99 ticks");
        check(RoutineCachePolicy.NEGATIVE_CACHE_TTL < 100L,
                "cache negativo deve expirar antes da próxima atualização de rotina (100 ticks)");
        check(RoutineCachePolicy.cacheDuration(100L, false) == 99L,
                "TTL de 100 ticks deve ser limitado para reavaliar na próxima rotina");
        check(RoutineCachePolicy.cacheDuration(20L, false) == 20L,
                "TTL negativo menor deve ser preservado");
        check(RoutineCachePolicy.cacheDuration(0L, false) == 0L,
                "TTL zero deve continuar imediato");
        expectFailure(() -> RoutineCachePolicy.cacheDuration(-1L, true));
        System.out.println("RoutineCachePolicyChecks: cache positivo e reavaliação negativa OK.");
    }

    private static void expectFailure(Runnable action) {
        try { action.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("TTL negativo foi aceito");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
