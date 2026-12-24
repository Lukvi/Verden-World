package io.github.lukvi.verdenworld.core;

import java.util.Optional;

/**
 * Allowlist de adaptações jogáveis verificadas contra o texto do Tomo.
 * Preços, Aura e recargas são parâmetros técnicos de gameplay, não regras canônicas.
 * Habilidades fora desta lista permanecem consultáveis no códice, mas não são executáveis.
 */
public final class AbilityAdaptationPolicy {
    public record Adaptation(String effect, int price, int auraCost, int cooldownTicks) {
        public Adaptation {
            if (effect == null || effect.isBlank() || price < 0 || auraCost < 0 || cooldownTicks < 0) {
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
            return Optional.of(new Adaptation("light_ray", 5, 15, 40));
        }
        if (characterClass.equals("Feiticeiro") && subclass.equals("Feiticeiro Evocador")
                && ability.equals("Raio de Luz")
                && description.equals("Dispara feixe mágico (dano 1d16).")) {
            return Optional.of(new Adaptation("light_ray", 5, 15, 40));
        }
        if (characterClass.equals("Mago") && subclass.equals("Mago Vulcânico")
                && ability.equals("Bola de Fogo")
                && description.equals("Arremessa esferas flamejantes (dano 1d16).")) {
            return Optional.of(new Adaptation("fireball", 7, 22, 80));
        }
        if (characterClass.equals("Sacerdote") && subclass.equals("Sacerdote Sombrio")
                && ability.equals("Cura")
                && description.equals("Cura individual de 2 HP por aliado.")) {
            return Optional.of(new Adaptation("healing_ally", 6, 18, 100));
        }
        return Optional.empty();
    }
}
