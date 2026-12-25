package io.github.lukvi.verdenworld.core;

public final class AbilityRuleProfileChecks {
    public static void main(String[] args) {
        var summon = AbilityRuleProfile.parse(
                "Conjura um golem místico por 4 minutos (2x ao dia, suporta 5 golpes, dano 1d12).");
        require(summon.families().contains(AbilityRuleProfile.Family.SUMMON), "golem deve ser classificado como invocação");
        require(summon.damage().orElseThrow().dice() == 1 && summon.damage().orElseThrow().sides() == 12,
                "dano deve preservar o dado explícito");
        require(summon.durationSeconds().orElseThrow() == 240, "duração de quatro minutos deve virar 240 segundos");
        require(summon.usesPerDay().orElseThrow() == 2, "uso diário explícito deve ser extraído");
        require(summon.hitsToBreak().orElseThrow() == 5, "resistência em golpes deve ser extraída");

        var defense = AbilityRuleProfile.parse("Cria uma barreira ígnea que resiste a 2 golpes.");
        require(defense.families().contains(AbilityRuleProfile.Family.DEFENSE), "barreira deve ser defesa");
        require(defense.hitsToBreak().orElseThrow() == 2, "barreira preserva dois golpes");

        var control = AbilityRuleProfile.parse("Um aroma encantado que paralisa os inimigos por 4 minutos.");
        require(control.families().contains(AbilityRuleProfile.Family.CONTROL), "paralisia deve ser controle");
        require(control.durationSeconds().orElseThrow() == 240, "duração de controle deve ser preservada");

        var healing = AbilityRuleProfile.parse("Restaura completamente dois aliados (usado até 2 vezes ao dia).");
        require(healing.families().contains(AbilityRuleProfile.Family.HEALING), "cura deve ser classificada");
        require(healing.usesPerDay().orElseThrow() == 2, "limite diário explícito deve ser preservado");

        var weekly = AbilityRuleProfile.parse("Constrói um colosso uma vez por semana, com no mínimo 1 hora de trabalho.");
        require(weekly.usesPerWeek().orElseThrow() == 1, "limite semanal deve ser reconhecido");

        var vague = AbilityRuleProfile.parse("Dificulta ataques corpo a corpo.");
        require(vague.families().contains(AbilityRuleProfile.Family.DEFENSE), "evasão deve ser classificada como defesa");
        require(vague.hitsToBreak().isEmpty() && vague.durationSeconds().isEmpty()
                && vague.usesPerDay().isEmpty(), "não inventar duração, golpes ou usos ausentes");

        var countNotUse = AbilityRuleProfile.parse("Pode animar qualquer objeto grande (até 5 golems por dia).");
        require(countNotUse.usesPerDay().isEmpty(), "quantidade de criaturas não é limite de ativações diárias");

        var empty = AbilityRuleProfile.parse(null);
        require(empty.families().isEmpty() && empty.damage().isEmpty(), "descrição ausente deve resultar em perfil vazio");
        System.out.println("AbilityRuleProfileChecks: famílias e limites explícitos do Tomo OK.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
