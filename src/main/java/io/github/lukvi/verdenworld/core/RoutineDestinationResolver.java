package io.github.lukvi.verdenworld.core;

import java.util.Collection;
import java.util.Objects;

/** Seleciona deterministicamente o ponto de aproximação mais próximo de uma rotina. */
public final class RoutineDestinationResolver {
    public record Position(int x, int y, int z) { }
    private RoutineDestinationResolver() { }

    public static Position nearest(int originX, int originY, int originZ,
                                   Collection<Position> candidates) {
        Objects.requireNonNull(candidates, "candidates");
        Position best = null;
        long bestDistance = Long.MAX_VALUE;
        for (Position candidate : candidates) {
            Objects.requireNonNull(candidate, "candidate");
            long dx = (long) candidate.x() - originX;
            long dy = (long) candidate.y() - originY;
            long dz = (long) candidate.z() - originZ;
            long distance = saturatedSquare(dx);
            distance = saturatedAdd(distance, saturatedSquare(dy));
            distance = saturatedAdd(distance, saturatedSquare(dz));
            if (distance < bestDistance || (distance == bestDistance && precedes(candidate, best))) {
                best = candidate;
                bestDistance = distance;
            }
        }
        return best;
    }

    private static long saturatedSquare(long value) {
        if (value > 3_037_000_499L || value < -3_037_000_499L) return Long.MAX_VALUE;
        return value * value;
    }

    private static long saturatedAdd(long left, long right) {
        return Long.MAX_VALUE - left < right ? Long.MAX_VALUE : left + right;
    }

    private static boolean precedes(Position candidate, Position current) {
        if (current == null) return true;
        if (candidate.x() != current.x()) return candidate.x() < current.x();
        if (candidate.y() != current.y()) return candidate.y() < current.y();
        return candidate.z() < current.z();
    }
}
