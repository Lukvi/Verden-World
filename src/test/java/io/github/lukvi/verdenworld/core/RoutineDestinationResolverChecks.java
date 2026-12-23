package io.github.lukvi.verdenworld.core;

import java.util.List;

public final class RoutineDestinationResolverChecks {
    public static void main(String[] args) {
        var near = new RoutineDestinationResolver.Position(2, 64, 1);
        var far = new RoutineDestinationResolver.Position(9, 64, 9);
        var result = RoutineDestinationResolver.nearest(0, 64, 0, List.of(far, near));
        require(near.equals(result), "must choose the nearest bed/work approach");

        var tieLeft = new RoutineDestinationResolver.Position(-1, 64, 0);
        var tieRight = new RoutineDestinationResolver.Position(1, 64, 0);
        result = RoutineDestinationResolver.nearest(0, 64, 0, List.of(tieRight, tieLeft));
        require(tieLeft.equals(result), "ties must resolve deterministically");

        require(RoutineDestinationResolver.nearest(0, 0, 0, List.of()) == null,
                "empty candidate list must return null");
        require(RoutineDestinationResolver.nearest(Integer.MIN_VALUE, 0, 0,
                List.of(new RoutineDestinationResolver.Position(Integer.MAX_VALUE, 0, 0))) != null,
                "distance arithmetic must not overflow");
        System.out.println("RoutineDestinationResolverChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
