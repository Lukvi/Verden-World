package io.github.lukvi.verdenworld.core;

public final class ResidentAidPolicyChecks {
    private ResidentAidPolicyChecks() { }

    public static void main(String[] args) {
        check(ResidentAidPolicy.healingBonus(-1) == 0.0F, "afinidade negativa não concede bônus");
        check(ResidentAidPolicy.healingBonus(0) == 0.0F, "sem vínculo não concede bônus");
        check(ResidentAidPolicy.healingBonus(4) == 0.0F, "antes do primeiro marco não concede bônus");
        check(ResidentAidPolicy.healingBonus(5) == 1.0F, "amizade concede bônus pequeno");
        check(ResidentAidPolicy.healingBonus(9) == 1.0F, "bônus intermediário permanece estável");
        check(ResidentAidPolicy.healingBonus(10) == 2.0F, "confiança concede bônus maior");
        check(ResidentAidPolicy.healingBonus(100) == 2.0F, "bônus tem limite superior");
        check(ResidentAidPolicy.effectiveHealing(2.0F, 8.0F, 0) == 2.0F,
                "cura não pode ultrapassar a vida perdida");
        check(ResidentAidPolicy.effectiveHealing(5.0F, 4.0F, 5) == 5.0F,
                "bônus de vínculo é limitado pela vida perdida");
        check(ResidentAidPolicy.effectiveHealing(10.0F, 4.0F, 10) == 6.0F,
                "cura combina alimento e bônus de amizade");
        check(ResidentAidPolicy.effectiveHealing(10.0F, 0.0F, 10) == 0.0F,
                "alimento sem valor de cura não produz efeito");
        check(ResidentAidPolicy.effectiveHealing(Float.NaN, 4.0F, 10) == 0.0F,
                "valores não finitos não podem gerar cura");
        System.out.println("ResidentAidPolicyChecks: OK");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
