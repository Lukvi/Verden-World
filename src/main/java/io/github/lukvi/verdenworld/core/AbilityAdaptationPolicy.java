package io.github.lukvi.verdenworld.core;

import java.util.Optional;

/**
 * Allowlist de adaptações jogáveis verificadas contra o texto do Tomo.
 * Aura e recargas são parâmetros técnicos de gameplay, não regras canônicas.
 * Habilidades fora desta lista permanecem consultáveis no códice, mas não são executáveis.
 */
public final class AbilityAdaptationPolicy {
    public record Adaptation(String effect, int auraCost, int cooldownTicks) {
        public Adaptation {
            if (effect == null || effect.isBlank() || auraCost < 0 || cooldownTicks < 0) {
                throw new IllegalArgumentException("Adaptação de habilidade inválida");
            }
        }
    }

    private AbilityAdaptationPolicy() { }

    public static Optional<Adaptation> resolve(String characterClass, String subclass,
                                               String ability, String description) {
        if (characterClass == null || subclass == null || ability == null || description == null) {
            return Optional.empty();
        }

        if (characterClass.equals("Mago") && subclass.equals("Mago Arcano")
                && ability.equals("Raio de Luz")
                && description.equals("Dispara uma rajada mágica (dano 1d16).")) {
            return Optional.of(new Adaptation("light_ray", 15, 40));
        }
        if (characterClass.equals("Feiticeiro") && subclass.equals("Feiticeiro Evocador")
                && ability.equals("Raio de Luz")
                && description.equals("Dispara feixe mágico (dano 1d16).")) {
            return Optional.of(new Adaptation("light_ray", 15, 40));
        }
        if (characterClass.equals("Mago") && subclass.equals("Mago Vulcânico")
                && ability.equals("Bola de Fogo")
                && description.equals("Arremessa esferas flamejantes (dano 1d16).")) {
            return Optional.of(new Adaptation("fireball", 22, 80));
        }
        if (characterClass.equals("Sacerdote") && subclass.equals("Sacerdote Sombrio")
                && ability.equals("Cura")
                && description.equals("Cura individual de 2 HP por aliado.")) {
            return Optional.of(new Adaptation("healing_ally", 18, 100));
        }
        if (characterClass.equals("Mago") && subclass.equals("Mago Vulcânico")
                && ability.equals("Escudo de Fogo")
                && description.equals("Cria uma barreira ígnea que resiste a 2 golpes.")) {
            return Optional.of(new Adaptation("hit_shield", 0, 0));
        }
        if (characterClass.equals("Monge") && subclass.equals("Monge Alcoólatra")
                && ability.equals("Chi Etílico")
                && description.equals("Energia mística o envolve, criando uma barreira que resiste a 5 golpes, por 4 minutos.")) {
            return Optional.of(new Adaptation("hit_shield", 0, 0));
        }
        if (characterClass.equals("Paladino") && subclass.equals("Paladino Divino")
                && ability.equals("Aura Protetora")
                && description.equals("Torna-se invulnerável a qualquer dano por 5 minutos (1 vez ao dia).")) {
            return Optional.of(new Adaptation("timed_invulnerability", 0, 0));
        }
        if (characterClass.equals("Assassino")
                && (subclass.equals("Assassino Salafrário") || subclass.equals("Assassino Venenoso"))
                && ability.equals("Invisibilidade")
                && description.equals("Pode permanecer invisível por até 4 minutos.")) {
            return Optional.of(new Adaptation("invisibility", 0, 0));
        }
        if (characterClass.equals("Assassino") && subclass.equals("Assassino das Sombras")
                && ability.equals("Camuflagem das Sombras")
                && description.equals("Durante a noite, torna-se invisível aos olhos comuns.")) {
            return Optional.of(new Adaptation("night_invisibility", 0, 0));
        }
        if (characterClass.equals("Bruxo") && subclass.equals("Bruxo Controlador")
                && ability.equals("Vórtice Sombrio")
                && description.equals("Teleporte instantâneo de até 50 metros.")) {
            return Optional.of(new Adaptation("blink", 0, 0));
        }
        if (characterClass.equals("Bruxo") && subclass.equals("Bruxo Ceifador")
                && ability.equals("Névoa do Vazio")
                && description.equals("Teleporte em forma de névoa (até 50 metros).")) {
            return Optional.of(new Adaptation("blink", 0, 0));
        }
        if (characterClass.equals("Bruxo") && subclass.equals("Bruxo Controlador")
                && ability.equals("Chamas Negras")
                && description.equals("Lança bolas de fogo negras com as mãos (cada bola causa 1d16).")) {
            return Optional.of(new Adaptation("fireball", 0, 0));
        }
        if (characterClass.equals("Bardo") && subclass.equals("Bardo Banjista")
                && ability.equals("Notas Ofensivas")
                && description.equals("O banjo dispara acordes que ferem (dano 1d10).")) {
            return Optional.of(new Adaptation("sonic_note", 0, 0));
        }
        if (characterClass.equals("Bardo") && subclass.equals("Bardo Flautista")
                && ability.equals("Notas Ofensivas")
                && description.equals("Sons que machucam tanto quanto flechas (dano 1d10).")) {
            return Optional.of(new Adaptation("sonic_note", 0, 0));
        }
        if (characterClass.equals("Bardo") && subclass.equals("Bardo Banjista")
                && ability.equals("Check de Proteção")
                && description.equals("Melodia defensiva que cria uma barreira que resiste a 2 golpes.")) {
            return Optional.of(new Adaptation("hit_shield", 0, 0));
        }
        return Optional.empty();
    }
}
