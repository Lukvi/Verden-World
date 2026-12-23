package io.github.lukvi.verdenworld.core;

import java.util.Objects;
import java.util.function.BiPredicate;

/** Seleciona o ponto caminhável mais próximo sem decidir regras de terreno. */
public final class WalkableTargetResolver {
    public record Offset(int x, int z, int distanceSquared) { }

    private WalkableTargetResolver() { }

    /**
     * Examina apenas uma área limitada e mantém desempate determinístico pela
     * ordem de varredura (X crescente, depois Z crescente).
     */
    public static Offset nearest(int targetX, int targetZ, int radius,
                                 BiPredicate<Integer, Integer> isWalkable) {
        if (radius < 0 || radius > 32) throw new IllegalArgumentException("Raio inválido: " + radius);
        Objects.requireNonNull(isWalkable, "isWalkable");
        Offset best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int distance = dx * dx + dz * dz;
                if (distance > bestDistance || distance > radius * radius) continue;
                int x = targetX + dx;
                int z = targetZ + dz;
                if (!isWalkable.test(x, z)) continue;
                best = new Offset(x, z, distance);
                bestDistance = distance;
            }
        }
        return best;
    }
}
