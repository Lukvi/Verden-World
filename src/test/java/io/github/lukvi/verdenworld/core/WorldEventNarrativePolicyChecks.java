package io.github.lukvi.verdenworld.core;

import java.util.HashSet;
import java.util.Set;

/** Verifica diversidade e limites das narrativas de acontecimentos regionais. */
public final class WorldEventNarrativePolicyChecks {
    public static void main(String[] args) {
        for (WorldEvent.Category category : new WorldEvent.Category[] {
                WorldEvent.Category.COMMUNITY,
                WorldEvent.Category.TRADE,
                WorldEvent.Category.TRAVEL,
                WorldEvent.Category.DISCOVERY,
                WorldEvent.Category.WORLD_NOTICE
        }) {
            Set<String> titles = new HashSet<>();
            for (int variant = 0; variant < 3; variant++) {
                WorldEventNarrativePolicy.Narrative narrative =
                        WorldEventNarrativePolicy.variant(category, variant);
                require(!narrative.title().isBlank(), "título vazio: " + category);
                require(!narrative.description().isBlank(), "descrição vazia: " + category);
                require(titles.add(narrative.title()), "variação repetida: " + category);
            }
        }

        boolean negativeRejected = false;
        try {
            WorldEventNarrativePolicy.variant(WorldEvent.Category.COMMUNITY, -1);
        } catch (IllegalArgumentException expected) {
            negativeRejected = true;
        }
        require(negativeRejected, "índice negativo precisa ser rejeitado");

        boolean overflowRejected = false;
        try {
            WorldEventNarrativePolicy.variant(WorldEvent.Category.TRADE, 3);
        } catch (IllegalArgumentException expected) {
            overflowRejected = true;
        }
        require(overflowRejected, "índice acima do catálogo precisa ser rejeitado");

        boolean weatherRejected = false;
        try {
            WorldEventNarrativePolicy.variant(WorldEvent.Category.WEATHER, 0);
        } catch (IllegalArgumentException expected) {
            weatherRejected = true;
        }
        require(weatherRejected, "eventos climáticos não devem ser gerados sem dados climáticos");

        System.out.println("WorldEventNarrativePolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
