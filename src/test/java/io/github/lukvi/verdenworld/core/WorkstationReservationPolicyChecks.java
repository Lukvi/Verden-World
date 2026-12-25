package io.github.lukvi.verdenworld.core;

import java.util.HashMap;
import java.util.Map;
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

        Map<String, WorkstationReservationPolicy.Reservation> active = new HashMap<>();
        active.put("bakery", WorkstationReservationPolicy.reserve(amalia, 100L, 240L));
        active.put("forge", WorkstationReservationPolicy.reserve(amalia, 100L, 240L));
        active.put("tavern", WorkstationReservationPolicy.reserve(tomas, 100L, 240L));
        check(WorkstationReservationPolicy.releaseOtherReservations(active, amalia, "forge") == 1,
                "trocar de posto deve liberar somente a reserva anterior do mesmo morador");
        check(active.containsKey("forge") && !active.containsKey("bakery") && active.containsKey("tavern"),
                "a reserva atual e as reservas de outros moradores devem permanecer intactas");
        check(WorkstationReservationPolicy.releaseOtherReservations(active, amalia, null) == 1,
                "ausência de estação disponível deve liberar todas as reservas do morador");
        check(active.size() == 1 && active.containsKey("tavern"),
                "liberação total não pode afetar a reserva de outro morador");

        Map<String, WorkstationReservationPolicy.Reservation> contested = new HashMap<>();
        contested.put("bakery", WorkstationReservationPolicy.reserve(amalia, 100L, 240L));
        contested.put("forge", WorkstationReservationPolicy.reserve(tomas, 100L, 240L));
        check(!WorkstationReservationPolicy.tryReserve(contested, "forge", amalia, 120L, 240L),
                "morador não pode tomar estação reservada por outro");
        check(contested.containsKey("bakery") && contested.get("bakery").owner().equals(amalia),
                "falha ao trocar para estação ocupada deve preservar a reserva anterior");
        check(contested.get("forge").owner().equals(tomas),
                "tentativa recusada não pode alterar a reserva do proprietário atual");
        check(WorkstationReservationPolicy.tryReserve(contested, "oven", amalia, 120L, 240L),
                "morador deve poder trocar para uma estação livre");
        check(!contested.containsKey("bakery") && contested.containsKey("forge")
                        && contested.get("oven").owner().equals(amalia),
                "troca bem-sucedida libera apenas reservas antigas do solicitante");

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
