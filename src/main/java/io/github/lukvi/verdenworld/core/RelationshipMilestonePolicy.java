package io.github.lukvi.verdenworld.core;

/**
 * Política de anúncio dos marcos de afinidade entre jogador e residente.
 * Os limiares são progressão de gameplay, não relações canônicas dos livros.
 */
public final class RelationshipMilestonePolicy {
    private static final int[] MILESTONES = {5, 10, 25, 50, 100};

    private RelationshipMilestonePolicy() { }

    /**
     * Retorna o maior marco atravessado no ganho atual, ou -1 se nenhum foi cruzado.
     * Se uma recompensa saltar vários limiares, anuncia apenas o estágio mais alto,
     * evitando perder a progressão ou enviar uma sequência excessiva de mensagens.
     */
    public static int highestCrossedMilestone(int previousAffinity, int currentAffinity) {
        if (currentAffinity <= previousAffinity) return -1;
        int crossed = -1;
        for (int milestone : MILESTONES) {
            if (previousAffinity < milestone && currentAffinity >= milestone) {
                crossed = milestone;
            }
        }
        return crossed;
    }

    /** Reputação local concedida ao cruzar um marco; adaptação de gameplay. */
    public static int reputationReward(int milestone) {
        return switch (milestone) {
            case 5, 10 -> 1;
            case 25, 50 -> 2;
            case 100 -> 3;
            default -> 0;
        };
    }

    public static boolean shouldAnnounce(int previousAffinity, int currentAffinity) {
        return highestCrossedMilestone(previousAffinity, currentAffinity) >= 0;
    }
}
