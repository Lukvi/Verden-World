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
        require(AbilityEffectPolicy.canSelectTarget(false, false), "ataques não devem tratar qualquer não aliado como aliado");
        require(!AbilityEffectPolicy.canSelectTarget(true, false), "ataques não devem selecionar aliados");
        require(AbilityEffectPolicy.canSelectTarget(true, true), "cura deve selecionar aliados");
        require(!AbilityEffectPolicy.canSelectTarget(false, true), "cura não deve selecionar não aliados");
        require(AbilityEffectPolicy.canSelectCombatTarget(true, false, false),
                "criaturas hostis devem ser alvos válidos");
        require(AbilityEffectPolicy.canSelectCombatTarget(false, true, false),
                "jogadores adversários devem ser alvos válidos");
        require(!AbilityEffectPolicy.canSelectCombatTarget(false, false, false),
                "animais, residentes e criaturas pacíficas não devem ser alvos ofensivos");
        require(!AbilityEffectPolicy.canSelectCombatTarget(true, false, true),
                "criaturas aliadas não devem ser alvos ofensivos");
        require(!AbilityEffectPolicy.canSelectCombatTarget(false, true, true),
                "jogadores da mesma equipe não devem ser alvos ofensivos");
        require(AbilityEffectPolicy.isObstructed(3.0, 5.0),
                "parede antes do alvo deve bloquear o feitiço");
        require(!AbilityEffectPolicy.isObstructed(5.0, 5.0),
                "obstáculo no fim do segmento não deve contar como parede intermediária");
        require(!AbilityEffectPolicy.isObstructed(6.0, 5.0),
                "obstáculo além do alvo não deve bloquear");
        require(AbilityEffectPolicy.isObstructed(Double.NaN, 5.0),
                "distância inválida deve falhar em segurança");
        System.out.println("AbilityEffectPolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
