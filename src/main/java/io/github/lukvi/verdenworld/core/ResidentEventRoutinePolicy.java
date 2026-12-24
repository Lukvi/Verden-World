package io.github.lukvi.verdenworld.core;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/** Resolve a reação das rotinas de Flerin a acontecimentos ativos.
 * A escolha é adaptação de gameplay, não comportamento atribuído pelo cânone.
 */
public final class ResidentEventRoutinePolicy {
    private ResidentEventRoutinePolicy() { }

    public static String destination(List<WorldEvent> events, long day, boolean severeWeather) {
        Objects.requireNonNull(events, "events");
        if (severeWeather) return "home";
        return events.stream()
                .filter(Objects::nonNull)
                .filter(event -> event.includesDay(day))
                .filter(event -> event.category() == WorldEvent.Category.WEATHER
                        || event.category() == WorldEvent.Category.TRADE
                        || event.category() == WorldEvent.Category.COMMUNITY
                        || event.category() == WorldEvent.Category.TRAVEL
                        || event.category() == WorldEvent.Category.DISCOVERY)
                .max(Comparator.comparingLong(WorldEvent::startDay)
                        // No mesmo dia, clima adverso prevalece sobre atividades comunitárias.
                        .thenComparingInt(event -> event.category() == WorldEvent.Category.WEATHER ? 1 : 0)
                        .thenComparing(WorldEvent::id))
                .map(event -> event.category() == WorldEvent.Category.WEATHER ? "home" : "square")
                .orElse(null);
    }
}
