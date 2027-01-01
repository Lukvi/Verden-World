package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.StampPolicy;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.nio.file.Path;
import java.util.HashSet;

/** Todo carimbo tem onde ser ganho, e os prêmios cabem na caderneta. */
public final class StampChecks {
    public static void main(String[] args) throws Exception {
        VerdenTerrain t = VerdenTerrain.loadFromDir(Path.of(args[0]));
        var served = new HashSet<String>();
        for (var spec : CityStructures.specs()) {
            var at = t.byId.get(spec.id());
            if (at != null && at.isSettlement() && ShopSpots.of(t, spec.id()).stream()
                    .anyMatch(s -> s.use().name().equals("TAVERN") || s.use().name().equals("INN")))
                served.add(spec.id());
        }
        check(served.equals(new HashSet<>(StampPolicy.TOWNS)), "lugares da caderneta: planta diz " + served);
        int last = 0;
        for (var prize : StampPolicy.PRIZES) {
            check(prize.stamps() > last && prize.stamps() <= StampPolicy.TOWNS.size(), "prêmio fora de ordem");
            last = prize.stamps();
        }
        check(StampPolicy.prizeAt(3) != null && StampPolicy.prizeAt(4) == null && StampPolicy.next(last) == null, "prêmios");
        System.out.println("StampChecks: ok, " + served.size() + " lugares");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
