package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Laços entre jogadores: o que dá para pedir a cada momento. Todo passo a dois precisa
 * do aceite do outro; desfazer e bloquear são de cada um.
 */
public final class SocialPolicy {
    public static final int PARTY_SIZE = 4;
    public static final int REQUEST_TICKS = 6000;

    public enum Ask {
        FRIEND("amizade", "quer ser seu amigo"), PARTY("convidar", "convidou você para o grupo"),
        DATE("namorar", "pediu você em namoro"), ENGAGE("noivar", "pediu você em casamento"),
        WED("casar", "quer celebrar o casamento agora");

        public final String id, asks;

        Ask(String id, String asks) {
            this.id = id;
            this.asks = asks;
        }

        public static Ask byId(String id) {
            for (Ask ask : values()) if (ask.id.equals(id)) return ask;
            return null;
        }
    }

    /**
     * @param taken    um dos dois já tem outro par
     * @param together os dois estão no mesmo grupo
     */
    public record Pair(boolean friends, BondPolicy.Status status, boolean taken, boolean together,
                       boolean inParty, boolean blocked) { }

    public record Action(String id, String label) { }

    private SocialPolicy() { }

    public static boolean allowed(Ask ask, Pair pair) {
        if (pair.blocked()) return false;
        return switch (ask) {
            case FRIEND -> !pair.friends();
            case PARTY -> !pair.together();
            case DATE -> pair.friends() && pair.status() == BondPolicy.Status.NONE && !pair.taken();
            case ENGAGE -> pair.status() == BondPolicy.Status.DATING;
            case WED -> pair.status() == BondPolicy.Status.ENGAGED;
        };
    }

    public static List<Action> actions(Pair pair) {
        List<Action> actions = new ArrayList<>();
        if (allowed(Ask.FRIEND, pair)) actions.add(new Action("amizade", "Pedir amizade"));
        if (allowed(Ask.PARTY, pair)) actions.add(new Action("convidar", "Chamar pro grupo"));
        if (pair.inParty()) actions.add(new Action("sair", "Sair do grupo"));
        if (allowed(Ask.DATE, pair)) actions.add(new Action("namorar", "Pedir em namoro"));
        if (allowed(Ask.ENGAGE, pair)) actions.add(new Action("noivar", "Pedir a mão"));
        if (allowed(Ask.WED, pair)) actions.add(new Action("casar", "Celebrar casamento"));
        if (pair.status() != BondPolicy.Status.NONE) actions.add(new Action("terminar", "Terminar"));
        else if (pair.friends()) actions.add(new Action("desfazer", "Desfazer amizade"));
        actions.add(pair.blocked() ? new Action("desbloquear", "Desbloquear") : new Action("bloquear", "Bloquear"));
        return actions;
    }

    public static String stage(Pair pair) {
        if (pair.status() != BondPolicy.Status.NONE) return BondPolicy.stage(0, pair.status());
        return pair.friends() ? "Amigos" : "Conhecidos";
    }
}
