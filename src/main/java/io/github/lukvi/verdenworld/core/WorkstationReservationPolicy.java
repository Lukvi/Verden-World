package io.github.lukvi.verdenworld.core;

import java.util.Objects;
import java.util.UUID;

/** Política determinística de reserva temporária de posições de oficina. */
public final class WorkstationReservationPolicy {
    public record Reservation(UUID owner, long expiresAt) {
        public Reservation {
            Objects.requireNonNull(owner, "owner");
        }
    }

    private WorkstationReservationPolicy() { }

    public static boolean isExpired(Reservation reservation, long now) {
        return reservation != null && now >= reservation.expiresAt();
    }

    public static boolean isAvailable(Reservation reservation, UUID owner, long now) {
        Objects.requireNonNull(owner, "owner");
        return reservation == null || isExpired(reservation, now) || owner.equals(reservation.owner());
    }

    public static Reservation reserve(UUID owner, long now, long duration) {
        Objects.requireNonNull(owner, "owner");
        if (duration <= 0) throw new IllegalArgumentException("Duração da reserva deve ser positiva");
        long expiry = now > Long.MAX_VALUE - duration ? Long.MAX_VALUE : now + duration;
        return new Reservation(owner, expiry);
    }
}
