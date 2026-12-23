package io.github.lukvi.verdenworld.core;

/**
 * Política de anúncio dos marcos de afinidade entre jogador e residente.
 * Os limiares são progressão de gameplay, não relações canônicas dos livros.
 */
public final class RelationshipMilestonePolicy {
    private RelationshipMilestonePolicy() { }

    public static boolean shouldAnnounce(int previousAffinity, int currentAffinity) {
        return currentAffinity > previousAffinity
                && (currentAffinity == 5 || currentAffinity == 10);
    }
}
