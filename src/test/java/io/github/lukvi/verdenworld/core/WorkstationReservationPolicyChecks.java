package io.github.lukvi.verdenworld.core;

import java.util.UUID;

/** Verifica exclusividade, renovação pelo proprietário e expiração de reservas de oficina. */
public final class WorkstationReservationPolicyChecks {
    public static void main(String[] args) {
        UUID amalia = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID tomas = UUID.fromString("00000000-0000-0000-0000-000000000002");
        WorkstationReservationPolicy.Reservation reservation =
                WorkstationReservationPolicy.reserve(amalia, 100L, 240L);

        check(reservation.expiresAt() == 340L, "reserva deve respeitar a duração");
        check(WorkstationReservationPolicy.isAvailable(reservation, amalia, 120L),
                "o proprietário deve poder renovar sua reserva");
        check(!WorkstationReservationPolicy.isAvailable(reservation, tomas, 120L),
                "outro residente não pode tomar uma estação reservada");
        check(!WorkstationReservationPolicy.isExpired(reservation, 339L),
                "reserva permanece válida até o instante de expiração");
        check(WorkstationReservationPolicy.isExpired(reservation, 340L),
                "reserva expira no limite definido");
        check(WorkstationReservationPolicy.isAvailable(reservation, tomas, 340L),
                "estação deve ficar livre após a expiração");

        WorkstationReservationPolicy.Reservation nearLimit =
                WorkstationReservationPolicy.reserve(amalia, Long.MAX_VALUE - 5L, 20L);
        check(nearLimit.expiresAt() == Long.MAX_VALUE,
                "cálculo de expiração deve saturar sem overflow");
        expectFailure(() -> WorkstationReservationPolicy.reserve(amalia, 0L, 0L));
        System.out.println("WorkstationReservationPolicyChecks: exclusividade, renovação e expiração OK.");
    }

    private static void expectFailure(Runnable action) {
        try { action.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("duração inválida foi aceita");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
