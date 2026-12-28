package io.github.lukvi.verdenworld.core;

import java.util.List;

public final class BondPolicyChecks {
    public static void main(String[] args) {
        for (var temperament : NpcSheet.Temperament.values()) {
            int loved = 0;
            for (var topic : BondPolicy.Topic.values()) {
                check(!BondPolicy.line(temperament, topic).isBlank(), "fala");
                if (BondPolicy.react(temperament, topic, 40) == BondPolicy.Reaction.LOVE) loved++;
            }
            check(loved >= 1, "todo temperamento ama algum assunto: " + temperament);
            check(BondPolicy.react(temperament, BondPolicy.Topic.FLIRT, 0) == BondPolicy.Reaction.DISLIKE,
                    "flerte cedo demais");
        }
        check(BondPolicy.stage(12, BondPolicy.Status.NONE).equals("Amigo"), "estágio");
        check(BondPolicy.stage(12, BondPolicy.Status.MARRIED).equals("Casados"), "casados");
        check(BondPolicy.hearts(0) == 0 && BondPolicy.hearts(30) == 5 && BondPolicy.hearts(900) == 10, "corações");
        check(!BondPolicy.canDate(40, BondPolicy.Status.NONE, 2), "precisa flertar");
        check(BondPolicy.canDate(30, BondPolicy.Status.NONE, 3), "namoro");
        check(!BondPolicy.canDate(60, BondPolicy.Status.MARRIED, 9), "já casado");
        check(!BondPolicy.canEngage(60, 2) && BondPolicy.canEngage(45, 3), "noivado");
        check(!BondPolicy.canWed(60, 0) && BondPolicy.canWed(55, 1), "casamento");
        for (var status : BondPolicy.Status.values())
            check(!BondPolicy.next(20, status, 1, 0).isBlank(), "próximo passo");

        check(new java.util.HashSet<>(List.of(BondPolicy.Topic.values())).size() == 6, "assuntos");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
