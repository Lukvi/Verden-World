package io.github.lukvi.verdenworld.core;

import java.util.Map;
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

    /**
     * Descarta reservas antigas do mesmo residente ao trocar de estação.
     * keepKey nulo libera todas as estações daquele proprietário.
     */
    public static <K> int releaseOtherReservations(
            Map<K, Reservation> reservations, UUID owner, K keepKey) {
        Objects.requireNonNull(reservations, "reservations");
        Objects.requireNonNull(owner, "owner");
        int before = reservations.size();
        reservations.entrySet().removeIf(entry ->
                owner.equals(entry.getValue().owner()) && !Objects.equals(entry.getKey(), keepKey));
        return before - reservations.size();
    }

    /**
     * Troca a reserva de forma atômica: se a nova estação estiver ocupada por
     * outro morador, a reserva anterior do solicitante permanece intacta.
     */
    public static <K> boolean tryReserve(Map<K, Reservation> reservations, K key,
                                         UUID owner, long now, long duration) {
        Objects.requireNonNull(reservations, "reservations");
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(owner, "owner");
        Reservation current = reservations.get(key);
        if (!isAvailable(current, owner, now)) return false;
        releaseOtherReservations(reservations, owner, key);
        reservations.put(key, reserve(owner, now, duration));
        return true;
    }

    public static Reservation reserve(UUID owner, long now, long duration) {
        Objects.requireNonNull(owner, "owner");
        if (duration <= 0) throw new IllegalArgumentException("Duração da reserva deve ser positiva");
        long expiry = now > Long.MAX_VALUE - duration ? Long.MAX_VALUE : now + duration;
        return new Reservation(owner, expiry);
    }
}
