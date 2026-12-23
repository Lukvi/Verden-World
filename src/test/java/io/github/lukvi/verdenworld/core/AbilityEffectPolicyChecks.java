package io.github.lukvi.verdenworld.core;

public final class AbilityEffectPolicyChecks {
    public static void main(String[] args) {
        require(AbilityEffectPolicy.canApplyHealing(19.0F, 20.0F), "cura deve funcionar quando falta vida");
        require(AbilityEffectPolicy.canApplyHealing(14.0F, 20.0F), "cura deve funcionar com dano significativo");
        require(!AbilityEffectPolicy.canApplyHealing(20.0F, 20.0F), "vida cheia não deve permitir cura");
        require(!AbilityEffectPolicy.canApplyHealing(21.0F, 20.0F), "vida acima do máximo não deve permitir cura");
        require(!AbilityEffectPolicy.canApplyHealing(Float.NaN, 20.0F), "vida inválida deve rejeitar a cura");
        require(!AbilityEffectPolicy.canApplyHealing(5.0F, Float.NaN), "máximo inválido deve rejeitar a cura");
        require(!AbilityEffectPolicy.canApplyHealing(0.0F, 0.0F), "máximo não positivo deve rejeitar a cura");
        require(AbilityEffectPolicy.canApplyAllyHealing(true, 10.0F, 20.0F), "aliado ferido deve poder receber cura");
        require(!AbilityEffectPolicy.canApplyAllyHealing(false, 10.0F, 20.0F), "não aliado não deve receber cura de aliado");
        require(!AbilityEffectPolicy.canApplyAllyHealing(true, 20.0F, 20.0F), "aliado com vida cheia não deve consumir cura");
        require(AbilityEffectPolicy.canSelectTarget(false, false), "ataques devem selecionar não aliados");
        require(!AbilityEffectPolicy.canSelectTarget(true, false), "ataques não devem selecionar aliados");
        require(AbilityEffectPolicy.canSelectTarget(true, true), "cura deve selecionar aliados");
        require(!AbilityEffectPolicy.canSelectTarget(false, true), "cura não deve selecionar não aliados");
        System.out.println("AbilityEffectPolicyChecks: OK");
    }
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
