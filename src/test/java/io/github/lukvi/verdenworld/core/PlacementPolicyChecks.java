package io.github.lukvi.verdenworld.core;

public final class PlacementPolicyChecks {
    public static void main(String[] args) {
        check(PlacementPolicy.movable("local_warm") && PlacementPolicy.movable("traveler"), "povo sai do lugar");
        check(!PlacementPolicy.movable("guard_flerin") && !PlacementPolicy.movable("amalia"), "quem tem posto fica");
        check(PlacementPolicy.onRoof(70, 64, true), "telhado");
        check(!PlacementPolicy.onRoof(70, 64, false), "andar de cima é casa");
        check(!PlacementPolicy.onRoof(66, 64, true), "calçada");
        int[][] exits = PlacementPolicy.exits(50, 3, 58, 66, 4);
        check(exits[0][0] == 62 && exits[0][1] == 3, "sai pelo lado mais perto");
        for (int[] exit : exits)
            check(Math.abs(exit[0]) > 58 || Math.abs(exit[1]) > 66, "fora do castelo");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
