package io.github.lukvi.verdenworld.core;

/** Casos-limite da aplicação da vida máxima calculada pela ficha. */
public final class CharacterHealthPolicyChecks {
    public static void main(String[] args) {
        check(CharacterHealthPolicy.clampMaximumHealth(0.0) == 1.0,
                "vida máxima deve ter limite inferior positivo");
        check(CharacterHealthPolicy.clampMaximumHealth(65.0) == 65.0,
                "vida canônica deve ser preservada dentro do intervalo");
        check(CharacterHealthPolicy.clampMaximumHealth(5000.0) == 1024.0,
                "vida máxima deve respeitar o teto do atributo do Minecraft");
        check(CharacterHealthPolicy.clampMaximumHealth(Double.NaN) == 1.0,
                "resultado não finito não pode contaminar o atributo");

        close(CharacterHealthPolicy.preserveHealthRatio(10.0F, 20.0, 65.0), 32.5F,
                "a proporção de vida deve ser preservada ao aumentar o máximo");
        close(CharacterHealthPolicy.preserveHealthRatio(8.0F, 20.0, 65.0), 26.0F,
                "a proporção de vida ferida deve ser preservada");
        close(CharacterHealthPolicy.preserveHealthRatio(30.0F, 20.0, 65.0), 65.0F,
                "vida acima do máximo anterior deve ser limitada");
        close(CharacterHealthPolicy.preserveHealthRatio(Float.NaN, 20.0, 65.0), 0.0F,
                "vida inválida deve ser neutralizada");
        close(CharacterHealthPolicy.preserveHealthRatio(5.0F, 0.0, 20.0), 5.0F,
                "máximo anterior inválido deve manter apenas vida segura");
        close(CharacterHealthPolicy.preserveHealthRatio(5.0F, 20.0, 0.0), 0.0F,
                "máximo novo inválido deve resultar em vida segura");

        System.out.println("CharacterHealthPolicyChecks: OK");
    }

    private static void close(float actual, float expected, String message) {
        if (Math.abs(actual - expected) > 0.0001F)
            throw new AssertionError(message + " (obtido " + actual + ", esperado " + expected + ")");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
