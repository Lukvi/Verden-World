package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Linha do tempo imutável, ordenada de forma determinística. */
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
    private static String normalizeRegion(String regionId) {
        return regionId == null ? "" : regionId.trim().toLowerCase(java.util.Locale.ROOT);
    }

    public List<WorldEvent> upcomingFrom(long day, String regionId, int limit) {
        if (limit < 0) throw new IllegalArgumentException("Limite negativo");
        if (limit == 0) return List.of();
        String region = normalizeRegion(regionId);
        return events.stream().filter(e -> e.endDayExclusive() > day)
                .filter(e -> region.isBlank() || e.regionId().equals(region))
                .limit(limit).toList();
    }
    public List<WorldEvent> activeOn(long day, String regionId) {
        String region = normalizeRegion(regionId);
        return events.stream().filter(e -> e.includesDay(day))
                .filter(e -> region.isBlank() || e.regionId().equals(region))
                .toList();
    }
}
