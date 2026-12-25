package io.github.lukvi.verdenworld.core;

/** Verificações isoladas do calendário de acontecimentos. */
public final class WorldEventChecks {
    private static int failures;
    private static void check(boolean ok, String message) {
        if (!ok) { failures++; System.out.println("FALHOU: " + message); }
    }
    private static WorldEvent event(String id, String region, long start, int duration) {
        return new WorldEvent(id, "Evento " + id, "Descrição de teste", region,
                WorldEvent.Category.COMMUNITY, WorldEvent.Origin.GAMEPLAY_ADAPTATION, "", start, duration);
    }
    public static void main(String[] args) {
        WorldEvent feira = event("feira_teste", "Flerin", 10, 3);
        check(feira.regionId().equals("flerin"), "região normalizada");
        check(feira.phaseOn(9) == WorldEvent.Phase.UPCOMING, "evento futuro");
        check(!feira.isNewsVisibleOn(9, 10),
                "notícia local não pode revelar acontecimento antes do início");
        check(feira.phaseOn(10) == WorldEvent.Phase.ACTIVE, "início inclusivo");
        check(feira.isNewsVisibleOn(10, 10),
                "notícia local fica visível no primeiro dia do evento");
        check(!feira.isNewsVisibleOn(10, 11),
                "notícia remota não pode aparecer antes da chegada");
        check(feira.isNewsVisibleOn(11, 11),
                "notícia remota aparece quando chega durante o evento");
        check(feira.phaseOn(12) == WorldEvent.Phase.ACTIVE, "último dia ativo");
        check(feira.phaseOn(13) == WorldEvent.Phase.FINISHED, "fim exclusivo");
        check(feira.isNewsVisibleOn(13, 10),
                "notícia local continua no histórico após o encerramento");
        check(feira.isNewsVisibleOn(20, 11),
                "notícia remota continua disponível após chegar e o evento terminar");
        check(!feira.isNewsVisibleOn(10, 11),
                "notícia remota continua oculta antes da chegada");
        WorldEventCalendar empty = WorldEventCalendar.empty();
        WorldEventCalendar calendar = empty.adding(feira)
                .adding(event("caravana_teste", "jord", 8, 2))
                .adding(event("aviso_teste", "flerin", 20, 1));
        check(empty.events().isEmpty(), "calendário imutável");
        check(calendar.activeOn(10, "flerin").size() == 1, "consulta ativa por região");
        check(calendar.activeOn(10, " FLERIN ").size() == 1,
                "consulta ativa normaliza espaços e maiúsculas/minúsculas");
        check(calendar.activeOn(9, "JORD").size() == 1,
                "consulta ativa normaliza região de outro evento");
        check(calendar.activeOn(10, "Jord").isEmpty(), "região sem evento ativo");
        check(calendar.upcomingFrom(9, "flerin", 5).size() == 2, "eventos ativos e futuros");
        check(calendar.upcomingFrom(9, " FLERIN ", 5).size() == 2,
                "consulta futura normaliza espaços e maiúsculas/minúsculas");
        check(calendar.upcomingFrom(13, "flerin", 5).size() == 1, "eventos encerrados excluídos");
        check(calendar.events().get(0).id().equals("caravana_teste"), "ordenação determinística");
        boolean duplicate = false;
        try { calendar.adding(feira); } catch (IllegalArgumentException expected) { duplicate = true; }
        check(duplicate, "ID duplicado rejeitado");
        boolean noSource = false;
        try {
            new WorldEvent("sem_fonte", "Título", "Descrição", "flerin", WorldEvent.Category.WORLD_NOTICE,
                    WorldEvent.Origin.CANON_REFERENCE, "", 1, 1);
        } catch (IllegalArgumentException expected) { noSource = true; }
        check(noSource, "referência canônica obrigatória");
        boolean badDuration = false;
        try { event("duracao_invalida", "flerin", 1, 0); }
        catch (IllegalArgumentException expected) { badDuration = true; }
        check(badDuration, "duração positiva");
        if (failures > 0) throw new AssertionError(failures + " verificações falharam");
        System.out.println("WorldEventChecks: verificações concluídas.");
    }
}
