package io.github.lukvi.verdenworld.core;

/**
 * Política de anúncio dos marcos de afinidade entre jogador e residente.
 * Os limiares são progressão de gameplay, não relações canônicas dos livros.
 */
public final class RelationshipMilestonePolicy {
    private static final int[] MILESTONES = {5, 10, 25, 50, 100};

    private RelationshipMilestonePolicy() { }

    public static boolean shouldAnnounce(int previousAffinity, int currentAffinity) {
        if (currentAffinity <= previousAffinity) return false;
        for (int milestone : MILESTONES) {
            if (currentAffinity == milestone) return true;
        }
        return false;
    }
}
