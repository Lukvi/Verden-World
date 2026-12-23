package io.github.lukvi.verdenworld.core;

import java.util.HashSet;
import java.util.Set;

/** Protege a seleção determinística de destinos caminháveis para rotinas de NPCs. */
public final class WalkableTargetResolverChecks {
    public static void main(String[] args) {
        var exact = WalkableTargetResolver.nearest(10, 20, 4, (x, z) -> x == 10 && z == 20);
        check(exact != null && exact.x() == 10 && exact.z() == 20 && exact.distanceSquared() == 0,
                "deve preferir o destino original quando caminhável");

        var nearby = WalkableTargetResolver.nearest(0, 0, 3,
                (x, z) -> x == 2 && z == 0 || x == -1 && z == 0);
        check(nearby != null && nearby.x() == -1 && nearby.z() == 0,
                "deve escolher o ponto caminhável mais próximo");

        var bounded = WalkableTargetResolver.nearest(100, -100, 2,
                (x, z) -> x == 103 && z == -100);
        check(bounded == null, "não pode sair do raio configurado");

        check(WalkableTargetResolver.nearest(0, 0, 2, (x, z) -> false) == null,
                "deve retornar null quando não há destino seguro");

        Set<String> visited = new HashSet<>();
        var deterministic = WalkableTargetResolver.nearest(0, 0, 2, (x, z) -> {
            visited.add(x + ":" + z);
            return Math.abs(x) == 1 && z == 0;
        });
        check(deterministic != null && deterministic.x() == -1 && deterministic.z() == 0,
                "empates devem ser resolvidos de forma determinística");
        check(visited.size() <= 25, "busca deve permanecer limitada ao quadrado de raio 2");
        expectFailure(() -> WalkableTargetResolver.nearest(0, 0, 33, (x, z) -> true));
        System.out.println("WalkableTargetResolverChecks: distância, limites e determinismo OK.");
    }

    private static void expectFailure(Runnable action) {
        try { action.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("raio excessivo foi aceito");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
