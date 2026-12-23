package io.github.lukvi.verdenworld.core;

/**
 * Bônus de cuidado concedido por vínculos duradouros com moradores.
 * Os limiares são progressão de gameplay, não regras canônicas dos livros.
 */
public final class ResidentAidPolicy {
    private ResidentAidPolicy() { }

    public static float healingBonus(int affinity) {
        if (affinity >= 10) return 2.0F;
        if (affinity >= 5) return 1.0F;
        return 0.0F;
    }
}
