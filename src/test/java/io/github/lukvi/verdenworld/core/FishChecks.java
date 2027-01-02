package io.github.lukvi.verdenworld.core;

import java.util.Random;

public final class FishChecks {
    public static void main(String[] args) {
        check(FishPolicy.ALL.stream().map(FishPolicy.Fish::id).distinct().count() == FishPolicy.ALL.size(), "ids únicos");
        var random = new Random(7);
        for (var water : FishPolicy.Water.values()) {
            check(FishPolicy.of(water).stream().anyMatch(f -> f.when() == FishPolicy.When.SEMPRE), "sempre há peixe " + water);
            for (int i = 0; i < 400; i++) {
                boolean night = i % 2 == 0, rain = i % 3 == 0;
                var fish = FishPolicy.pick(water, night, rain, random);
                check(fish.water() == water && FishPolicy.bites(fish, night, rain), "água e hora certas");
                int cm = FishPolicy.size(fish, random);
                check(cm >= fish.minCm() && cm <= fish.maxCm(), "tamanho dentro da faixa");
            }
        }
        check(FishPolicy.water(VerdenTerrain.OCEAN, "minecraft:frozen_ocean", true, false) == FishPolicy.Water.GELO, "gelo");
        check(FishPolicy.water(VerdenTerrain.DESERT, "minecraft:desert", false, false) == FishPolicy.Water.DESERTO, "deserto");
        check(FishPolicy.water(VerdenTerrain.PLAINS, "minecraft:plains", false, true) == FishPolicy.Water.LAGO, "lago");
        check(FishPolicy.prizeAt(FishPolicy.ALL.size()) != null, "prêmio final");
        System.out.println("FishChecks: ok");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
