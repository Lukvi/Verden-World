package io.github.lukvi.verdenworld.core;

import java.util.List;
import java.util.UUID;

public final class HouseholdChecks {
    public static void main(String[] args) {
        var id = new UUID(7, 11);
        check(TradeLifePolicy.job(id, "flerin", "x") == TradeLifePolicy.job(id, "flerin", "x"), "ofício estável");
        int miners = 0;
        for (int i = 0; i < 1000; i++)
            if (TradeLifePolicy.job(new UUID(0, i), "minas_yettus", "") == TradeLifePolicy.Job.MINER) miners++;
        check(miners > 450, "minas puxam mineradores: " + miners);
        for (var job : TradeLifePolicy.Job.values()) check(job.lines.size() >= 3, "falas: " + job);
        check(!TradeLifePolicy.working(12 * 60 + 30) && TradeLifePolicy.working(9 * 60), "almoço");

        check(FamilyPolicy.sameHouse(6, 3, -6) && !FamilyPolicy.sameHouse(7, 0, 0), "mesma casa");
        String home = FamilyPolicy.household(FamilyPolicy.Role.PARTNER, List.of(
                new FamilyPolicy.Member("Dara", FamilyPolicy.Role.PARTNER),
                new FamilyPolicy.Member("Elmo", FamilyPolicy.Role.RELATIVE),
                new FamilyPolicy.Member("Iago", FamilyPolicy.Role.CHILD)));
        check(home.equals("Moro com Dara (meu par), Elmo (da família) e Iago (a criança da casa)."), home);
        check(FamilyPolicy.household(FamilyPolicy.Role.RELATIVE, List.of()).isEmpty(), "sozinho");
        check(FamilyPolicy.surname("Aldo do Vale").equals("do Vale"), "sobrenome composto");
        check(FamilyPolicy.first("Aldo do Vale").equals("Aldo"), "primeiro nome");
        check(!FamilyPolicy.kinMemory(GossipPolicy.Deed.ATTACK, "Dara").isEmpty(), "a família lembra");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
