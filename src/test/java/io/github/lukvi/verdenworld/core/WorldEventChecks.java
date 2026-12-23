package io.github.lukvi.verdenworld.core;

/** Standalone checks for the world-event domain model. */
public final class WorldEventChecks {
    private static int failures;
    private static void check(boolean condition, String message) {
        if (!condition) { failures++; System.out.println("FALHOU: " + message); }
    }
    private static WorldEvent event(String id, String region, long start, int duration) {
        return new WorldEvent(id, "Evento " + id, "Descrição de teste", region,
                WorldEvent.Category.COMMUNITY, WorldEvent.Origin.GAMEPLAY_ADAPTATION, "", start, duration);
    }
    public static void main(String[] args) {
        WorldEvent first = event("feira_teste", "Flerin", 10, 3);
        check(first.regionId().equals("flerin"), "identificador regional normalizado");
        check(first.phaseOn(9) == WorldEvent.Phase.UPCOMING, "evento futuro");
        check(first.phaseOn(10) == WorldEvent.Phase.ACTIVE, "dia inicial inclusivo");
        check(first.phaseOn(12) == WorldEvent.Phase.ACTIVE, "último dia incluído");
        check(first.phaseOn(13) == WorldEvent.Phase.FINISHED, "dia final exclusivo");
        check(first.endDayExclusive() == 13, "fim exclusivo");

        WorldEventCalendar empty = WorldEventCalendar.empty();
        WorldEventCalendar calendar = empty.adding(first)
                .adding(event("caravana_teste", "jord", 8, 2))
                .adding(event("aviso_teste", "flerin", 20, 1));
        check(empty.events().isEmpty(), "imutabilidade do calendário original");
        check(calendar.events().size() == 3, "três eventos registrados");
        check(calendar.activeOn(10, null).size() == 1, "consulta global de eventos ativos");
        check(calendar.activeOn(10, "flerin").size() == 1, "consulta por região");
        check(calendar.activeOn(10, "jord").isEmpty(), "região sem evento");
        check(calendar.upcomingFrom(9, "flerin", 10).size() == 2, "ativos e futuros aparecem");
        check(calendar.upcomingFrom(13, "flerin", 10).size() == 1, "encerrados são excluídos");
        check(calendar.upcomingFrom(1, null, 1).size() == 1, "limite respeitado");
        check(calendar.byId("feira_teste") == first, "busca por ID");
        check(calendar.events().get(0).id().equals("caravana_teste"), "ordenação determinística");

        boolean duplicate = false;
        try { calendar.adding(first); } catch (IllegalArgumentException expected) { duplicate = true; }
        check(duplicate, "IDs duplicados rejeitados");
        boolean missingCanonSource = false;
        try {
            new WorldEvent("sem_fonte", "Título", "Descrição", "flerin", WorldEvent.Category.WORLD_NOTICE,
                    WorldEvent.Origin.CANON_REFERENCE, "", 1, 1);
        } catch (IllegalArgumentException expected) { missingCanonSource = true; }
        check(missingCanonSource, "referência obrigatória para evento canônico");
        boolean badDuration = false;
        try { event("duracao_invalida", "flerin", 1, 0); }
        catch (IllegalArgumentException expected) { badDuration = true; }
        check(badDuration, "duração zero rejeitada");
        boolean badId = false;
        try { event("ID Inválido", "flerin", 1, 1); }
        catch (IllegalArgumentException expected) { badId = true; }
        check(badId, "ID inválido rejeitado");
        boolean badLimit = false;
        try { calendar.upcomingFrom(1, null, -1); }
        catch (IllegalArgumentException expected) { badLimit = true; }
        check(badLimit, "limite negativo rejeitado");

        if (failures > 0) throw new AssertionError(failures + " verificações falharam");
        System.out.println("WorldEventChecks: verificações concluídas.");
    }
}
