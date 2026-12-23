package io.github.lukvi.verdenworld.core;

/** Verifica os limites do ciclo lunar sem depender de Minecraft. */
public final class LycanthropyCyclePolicyChecks {
    private LycanthropyCyclePolicyChecks() { }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        require(LycanthropyCyclePolicy.nextFullMoonDay(1) == 14,
                "infecção no início do mês aguarda o dia 14");

        require(LycanthropyCyclePolicy.canBeInfected(true, false, false),
                "jogadores podem receber a infecção");
        require(LycanthropyCyclePolicy.canBeInfected(false, true, false),
                "aldeões podem receber a infecção");
        require(!LycanthropyCyclePolicy.canBeInfected(false, false, false),
                "animais e mobs sem transformação suportada não acumulam infecção");
        require(!LycanthropyCyclePolicy.canBeInfected(false, true, true),
                "residentes especiais permanecem protegidos");
        require(!LycanthropyCyclePolicy.canBeInfected(false, false, true),
                "alvos protegidos não recebem infecção mesmo sem classe de aldeão");
        require(LycanthropyCyclePolicy.nextFullMoonDay(13) == 14,
                "infecção na véspera transforma na próxima lua cheia");
        require(LycanthropyCyclePolicy.nextFullMoonDay(14) == 42,
                "infecção no próprio dia de lua cheia aguarda a próxima");
        require(LycanthropyCyclePolicy.nextFullMoonDay(15) == 42,
                "infecção após a lua cheia aguarda o mês seguinte");
        require(LycanthropyCyclePolicy.nextFullMoonDay(41) == 42,
                "véspera da lua cheia do mês seguinte");
        require(LycanthropyCyclePolicy.nextFullMoonDay(42) == 70,
                "dia de lua cheia no mês seguinte também é estritamente posterior");
        require(LycanthropyCyclePolicy.nextFullMoonDay(0) == 14,
                "dia de infecção inválido é normalizado com segurança");

        require(LycanthropyCyclePolicy.daysUntilFullMoon(13, 13) == 1,
                "contagem regressiva começa em um dia");
        require(LycanthropyCyclePolicy.daysUntilFullMoon(13, 11) == 1,
                "data anterior à infecção não adianta os sintomas");
        require(LycanthropyCyclePolicy.daysUntilFullMoon(13, 14) == 0,
                "contagem regressiva termina no dia da lua cheia");
        require(LycanthropyCyclePolicy.daysUntilFullMoon(15, 15) == 27,
                "contagem regressiva cobre o restante do ciclo");
        require(!LycanthropyCyclePolicy.isDue(15, 41)
                        && LycanthropyCyclePolicy.isDue(15, 42),
                "transformação só é liberada quando chega a próxima lua cheia");
        require(LycanthropyCyclePolicy.nextFullMoonDay(Long.MAX_VALUE) == Long.MAX_VALUE,
                "calendário extremo não sofre overflow");
        require(LycanthropyCyclePolicy.shouldRefreshTransformationEffect(true, 0)
                        && LycanthropyCyclePolicy.shouldRefreshTransformationEffect(true, 100),
                "bônus da forma persistente são renovados perto do fim");
        require(!LycanthropyCyclePolicy.shouldRefreshTransformationEffect(true, 101)
                        && !LycanthropyCyclePolicy.shouldRefreshTransformationEffect(false, 0),
                "bônus não são renovados antes do limite nem após cura");

        System.out.println("LycanthropyCyclePolicyChecks: ciclo lunar validado.");
    }
}
