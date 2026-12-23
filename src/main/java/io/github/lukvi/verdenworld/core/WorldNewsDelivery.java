package io.github.lukvi.verdenworld.core;

import java.util.Locale;
import java.util.Objects;

/** Registro persistente de uma notícia transportada entre regiões. */
public record WorldNewsDelivery(String eventId, String regionId, long arrivalDay, String carrier) {
    public WorldNewsDelivery {
        if (eventId == null || !eventId.matches("[a-z0-9]+(?:_[a-z0-9]+)*"))
            throw new IllegalArgumentException("ID de evento inválido");
        if (regionId == null || regionId.isBlank()) throw new IllegalArgumentException("Região obrigatória");
        regionId = regionId.trim().toLowerCase(Locale.ROOT);
        if (arrivalDay < 1) throw new IllegalArgumentException("Dia de chegada inválido");
        if (carrier == null || carrier.isBlank()) throw new IllegalArgumentException("Transportador obrigatório");
        carrier = carrier.trim();
        Objects.requireNonNull(carrier);
    }
}
