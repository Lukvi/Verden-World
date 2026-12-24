package io.github.lukvi.verdenworld.core;

public final class AbilityOwnershipPolicyChecks {
    public static void main(String[] args) {
        require(!AbilityOwnershipPolicy.canLearn(AbilityOwnershipPolicy.Origin.CLASS_INNATE),
                "habilidade de classe não pode ser comprada/aprendida no grimório");
        require(AbilityOwnershipPolicy.canLearn(AbilityOwnershipPolicy.Origin.GRIMOIRE_PURCHASED),
                "habilidade de grimório deve aceitar o fluxo de aquisição");
        require(AbilityOwnershipPolicy.canUse(AbilityOwnershipPolicy.Origin.CLASS_INNATE, false, true),
                "habilidade inata deve funcionar sem registro de compra quando a ficha corresponde");
        require(!AbilityOwnershipPolicy.canUse(AbilityOwnershipPolicy.Origin.CLASS_INNATE, true, false),
                "comprar uma habilidade não pode conceder habilidade inata de outra classe");
        require(AbilityOwnershipPolicy.canUse(AbilityOwnershipPolicy.Origin.GRIMOIRE_PURCHASED, true, false),
                "habilidade comprada não deve exigir que a classe do jogador corresponda");
        require(!AbilityOwnershipPolicy.canUse(AbilityOwnershipPolicy.Origin.GRIMOIRE_PURCHASED, false, true),
                "habilidade de grimório não pode ser usada sem aquisição");
        require(!AbilityOwnershipPolicy.canUse(null, true, true),
                "origem ausente deve falhar com segurança");
        System.out.println("AbilityOwnershipPolicyChecks: origem inata e aquisição de grimório separadas.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
