package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Immutable deterministic timeline. Persistence and world generation belong to outer layers. */
public final class WorldEventCalendar {
    private static final Comparator<WorldEvent> ORDER = Comparator.comparingLong(WorldEvent::startDay)
            .thenComparing(WorldEvent::regionId).thenComparing(WorldEvent::id);
    private static final WorldEventCalendar EMPTY = new WorldEventCalendar(List.of());
    private final List<WorldEvent> events;

    private WorldEventCalendar(List<WorldEvent> source) {
        List<WorldEvent> sorted = new ArrayList<>(source);
        sorted.sort(ORDER);
        Set<String> ids = new HashSet<>();
        for (WorldEvent event : sorted) {
            Objects.requireNonNull(event, "event");
            if (!ids.add(event.id())) throw new IllegalArgumentException("ID duplicado: " + event.id());
        }
        events = List.copyOf(sorted);
    }

    public static WorldEventCalendar empty() { return EMPTY; }
    public static WorldEventCalendar of(List<WorldEvent> events) {
        Objects.requireNonNull(events, "events");
        return events.isEmpty() ? EMPTY : new WorldEventCalendar(events);
    }
    public List<WorldEvent> events() { return events; }

    public WorldEventCalendar adding(WorldEvent event) {
        Objects.requireNonNull(event, "event");
        if (events.stream().anyMatch(existing -> existing.id().equals(event.id())))
            throw new IllegalArgumentException("ID duplicado: " + event.id());
        List<WorldEvent> next = new ArrayList<>(events);
        next.add(event);
        return new WorldEventCalendar(next);
    }

    public List<WorldEvent> activeOn(long day, String regionId) {
        return events.stream().filter(event -> event.includesDay(day))
                .filter(event -> regionId == null || regionId.isBlank() || event.regionId().equals(regionId))
                .toList();
    }

    /** Includes active and future events, but excludes occurrences already finished. */
    public List<WorldEvent> upcomingFrom(long day, String regionId, int limit) {
        if (limit < 0) throw new IllegalArgumentException("Limite não pode ser negativo");
        if (limit == 0) return List.of();
        return events.stream().filter(event -> event.endDayExclusive() > day)
                .filter(event -> regionId == null || regionId.isBlank() || event.regionId().equals(regionId))
                .limit(limit).toList();
    }

    public WorldEvent byId(String id) {
        return events.stream().filter(event -> event.id().equals(id)).findFirst().orElse(null);
    }
}
