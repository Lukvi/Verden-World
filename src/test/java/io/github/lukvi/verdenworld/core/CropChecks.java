package io.github.lukvi.verdenworld.core;

import java.nio.file.Files;
import java.nio.file.Path;

public final class CropChecks {
    public static void main(String[] args) {
        for (var climate : CropPolicy.Climate.values()) check(CropPolicy.of(climate).home() == climate, "cultura por clima");
        check(CropPolicy.climate(VerdenTerrain.PLAINS, "minecraft:plains") == CropPolicy.Climate.CAMPO, "campo");
        check(CropPolicy.climate(VerdenTerrain.DESERT, "minecraft:desert") == CropPolicy.Climate.QUENTE, "calor");
        check(CropPolicy.climate(VerdenTerrain.PLAINS, "minecraft:snowy_plains") == CropPolicy.Climate.FRIO, "neve");
        for (int roll = 0; roll < 500; roll++)
            check(CropPolicy.giantKilos(roll) >= 4 && CropPolicy.giantKilos(roll) <= 20, "peso");
        for (var crop : CropPolicy.ALL) {
            String assets = "src/main/resources/assets/verden_world/";
            for (String file : new String[] {"blockstates/" + crop.id() + "_plantado.json",
                    "models/item/" + crop.id() + ".json", "textures/item/" + crop.id() + ".png"})
                check(Files.exists(Path.of(assets + file)), "falta " + file);
            check(Files.exists(Path.of("src/main/resources/data/verden_world/loot_table/blocks/" + crop.id()
                    + "_plantado.json")), "falta saque de " + crop.id());
        }
        System.out.println("CropChecks: ok");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
