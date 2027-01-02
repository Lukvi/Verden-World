package io.github.lukvi.verdenworld.core;

import java.util.Arrays;
import java.util.List;
import java.util.random.RandomGenerator;

/** Caderno do Pescador: que peixes vivem em cada água, quando mordem e de que tamanho. */
public final class FishPolicy {
    public enum Water {
        MAR("Mar"), RIO("Rios"), LAGO("Lagos"), GELO("Águas geladas"), PANTANO("Pântanos"),
        DESERTO("Águas do deserto"), VERLAAF("Riachos de Verlaaf");

        public final String title;

        Water(String title) { this.title = title; }
    }

    public enum When {
        SEMPRE("a qualquer hora"), DIA("de dia"), NOITE("à noite"), CHUVA("na chuva");

        public final String hint;

        When(String hint) { this.hint = hint; }
    }

    /** weight: quanto maior, mais comum; os de peso 1 são lendários e viram troféu. */
    public record Fish(String id, String name, Water water, When when, int weight, int minCm, int maxCm) {
        public boolean legendary() { return weight == 1; }
    }

    public record Prize(int species, int monters, String title) { }

    public static final List<Fish> ALL = List.of(
            fish("sardinha", "Sardinha", Water.MAR, When.SEMPRE, 40, 9, 22),
            fish("robalo", "Robalo", Water.MAR, When.DIA, 20, 30, 90),
            fish("lula", "Lula-lanterna", Water.MAR, When.NOITE, 14, 15, 60),
            fish("rei_do_mar", "Agulhão Azul", Water.MAR, When.CHUVA, 1, 180, 340),
            fish("lambari", "Lambari", Water.RIO, When.SEMPRE, 40, 5, 14),
            fish("truta", "Truta-pintada", Water.RIO, When.DIA, 22, 20, 55),
            fish("enguia", "Enguia", Water.RIO, When.NOITE, 14, 40, 110),
            fish("dourado", "Dourado", Water.RIO, When.CHUVA, 10, 45, 100),
            fish("carpa", "Carpa", Water.LAGO, When.SEMPRE, 40, 25, 75),
            fish("perca", "Perca-listrada", Water.LAGO, When.DIA, 20, 15, 45),
            fish("velho_do_lago", "O Velho do Lago", Water.LAGO, When.NOITE, 1, 110, 190),
            fish("arenque", "Arenque", Water.GELO, When.SEMPRE, 40, 15, 35),
            fish("salmao_branco", "Salmão-branco", Water.GELO, When.DIA, 16, 50, 110),
            fish("fantasma_do_gelo", "Fantasma do Gelo", Water.GELO, When.NOITE, 1, 90, 160),
            fish("bagre", "Bagre-do-lodo", Water.PANTANO, When.SEMPRE, 40, 20, 70),
            fish("peixe_sapo", "Peixe-sapo", Water.PANTANO, When.CHUVA, 14, 12, 30),
            fish("boca_de_lama", "Boca-de-lama", Water.PANTANO, When.NOITE, 1, 130, 220),
            fish("barrigudinho", "Barrigudinho", Water.DESERTO, When.SEMPRE, 40, 3, 7),
            fish("cascudo", "Cascudo-do-canal", Water.DESERTO, When.DIA, 25, 12, 35),
            fish("peixe_de_areia", "Peixe-de-areia", Water.DESERTO, When.NOITE, 8, 20, 40),
            fish("violeta", "Violetinha", Water.VERLAAF, When.SEMPRE, 30, 6, 15),
            fish("lume", "Peixe-lume", Water.VERLAAF, When.NOITE, 6, 10, 28));

    public static final List<Prize> PRIZES = List.of(
            new Prize(3, 10, "Anzol molhado"), new Prize(8, 25, "Pescador de beira"),
            new Prize(14, 60, "Conhece as águas"), new Prize(ALL.size(), 200, "Mestre pescador de Verden"));

    private FishPolicy() { }

    private static Fish fish(String id, String name, Water water, When when, int weight, int min, int max) {
        return new Fish(id, name, water, when, weight, min, max);
    }

    /** A água de uma coluna, pela classe de bioma do mapa. */
    public static Water water(int biomeClass, String biome, boolean sea, boolean lake) {
        if (biome != null && (biome.contains("frozen") || biome.contains("snowy") || biome.contains("ice"))) return Water.GELO;
        if (sea) return Water.MAR;
        if (biomeClass == VerdenTerrain.SWAMP || biomeClass == VerdenTerrain.MANGROVE) return Water.PANTANO;
        if (biomeClass == VerdenTerrain.DESERT || biomeClass == VerdenTerrain.BADLANDS) return Water.DESERTO;
        if (biomeClass == VerdenTerrain.FOREST_VERLAAF) return Water.VERLAAF;
        return lake ? Water.LAGO : Water.RIO;
    }

    public static boolean bites(Fish fish, boolean night, boolean rain) {
        return switch (fish.when()) {
            case SEMPRE -> true;
            case DIA -> !night;
            case NOITE -> night;
            case CHUVA -> rain;
        };
    }

    public static Fish pick(Water water, boolean night, boolean rain, RandomGenerator random) {
        var here = ALL.stream().filter(f -> f.water() == water && bites(f, night, rain)).toList();
        int roll = random.nextInt(here.stream().mapToInt(Fish::weight).sum());
        for (Fish fish : here) if ((roll -= fish.weight()) < 0) return fish;
        throw new IllegalStateException();
    }

    /** Tamanhos do meio são os mais comuns. */
    public static int size(Fish fish, RandomGenerator random) {
        int span = fish.maxCm() - fish.minCm();
        return fish.minCm() + (random.nextInt(span + 1) + random.nextInt(span + 1)) / 2;
    }

    public static Fish byId(String id) {
        return ALL.stream().filter(f -> f.id().equals(id)).findFirst().orElse(null);
    }

    public static List<Fish> of(Water water) {
        return Arrays.asList(ALL.stream().filter(f -> f.water() == water).toArray(Fish[]::new));
    }

    public static Prize prizeAt(int species) {
        return PRIZES.stream().filter(p -> p.species() == species).findFirst().orElse(null);
    }

    public static Prize next(int species) {
        return PRIZES.stream().filter(p -> p.species() > species).findFirst().orElse(null);
    }
}
