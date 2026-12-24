package io.github.lukvi.verdenworld.core;

public final class AbilityAdaptationPolicyChecks {
    public static void main(String[] args) {
        var mageRay = AbilityAdaptationPolicy.resolve("Mago", "Mago Arcano", "Raio de Luz",
                "Dispara uma rajada mágica (dano 1d16).").orElseThrow();
        require(mageRay.effect().equals("light_ray"), "Mago Arcano deve usar o raio adaptado");
        require(mageRay.price() == 5 && mageRay.auraCost() == 15 && mageRay.cooldownTicks() == 40,
                "parâmetros atuais do raio devem permanecer identificados como adaptação");

        var sorcererRay = AbilityAdaptationPolicy.resolve("Feiticeiro", "Feiticeiro Evocador", "Raio de Luz",
                "Dispara feixe mágico (dano 1d16).").orElseThrow();
        require(sorcererRay.effect().equals("light_ray"),
                "Feiticeiro Evocador possui uma descrição canônica própria já adaptada");

        var fireball = AbilityAdaptationPolicy.resolve("Mago", "Mago Vulcânico", "Bola de Fogo",
                "Arremessa esferas flamejantes (dano 1d16).").orElseThrow();
        require(fireball.effect().equals("fireball"), "Bola de Fogo deve manter seu efeito adaptado");

        var healing = AbilityAdaptationPolicy.resolve("Sacerdote", "Sacerdote Sombrio", "Cura",
                "Cura individual de 2 HP por aliado.").orElseThrow();
        require(healing.effect().equals("healing_ally"),
                "cura individual deve ser distinta da habilidade de purificação");

        require(AbilityAdaptationPolicy.resolve("Sacerdote", "Sacerdote Purificante", "Cura",
                "Cura doenças e pragas.").isEmpty(),
                "cura de doenças não pode ser convertida em cura de HP");
        require(AbilityAdaptationPolicy.resolve("Mago", "Mago de Gelo", "Raio de Luz",
                "Dispara uma rajada mágica (dano 1d16).").isEmpty(),
                "nome repetido em outra subclasse não deve herdar adaptação automaticamente");
        require(AbilityAdaptationPolicy.resolve("Mago", "Mago Arcano", "Raio de Luz",
                "Dispara uma rajada mágica (dano 1d20).").isEmpty(),
                "mudança na descrição canônica exige nova revisão da adaptação");
        require(AbilityAdaptationPolicy.resolve(null, "Mago Arcano", "Raio de Luz", "texto").isEmpty(),
                "entrada incompleta deve falhar com segurança");

        System.out.println("AbilityAdaptationPolicyChecks: allowlist por caminho e texto canônico OK.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
