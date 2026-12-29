package io.github.lukvi.verdenworld.core;

import java.util.List;

public final class SafeTownPolicyChecks {
    public static void main(String[] args) {
        Location town = new Location("t", "T", "vila", "r", 1000, 1000, 340, 200, "CANON", false);
        Location cave = new Location("c", "C", "caverna", "r", 0, 0, 340, 200, "CANON", false);
        require(SafeTownPolicy.inTown(List.of(town), 1000, 1200), "dentro da vila é seguro");
        require(!SafeTownPolicy.inTown(List.of(town), 1000, 1300), "fora da vila nasce monstro");
        require(!SafeTownPolicy.inTown(List.of(cave), 0, 0), "caverna não é cidade");
        System.out.println("SafeTownPolicyChecks: OK");
    }

    private static void require(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
