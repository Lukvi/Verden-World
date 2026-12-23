package io.github.lukvi.verdenworld.core;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Projeta a situação dos habitantes a partir do relógio do mundo.
 *
 * A projeção é calculada sob demanda: habitantes distantes não precisam ser
 * entidades carregadas nem receber ticks individuais. Não altera os perfis e
 * não inventa deslocamentos durante lacunas da agenda.
 */
public final class PopulationSimulation {
    private PopulationSimulation() { }

    public record InhabitantState(
            String inhabitantId,
            int minuteOfDay,
            DailyRoutine.Activity activity,
            String locationId
    ) { }

    /**
     * Calcula o estado de todos os perfis para o horário atual do dia Minecraft.
     * O tick 0 do Minecraft equivale a 06:00, conforme VerdenCalendar.
     */
    public static Map<String, InhabitantState> snapshot(
            PopulationDirectory population,
            long dayTimeTicks
    ) {
        Objects.requireNonNull(population, "population");
        int minute = VerdenCalendar.minuteOfDayAtDayTicks(dayTimeTicks);
        Map<String, InhabitantState> states = new TreeMap<>();
        for (InhabitantProfile profile : population.all()) {
            states.put(profile.id(), stateAt(profile, minute));
        }
        return Collections.unmodifiableMap(states);
    }

    /** Calcula somente os habitantes residentes numa localidade. */
    public static Map<String, InhabitantState> residentsSnapshot(
            PopulationDirectory population,
            String locationId,
            long dayTimeTicks
    ) {
        Objects.requireNonNull(population, "population");
        Objects.requireNonNull(locationId, "locationId");
        int minute = VerdenCalendar.minuteOfDayAtDayTicks(dayTimeTicks);
        Map<String, InhabitantState> states = new TreeMap<>();
        for (InhabitantProfile profile : population.residentsOf(locationId)) {
            states.put(profile.id(), stateAt(profile, minute));
        }
        return Collections.unmodifiableMap(states);
    }

    public static InhabitantState stateAt(InhabitantProfile profile, int minuteOfDay) {
        Objects.requireNonNull(profile, "profile");
        int minute = Math.floorMod(minuteOfDay, DailyRoutine.MINUTES_PER_DAY);
        DailyRoutine.Segment segment = profile.routine().segmentAt(minute);
        if (segment == null) {
            // Uma lacuna significa agenda não definida, não uma ordem para ir para casa.
            return new InhabitantState(profile.id(), minute, null, null);
        }

        String location = segment.destinationId();
        if (location == null) {
            location = switch (segment.activity()) {
                case HOME -> profile.homeLocationId();
                case WORK -> profile.workLocationId();
                default -> null;
            };
        }
        return new InhabitantState(profile.id(), minute, segment.activity(), location);
    }
}
