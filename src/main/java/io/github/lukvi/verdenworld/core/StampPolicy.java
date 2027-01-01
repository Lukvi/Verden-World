package io.github.lukvi.verdenworld.core;

import java.util.List;

/** Caderneta do Viajante: uma marca por cidade ou vila em cuja taverna ou estalagem se esteve. */
public final class StampPolicy {
    /** Lugares com taverna ou estalagem atendida; a verificação confere com a planta das cidades. */
    public static final List<String> TOWNS = List.of(
            "flerin", "jord", "nagdaar", "veroogh", "geerd", "hyjnottir", "hejury", "okse", "verfaeg", "hjam", "rodi",
            "villaes", "montainezz", "porto_jord", "suttbahr", "juttok", "oerr", "ost_sirener");

    public record Prize(int stamps, int monters, List<String> items, String name) { }

    public static final List<Prize> PRIZES = List.of(
            new Prize(3, 15, List.of("travelers_tea", "travelers_tea"), "Pé na estrada"),
            new Prize(6, 30, List.of("traveler_rope"), "Conhecido dos taverneiros"),
            new Prize(10, 50, List.of("campfire_kit", "trail_marker"), "Rodou o mapa"),
            new Prize(14, 100, List.of("travelers_tea", "travelers_tea", "travelers_tea"), "Quase em casa em todo lugar"),
            new Prize(TOWNS.size(), 250, List.of(), "Andarilho de Verden"));

    private StampPolicy() { }

    /** O prêmio ganho exatamente com esta quantidade de marcas, ou null. */
    public static Prize prizeAt(int stamps) {
        return PRIZES.stream().filter(p -> p.stamps() == stamps).findFirst().orElse(null);
    }

    public static Prize next(int stamps) {
        return PRIZES.stream().filter(p -> p.stamps() > stamps).findFirst().orElse(null);
    }

    /** Título mais alto já conquistado. */
    public static String title(int stamps) {
        String title = "Recém-chegado";
        for (Prize prize : PRIZES) if (stamps >= prize.stamps()) title = prize.name();
        return title;
    }
}
