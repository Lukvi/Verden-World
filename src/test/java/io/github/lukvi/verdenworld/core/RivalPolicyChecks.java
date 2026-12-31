package io.github.lukvi.verdenworld.core;

public final class RivalPolicyChecks {
    public static void main(String[] args) {
        for (int roll = -100; roll < 100; roll++) {
            check(RivalPolicy.name(true, roll).contains(", "), "todo ladrão tem apelido");
            check(RivalPolicy.first(RivalPolicy.name(false, roll)).indexOf(',') < 0, "primeiro nome");
        }
        for (int beaten = 0; beaten < 8; beaten++) {
            check(RivalPolicy.yieldAt(beaten) < RivalPolicy.health(beaten), "há o que lutar");
            check(RivalPolicy.damage(beaten) <= 4.5F, "a força tem teto");
            check(RivalPolicy.pause(beaten) >= 19, "há tempo de reagir");
            check(RivalPolicy.pace(beaten) < 1.1, "o ladrão continua alcançável");
        }
        check(RivalPolicy.yielding(RivalPolicy.FRIEND_AT).contains("amigo"), "a rivalidade termina em amizade");
        System.out.println("RivalPolicyChecks ok");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
