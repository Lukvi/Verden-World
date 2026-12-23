package io.github.lukvi.verdenworld.core;

/** Regras de aplicação da cura; decisão de gameplay adaptada para Minecraft. */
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
    /** Separa seleção de alvos hostis da seleção de aliados para suporte. */
    public static boolean canSelectTarget(boolean allied, boolean alliesOnly) {
        return allied == alliesOnly;
    }

}
