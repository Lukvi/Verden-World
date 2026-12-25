package io.github.lukvi.verdenworld.core;

/**
 * Bônus de cuidado concedido por vínculos duradouros com moradores.
 * Os limiares são progressão de gameplay, não regras canônicas dos livros.
 */
public final class ResidentAidPolicy {
    private ResidentAidPolicy() { }

    /** Limita a cura ao dano realmente sofrido, sem desperdiçar cura além da vida máxima. */
    public static float effectiveHealing(float missingHealth, float foodHealing, int affinity) {
        if (!Float.isFinite(missingHealth) || !Float.isFinite(foodHealing)
                || missingHealth <= 0.0F || foodHealing <= 0.0F) return 0.0F;
        return Math.min(missingHealth, foodHealing + healingBonus(affinity));
    }

    public static float healingBonus(int affinity) {
        if (affinity >= 10) return 2.0F;
        if (affinity >= 5) return 1.0F;
        return 0.0F;
    }
}
