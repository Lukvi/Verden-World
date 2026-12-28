package io.github.lukvi.verdenworld.core;

import java.util.List;

/** Boatos de balcão: sempre apontam para um lugar que existe no mapa. */
public final class RumorPolicy {
    private static final List<String> OPENINGS = List.of(
            "Um tropeiro jurou que", "Ouvi de um guarda que", "Uma velha da feira diz que",
            "Dois viajantes discutiam ontem que", "Não repita, mas contam que");
    private static final List<String> TALES = List.of(
            "há gente voltando de lá com a bolsa cheia", "luzes estranhas andam aparecendo por lá",
            "quem sabe procurar acha coisa antiga", "os mercadores pagam caro pelo que vem de lá",
            "nem todo mundo que vai volta para contar");

    private RumorPolicy() { }

    /** Direção em que fica (dx, dz); no Minecraft o norte é z negativo. */
    public static String direction(int dx, int dz) {
        String[] names = {"leste", "sudeste", "sul", "sudoeste", "oeste", "noroeste", "norte", "nordeste"};
        return names[Math.floorMod((int) Math.round(Math.atan2(dz, dx) / (Math.PI / 4)), 8)];
    }

    public static String rumor(String place, int dx, int dz, int seed) {
        int blocks = Math.max(50, (int) Math.round(Math.hypot(dx, dz) / 50.0) * 50);
        return OPENINGS.get(Math.floorMod(seed, OPENINGS.size())) + " em " + place + ", a uns " + blocks
                + " blocos para o " + direction(dx, dz) + ", " + TALES.get(Math.floorMod(seed / 7, TALES.size())) + ".";
    }
}
