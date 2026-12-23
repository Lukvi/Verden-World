package io.github.lukvi.verdenworld.core;

/** Regras de aplicação da cura; decisão de gameplay adaptada para Minecraft. */
public final class AbilityEffectPolicy {
    private AbilityEffectPolicy() { }

    public static boolean canApplyHealing(float currentHealth, float maxHealth) {
        return Float.isFinite(currentHealth) && Float.isFinite(maxHealth)
                && maxHealth > 0.0F && currentHealth < maxHealth;
    }
}
