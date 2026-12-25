package io.github.lukvi.verdenworld.core;

/** Regras de aplicação da cura e seleção de alvos; decisões de gameplay adaptadas para Minecraft. */
public final class AbilityEffectPolicy {
    private AbilityEffectPolicy() { }

    public static boolean canApplyHealing(float currentHealth, float maxHealth) {
        return Float.isFinite(currentHealth) && Float.isFinite(maxHealth)
                && maxHealth > 0.0F && currentHealth < maxHealth;
    }

    /** A cura descrita como destinada a aliados exige vínculo de equipe e vida faltante. */
    public static boolean canApplyAllyHealing(boolean allied, float currentHealth, float maxHealth) {
        return allied && canApplyHealing(currentHealth, maxHealth);
    }

    /** Seleção de suporte não deve confundir aliados com alvos hostis. */
    public static boolean canSelectTarget(boolean allied, boolean alliesOnly) {
        return allied == alliesOnly;
    }

    /**
     * Combate ofensivo seleciona criaturas explicitamente hostis ou jogadores adversários.
     * Animais, residentes e demais criaturas pacíficas não viram alvos só por não pertencerem
     * à equipe do jogador.
     */
    public static boolean canSelectCombatTarget(boolean hostile, boolean opposingPlayer, boolean allied) {
        return !allied && (hostile || opposingPlayer);
    }

    /** A linha de visão é inválida quando um bloco intercepta o segmento antes do alvo. */
    public static boolean isObstructed(double obstacleDistance, double targetDistance) {
        if (!Double.isFinite(obstacleDistance) || !Double.isFinite(targetDistance)
                || obstacleDistance < 0.0 || targetDistance < 0.0) return true;
        return obstacleDistance + 1.0E-4 < targetDistance;
    }
}
