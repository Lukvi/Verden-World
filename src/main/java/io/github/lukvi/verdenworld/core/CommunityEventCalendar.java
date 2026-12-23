package io.github.lukvi.verdenworld.core;

import java.util.List;
import java.util.Objects;

/**
 * Calendário determinístico de eventos comunitários por localidade.
 * Os eventos são uma camada de simulação da adaptação Minecraft, não fatos canônicos.
 */
public final class CommunityEventCalendar {
    public record Event(String id, String title, String description, String destination,
                        String activity, long startTick, long durationTicks) {
        public Event {
            Objects.requireNonNull(id);
            Objects.requireNonNull(title);
            Objects.requireNonNull(description);
            Objects.requireNonNull(destination);
            Objects.requireNonNull(activity);
            if (id.isBlank() || title.isBlank() || durationTicks <= 0
                    || startTick < 0 || startTick + durationTicks > 24_000L) {
                throw new IllegalArgumentException("Evento comunitário inválido");
            }
        }

        public boolean activeAt(long dayTick) {
            return dayTick >= startTick && dayTick < startTick + durationTicks;
        }

        public boolean startsAt(long dayTick) {
            return dayTick == startTick;
        }

        public long endTick() {
            return startTick + durationTicks;
        }
    }

    private static final List<Event> WEEKLY_CYCLE = List.of(
            new Event("market_day", "Dia de feira",
                    "As bancas estão movimentadas e comerciantes recebem visitantes.",
                    "market", "Negociar e visitar as bancas", 6_000L, 3_600L),
            new Event("craft_fair", "Feira de ofícios",
                    "Artesãos apresentam trabalhos e trocam técnicas na praça.",
                    "square", "Exibir trabalhos e conversar", 8_400L, 2_400L),
            new Event("harvest_feast", "Celebração da colheita",
                    "A comunidade se reúne para agradecer e compartilhar alimentos.",
                    "square", "Compartilhar a colheita", 12_000L, 2_400L),
            new Event("river_gathering", "Encontro das águas",
                    "Pescadores e moradores se encontram para conversar sobre o rio.",
                    "square", "Reunir pescadores e vizinhos", 9_000L, 2_400L),
            new Event("public_assembly", "Assembleia comunitária",
                    "Moradores se reúnem para discutir necessidades da localidade.",
                    "square", "Participar da assembleia", 15_000L, 1_800L),
            new Event("lantern_evening", "Noite das lanternas",
                    "A praça recebe uma reunião tranquila ao cair da noite.",
                    "square", "Acender lanternas e socializar", 16_800L, 2_400L),
            new Event("caravan_arrival", "Chegada de caravana",
                    "Viajantes e mercadores chegam trazendo notícias e mercadorias.",
                    "market", "Receber viajantes e negociar", 6_000L, 2_400L)
    );

    private CommunityEventCalendar() { }

    public static Event forDay(String settlementId, long day) {
        if (settlementId == null || settlementId.isBlank()) {
            throw new IllegalArgumentException("Localidade precisa ter identificador");
        }
        if (day < 0L) throw new IllegalArgumentException("Dia não pode ser negativo");
        int offset = Math.floorMod(settlementId.hashCode(), WEEKLY_CYCLE.size());
        int index = (int) Math.floorMod(day + offset, WEEKLY_CYCLE.size());
        return WEEKLY_CYCLE.get(index);
    }

    /** Percentual de procura adicional provocado pelo evento local nas bancas. */
    public static int marketDemandMultiplierPercent(String settlementId, long day) {
        return switch (forDay(settlementId, day).id()) {
            case "market_day" -> 150;
            case "caravan_arrival" -> 175;
            case "harvest_feast" -> 200;
            case "craft_fair", "river_gathering" -> 125;
            case "public_assembly", "lantern_evening" -> 110;
            default -> 100;
        };
    }

    public static List<Event> cycle() {
        return WEEKLY_CYCLE;
    }

    public static int eventCount() {
        return WEEKLY_CYCLE.size();
    }
}
