package io.github.lukvi.verdenworld.core;

import java.util.List;

/** Hortas de Verden: cada cultura tem um clima de casa, onde cresce mais depressa e onde se acha a muda. */
public final class CropPolicy {
    public enum Climate {
        FRIO("terras frias"), MATA("matas"), CAMPO("campos"), QUENTE("terras quentes"), UMIDO("pântanos");

        public final String title;

        Climate(String title) { this.title = title; }
    }

    /** hunger/saturation valem para o item cru. */
    public record Crop(String id, String name, Climate home, int hunger, float saturation) { }

    public static final List<Crop> ALL = List.of(
            new Crop("nabo", "Nabo", Climate.FRIO, 3, 0.6f),
            new Crop("morango", "Morango", Climate.MATA, 2, 0.4f),
            new Crop("cebola", "Cebola", Climate.CAMPO, 2, 0.4f),
            new Crop("pimenta", "Pimenta", Climate.QUENTE, 1, 0.3f),
            new Crop("inhame", "Inhame", Climate.UMIDO, 3, 0.6f));

    /** Uma em cada tantas colheitas maduras sai gigante. */
    public static final int GIANT_ONE_IN = 24;
    public static final int GIANT_BONUS = 6;
    /** Uma em cada tantas moitas arrancadas esconde uma muda do clima do lugar. */
    public static final int FORAGE_ONE_IN = 12;

    private CropPolicy() { }

    public static Climate climate(int biomeClass, String biome) {
        if (biome != null && (biome.contains("frozen") || biome.contains("snowy") || biome.contains("ice"))) return Climate.FRIO;
        return switch (biomeClass) {
            case VerdenTerrain.SWAMP, VerdenTerrain.MANGROVE -> Climate.UMIDO;
            case VerdenTerrain.DESERT, VerdenTerrain.BADLANDS, VerdenTerrain.JUNGLE, VerdenTerrain.SPARSE_JUNGLE -> Climate.QUENTE;
            case VerdenTerrain.FOREST_BROTTUS, VerdenTerrain.FOREST_MORKE, VerdenTerrain.FOREST_GRON,
                    VerdenTerrain.FOREST_KARTOFFEL, VerdenTerrain.FOREST_VERLAAF -> Climate.MATA;
            case VerdenTerrain.TAIGA -> Climate.FRIO;
            default -> Climate.CAMPO;
        };
    }

    public static Crop of(Climate climate) {
        return ALL.stream().filter(c -> c.home() == climate).findFirst().orElseThrow();
    }

    /** Peso, em quilos, de uma colheita gigante. */
    public static double giantKilos(int roll) {
        return (40 + Math.floorMod(roll, 161)) / 10.0;
    }
}
