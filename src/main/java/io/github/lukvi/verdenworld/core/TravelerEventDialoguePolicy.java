package io.github.lukvi.verdenworld.core;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Falas contextuais para viajantes sobre acontecimentos rodoviários ativos.
 * É uma adaptação de gameplay, não informação canônica sobre rotas.
 */
public final class TravelerEventDialoguePolicy {
    private TravelerEventDialoguePolicy() { }

    public static String travelHint(List<WorldEvent> events, long day) {
        Objects.requireNonNull(events, "events");
        return events.stream()
                .filter(Objects::nonNull)
                .filter(event -> event.category() == WorldEvent.Category.TRAVEL)
                .filter(event -> event.includesDay(day))
                .max(Comparator.comparingLong(WorldEvent::startDay)
                        .thenComparing(WorldEvent::id))
                .map(event -> "Ouvi dizer que há movimentação nas estradas por causa de "
                        + event.title() + ".")
                .orElse(null);
    }
}
