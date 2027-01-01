package io.github.lukvi.verdenworld.core;

public final class EventPolicyChecks {
    public static void main(String[] args) {
        for (int roll = 0; roll < 100; roll++) {
            check(EventPolicy.pick(18000, false, roll) == null, "de madrugada nada acontece");
            check(EventPolicy.pick(5000, true, roll) == null, "na chuva nada acontece");
            check(EventPolicy.pick(14000, false, roll) == EventPolicy.Kind.DUEL, "ao anoitecer, só duelo");
            check(EventPolicy.pick(1000, false, roll) != EventPolicy.Kind.DUEL, "duelo de manhã não");
            check(EventPolicy.pick(roll * 240L, false, roll) != EventPolicy.Kind.VISIT, "visita não se sorteia");
            for (EventPolicy.Kind kind : EventPolicy.Kind.values())
                check(EventPolicy.reward(kind, roll) >= 5, "todo feito é pago");
        }
        int days = 0;
        for (long day = 0; day < 70; day++) if (EventPolicy.tourneyDay(day)) days++;
        check(days == 10, "um torneio por semana");
        check(EventPolicy.strength(0) < EventPolicy.strength(1) && EventPolicy.strength(1) < EventPolicy.strength(2),
                "cada etapa é mais dura");
        check(EventPolicy.strength(EventPolicy.ROUNDS.length - 1) == RivalPolicy.FRIEND_AT, "a final é a sério");
        check(EventPolicy.ballad("Kai", 0, 0, 0).isEmpty(), "sem feito não há canção");
        check(EventPolicy.ballad("Kai", 1, 1, 1).size() == 6, "cada feito tem seus versos");
        check(EventPolicy.whisper("Kai", 0, 0, 0, 3).isEmpty(), "desconhecido não é comentado");
        check(EventPolicy.whisper("Kai", 0, 2, 0, 5).contains("Kai"), "o nome corre a cidade");
        System.out.println("EventPolicyChecks ok");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
