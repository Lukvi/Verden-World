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
}
