package io.github.lukvi.verdenworld.core;

import java.util.Comparator;

/** Ordenação estável das notícias regionais, priorizando acontecimentos recentes. */
public final class WorldNewsOrderingPolicy {
    private static final Comparator<WorldEvent> MOST_RECENT_FIRST =
            Comparator.comparingLong(WorldEvent::startDay).reversed()
                    .thenComparing(WorldEvent::id);

    private WorldNewsOrderingPolicy() { }

    public static Comparator<WorldEvent> mostRecentFirst() {
        return MOST_RECENT_FIRST;
    }
}
