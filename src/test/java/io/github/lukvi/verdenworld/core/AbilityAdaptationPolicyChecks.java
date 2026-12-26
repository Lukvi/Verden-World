package io.github.lukvi.verdenworld.core;

public final class AbilityAdaptationPolicyChecks {
    public static void main(String[] args) {
        var mageRay = AbilityAdaptationPolicy.resolve("Mago", "Mago Arcano", "Raio de Luz",
                "Dispara uma rajada mágica (dano 1d16).").orElseThrow();
        require(mageRay.effect().equals("light_ray"), "Mago Arcano deve usar o raio adaptado");
        require(mageRay.auraCost() == 15 && mageRay.cooldownTicks() == 40,
                "Aura e recarga do raio permanecem parâmetros de adaptação, sem preço de compra");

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
                "Cura doenças e pragas.").orElseThrow().effect().startsWith("art:cleanse:"),
                "cura de doenças não pode ser convertida em cura de HP");
        // O run_checks gera a lista de todas as habilidades do Tomo (classe, subclasse, nome, texto).
        try {
            for (String line : java.nio.file.Files.readAllLines(java.nio.file.Path.of(args[0]))) {
                String[] row = line.split("\t", -1);
                require(AbilityAdaptationPolicy.resolve(row[0], row[1], row[2], row[3]).isPresent(),
                        "sem efeito jogável: " + row[1] + "|" + row[2]);
            }
        } catch (java.io.IOException error) {
            throw new java.io.UncheckedIOException(error);
        }
        var fireShield = AbilityAdaptationPolicy.resolve("Mago", "Mago Vulcânico", "Escudo de Fogo",
                "Cria uma barreira ígnea que resiste a 2 golpes.").orElseThrow();
        require(fireShield.effect().equals("hit_shield") && fireShield.auraCost() == 0
                        && fireShield.cooldownTicks() == 0,
                "Escudo de Fogo usa somente as duas cargas descritas, sem custo ou recarga inventados");

        var chiShield = AbilityAdaptationPolicy.resolve("Monge", "Monge Alcoólatra", "Chi Etílico",
                "Energia mística o envolve, criando uma barreira que resiste a 5 golpes, por 4 minutos.")
                .orElseThrow();
        require(chiShield.effect().equals("hit_shield"),
                "Chi Etílico usa a mesma resolução de barreira por golpes");
        require(AbilityAdaptationPolicy.resolve("Mago", "Mago de Gelo", "Escudo de Fogo",
                "Cria uma barreira ígnea que resiste a 2 golpes.").isEmpty(),
                "barreira não deve ser concedida fora da subclasse canônica");
        var paladinAura = AbilityAdaptationPolicy.resolve("Paladino", "Paladino Divino", "Aura Protetora",
                "Torna-se invulnerável a qualquer dano por 5 minutos (1 vez ao dia).").orElseThrow();
        require(paladinAura.effect().equals("timed_invulnerability") && paladinAura.auraCost() == 0
                        && paladinAura.cooldownTicks() == 0,
                "Aura Protetora respeita a duração e o uso diário do Tomo sem recarga inventada");
        require(AbilityAdaptationPolicy.resolve("Mago", "Mago de Gelo", "Raio de Luz",
                "Dispara uma rajada mágica (dano 1d16).").isEmpty(),
                "nome repetido em outra subclasse não deve herdar adaptação automaticamente");
        require(AbilityAdaptationPolicy.resolve("Mago", "Mago Arcano", "Raio de Luz",
                "Dispara uma rajada mágica (dano 1d20).").isEmpty(),
                "mudança na descrição canônica exige nova revisão da adaptação");
        require(AbilityAdaptationPolicy.resolve(null, "Mago Arcano", "Raio de Luz", "texto").isEmpty(),
                "entrada incompleta deve falhar com segurança");

        var invis = AbilityAdaptationPolicy.resolve("Assassino", "Assassino Salafrário", "Invisibilidade",
                "Pode permanecer invisível por até 4 minutos.").orElseThrow();
        require(invis.effect().equals("invisibility") && invis.auraCost() == 0 && invis.cooldownTicks() == 0,
                "Invisibilidade usa somente a duração do Tomo, sem Aura inventada");
        require(AbilityAdaptationPolicy.resolve("Assassino", "Assassino Venenoso", "Invisibilidade",
                "Pode permanecer invisível por até 4 minutos.").orElseThrow().effect().equals("invisibility"),
                "Assassino Venenoso possui a mesma descrição canônica de invisibilidade");
        require(AbilityAdaptationPolicy.resolve("Assassino", "Assassino das Sombras", "Camuflagem das Sombras",
                "Durante a noite, torna-se invisível aos olhos comuns.").orElseThrow()
                .effect().equals("night_invisibility"),
                "Camuflagem das Sombras é limitada à noite e não herda a duração de 4 minutos");
        require(AbilityAdaptationPolicy.resolve("Bruxo", "Bruxo Controlador", "Vórtice Sombrio",
                "Teleporte instantâneo de até 50 metros.").orElseThrow().effect().equals("blink"),
                "Vórtice Sombrio é teleporte curto");
        require(AbilityAdaptationPolicy.resolve("Bruxo", "Bruxo Ceifador", "Névoa do Vazio",
                "Teleporte em forma de névoa (até 50 metros).").orElseThrow().effect().equals("blink"),
                "Névoa do Vazio é teleporte distinto na descrição, mesma adaptação de alcance");
        require(AbilityAdaptationPolicy.resolve("Bruxo", "Bruxo Controlador", "Chamas Negras",
                "Lança bolas de fogo negras com as mãos (cada bola causa 1d16).").orElseThrow()
                .effect().equals("fireball"),
                "Chamas Negras usam a rolagem 1d16 do texto");
        require(AbilityAdaptationPolicy.resolve("Bardo", "Bardo Banjista", "Notas Ofensivas",
                "O banjo dispara acordes que ferem (dano 1d10).").orElseThrow().effect().equals("sonic_note"),
                "Notas do banjo não herdam o raio do mago");
        require(AbilityAdaptationPolicy.resolve("Bardo", "Bardo Flautista", "Notas Ofensivas",
                "Sons que machucam tanto quanto flechas (dano 1d10).").orElseThrow().effect().equals("sonic_note"),
                "Notas da flauta têm descrição própria");
        require(AbilityAdaptationPolicy.resolve("Bardo", "Bardo Banjista", "Check de Proteção",
                "Melodia defensiva que cria uma barreira que resiste a 2 golpes.").orElseThrow()
                .effect().equals("hit_shield"),
                "Check de Proteção usa a barreira de 2 golpes do texto");

        System.out.println("AbilityAdaptationPolicyChecks: allowlist por caminho e texto canônico OK.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
