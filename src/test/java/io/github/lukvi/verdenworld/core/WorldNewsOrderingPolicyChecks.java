package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

/** Verifica a prioridade das notícias mais recentes e o desempate determinístico. */
public final class WorldNewsOrderingPolicyChecks {
    public static void main(String[] args) {
        WorldEvent older = event("noticia_antiga", 8);
        WorldEvent newer = event("noticia_nova", 12);
        WorldEvent tieB = event("noticia_b", 12);
        WorldEvent tieA = event("noticia_a", 12);

        List<WorldEvent> ordered = new ArrayList<>(List.of(older, tieB, newer, tieA));
        ordered.sort(WorldNewsOrderingPolicy.mostRecentFirst());

        check(ordered.get(0).id().equals("noticia_a"),
                "mesmo dia usa ID como desempate estável");
        check(ordered.get(1).id().equals("noticia_b"),
                "desempate mantém ordem determinística");
        check(ordered.get(2).id().equals("noticia_antiga") == false,
                "notícias recentes aparecem antes das antigas");
        check(ordered.get(3).id().equals("noticia_antiga"),
                "notícia mais antiga fica por último");
        System.out.println("WorldNewsOrderingPolicyChecks: OK");
    }

    private static WorldEvent event(String id, long day) {
        return new WorldEvent(id, id, "Descrição de teste", "flerin",
                WorldEvent.Category.WORLD_NOTICE, WorldEvent.Origin.GAMEPLAY_ADAPTATION,
                "teste", day, 2);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
