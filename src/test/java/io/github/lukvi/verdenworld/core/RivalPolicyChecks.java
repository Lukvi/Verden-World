package io.github.lukvi.verdenworld.core;

public final class RivalPolicyChecks {
    public static void main(String[] args) {
        int families = 0;
        for (int roll = -100; roll < 500; roll++) {
            String name = RivalPolicy.name(roll);
            check(!name.contains(","), "ninguém nasce com apelido");
            check(!RivalPolicy.first(name).contains(" "), "primeiro nome");
            if (name.contains(" ")) families++;
            check(!RivalPolicy.known(name, true, 1, roll).contains(","), "apelido se conquista");
        }
        check(families > 100 && families < 300, "a maioria se apresenta só pelo nome");
        check(RivalPolicy.known("Ysa", false, 2, 4).startsWith("Ysa, "), "quem vence ganha apelido");
        check(RivalPolicy.known("Ysa", false, 2, 5).equals("Ysa"), "mas nem sempre");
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
