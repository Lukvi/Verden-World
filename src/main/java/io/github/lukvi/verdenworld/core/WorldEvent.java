package io.github.lukvi.verdenworld.core;

import java.util.Locale;
import java.util.Objects;

/** Ocorrência datada; eventos automáticos são adaptações de gameplay, nunca fatos canônicos implícitos. */
public record WorldEvent(String id, String title, String description, String regionId,
        Category category, Origin origin, String sourceReference, long startDay, int durationDays) {
    public enum Category { COMMUNITY, TRADE, TRAVEL, DISCOVERY, WORLD_NOTICE, WEATHER }
    public enum Origin { CANON_REFERENCE, GAMEPLAY_ADAPTATION }
    public enum Phase { UPCOMING, ACTIVE, FINISHED }

    public WorldEvent {
        if (id == null || !id.matches("[a-z0-9]+(?:_[a-z0-9]+)*"))
            throw new IllegalArgumentException("ID deve usar snake_case minúsculo");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Título obrigatório");
        if (description == null || description.isBlank()) throw new IllegalArgumentException("Descrição obrigatória");
        if (regionId == null || regionId.isBlank()) throw new IllegalArgumentException("Região obrigatória");
        regionId = regionId.trim().toLowerCase(Locale.ROOT);
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(origin, "origin");
        if (origin == Origin.CANON_REFERENCE && (sourceReference == null || sourceReference.isBlank()))
            throw new IllegalArgumentException("Evento canônico exige referência verificável");
        if (startDay < 1 || durationDays < 1) throw new IllegalArgumentException("Data e duração devem ser positivas");
        Math.addExact(startDay, durationDays);
        sourceReference = sourceReference == null ? "" : sourceReference;
    }
    public long endDayExclusive() { return startDay + durationDays; }
    public boolean includesDay(long day) { return day >= startDay && day < endDayExclusive(); }

    /** Notícias ficam visíveis após o início e a chegada, inclusive como registro histórico. */
    public boolean isNewsVisibleOn(long currentDay, long arrivalDay) {
        return currentDay >= startDay && currentDay >= arrivalDay;
    }

    public Phase phaseOn(long day) {
        if (day < startDay) return Phase.UPCOMING;
        if (day < endDayExclusive()) return Phase.ACTIVE;
        return Phase.FINISHED;
    }
}
