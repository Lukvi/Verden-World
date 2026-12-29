package io.github.lukvi.verdenworld.core;

public final class GossipPolicyChecks {
    public static void main(String[] args) {
        for (var deed : GossipPolicy.Deed.values()) {
            check(GossipPolicy.known(deed, 0, 0), "corre na própria cidade: " + deed);
            check(!GossipPolicy.known(deed, 0, 400), "ainda não chegou na vizinha: " + deed);
            check(GossipPolicy.known(deed, 1, 400), "chega no dia seguinte: " + deed);
            check(!GossipPolicy.known(deed, deed.days, 0), "esquece: " + deed);
            check(!GossipPolicy.known(deed, 1, GossipPolicy.REACH + 1), "longe demais: " + deed);
            for (String where : new String[] {"", "Interseção dos Rios"}) {
                check(!GossipPolicy.greeting(deed, where).isBlank(), "cumprimento: " + deed);
                for (String line : GossipPolicy.talk(deed, "NomeBemComprido_", where))
                    check(line.length() <= 90, "balão longo: " + line);
            }
            for (int seed = -2; seed < 3; seed++)
                check(GossipPolicy.mutter(deed, "NomeBemComprido_", seed).length() <= 90, "cochicho: " + deed);
        }
        check(GossipPolicy.score(GossipPolicy.Deed.ATTACK, 0, 1) > GossipPolicy.score(GossipPolicy.Deed.JOB, 0, 3),
                "o grave pesa mais");
        check(!GossipPolicy.personal(GossipPolicy.Deed.ATTACK).isEmpty(), "quem apanhou lembra");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
