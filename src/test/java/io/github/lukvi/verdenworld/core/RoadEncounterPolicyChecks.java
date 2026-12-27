package io.github.lukvi.verdenworld.core;

/** Verifica os filtros de segurança e frequência dos encontros de estrada. */
public final class RoadEncounterPolicyChecks {
    public static void main(String[] args) {
        require(RoadEncounterPolicy.shouldRoll(false, false),
                "jogador comum pode iniciar uma tentativa");
        require(!RoadEncounterPolicy.shouldRoll(true, false),
                "espectadores nunca provocam encontros de estrada");
        require(!RoadEncounterPolicy.shouldRoll(false, true),
                "tempestades impedem novos encontros");
        require(!RoadEncounterPolicy.shouldRoll(true, true),
                "espectadores continuam excluídos durante tempestades");
        require(RoadEncounterPolicy.shouldSpawn(false, false),
                "local afastado e sem viajante permite spawn");
        require(!RoadEncounterPolicy.shouldSpawn(true, false),
                "não acumula viajantes próximos");
        require(!RoadEncounterPolicy.shouldSpawn(false, true),
                "não cria encontros dentro de assentamentos");
        require(RoadEncounterPolicy.chanceDenominator(true) == 2,
                "eventos de viagem aumentam a frequência");
        require(RoadEncounterPolicy.chanceDenominator(false) == 4,
                "encontros espontâneos permanecem menos frequentes");
        require(RoadEncounterPolicy.pick(0, false, false) == RoadEncounterPolicy.Kind.AMBUSH, "emboscada");
        require(RoadEncounterPolicy.pick(30, true, false) == RoadEncounterPolicy.Kind.AMBUSH, "noite é pior");
        require(RoadEncounterPolicy.pick(30, false, false) != RoadEncounterPolicy.Kind.AMBUSH, "de dia menos");
        for (int roll = 0; roll < 100; roll++)
            require(RoadEncounterPolicy.pick(roll, true, true) != RoadEncounterPolicy.Kind.AMBUSH, "em paz não há");
        require(RoadEncounterPolicy.pick(99, false, false) == RoadEncounterPolicy.Kind.TRAVELER, "viajante comum");
        System.out.println("RoadEncounterPolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
