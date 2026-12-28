package io.github.lukvi.verdenworld.core;

/** Regras do grupo: quem aceita o convite, quando luta e quando recua. Valores de gameplay. */
public final class PartyPolicy {
    public static final int MAX_MEMBERS = 3;
    public static final int DOWN_TICKS = 600;

    public enum Stance {
        ATTACK("Atacar"), DEFEND("Defender"), PASSIVE("Não lutar");

        public final String label;

        Stance(String label) { this.label = label; }

        public Stance next() { return values()[(ordinal() + 1) % values().length]; }
    }

    private PartyPolicy() { }

    /** Quanta amizade cada temperamento pede antes de largar tudo e ir junto. */
    public static int requiredAffinity(NpcSheet.Temperament temperament) {
        return switch (temperament) {
            case BRAVE, CURIOUS -> 5;
            case CAUTIOUS -> 15;
            default -> 10;
        };
    }

    public static String refusal(NpcSheet.Temperament temperament) {
        return switch (temperament) {
            case BRAVE -> "Gosto de uma boa briga, mas mal conheço você. Depois a gente vê.";
            case CAUTIOUS -> "Sair por aí com alguém que acabei de conhecer? Ainda não.";
            case KIND -> "Seria um prazer, quando nos conhecermos um pouco melhor.";
            case GRUMPY -> "Não sigo estranho. Prove que vale a viagem.";
            case CURIOUS -> "Quero ouvir mais de você antes de fazer as malas.";
            case CHEERFUL -> "Calma, nem dividimos um pão ainda!";
        };
    }

    public static String acceptance(NpcSheet.Temperament temperament) {
        return switch (temperament) {
            case BRAVE -> "Finalmente! Vou na frente.";
            case CAUTIOUS -> "Está bem. Mas nada de imprudência.";
            case KIND -> "Claro. Cuidamos um do outro.";
            case GRUMPY -> "Hm. Só porque é você.";
            case CURIOUS -> "Vamos! Quero ver o que há depois da próxima colina.";
            case CHEERFUL -> "Aventura! Alguém trouxe lanche?";
        };
    }

    /** Fração de vida abaixo da qual o morador recua. */
    public static float retreatHealth(NpcSheet.Temperament temperament) {
        return switch (temperament) {
            case BRAVE -> 0.2F;
            case CAUTIOUS -> 0.6F;
            case KIND -> 0.45F;
            default -> 0.4F;
        };
    }

    /** Corajosos lutam mesmo sem arma; amigos de confiança também, para defender você. */
    public static boolean fightsUnarmed(NpcSheet.Temperament temperament, int affinity) {
        return temperament == NpcSheet.Temperament.BRAVE || affinity >= 25;
    }

    /**
     * @param nearGroup distância do monstro até o líder ou o próprio membro
     * @param threatening o monstro está mirando alguém do grupo, ou o líder o atacou
     */
    public static boolean engages(Stance stance, double nearGroup, boolean threatening) {
        return switch (stance) {
            case ATTACK -> true;
            case DEFEND -> threatening || nearGroup <= 5.0;
            case PASSIVE -> false;
        };
    }

    public static int maxHealth(int level) {
        return 20 + 2 * Math.max(1, Math.min(NpcSheet.MAX_LEVEL, level));
    }
}
