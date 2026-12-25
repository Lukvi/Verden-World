package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Agenda diária reutilizável para habitantes e serviços.
 *
 * Os horários são minutos desde 00:00, com início inclusivo e fim exclusivo.
 * A classe não define profissões, costumes ou horários canônicos: cada perfil
 * futuro fornecerá sua própria agenda. Uma agenda vazia é válida.
 */
public final class DailyRoutine {
    public static final int MINUTES_PER_DAY = 24 * 60;
    public static final int MINECRAFT_DAY_TICKS = 24_000;

    public enum Activity {
        HOME,
        WORK,
        SOCIAL,
        SHOPPING,
        TRAVEL,
        REST,
        OTHER
    }

    public record Segment(int startMinute, int endMinute, Activity activity, String destinationId) {
        public Segment {
            if (startMinute < 0 || startMinute >= MINUTES_PER_DAY)
                throw new IllegalArgumentException("Início fora do dia: " + startMinute);
            if (endMinute <= startMinute || endMinute > MINUTES_PER_DAY)
                throw new IllegalArgumentException("Fim inválido: " + endMinute);
            Objects.requireNonNull(activity, "activity");
            if (destinationId != null && destinationId.isBlank())
                throw new IllegalArgumentException("Destino não pode ser vazio");
        }

        public boolean contains(int minuteOfDay) {
            int minute = Math.floorMod(minuteOfDay, MINUTES_PER_DAY);
            return minute >= startMinute && minute < endMinute;
        }
    }

    private final List<Segment> segments;

    public DailyRoutine(List<Segment> segments) {
        Objects.requireNonNull(segments, "segments");
        List<Segment> sorted = new ArrayList<>(segments);
        for (Segment segment : sorted) Objects.requireNonNull(segment, "segment");
        sorted.sort(Comparator.comparingInt(Segment::startMinute));

        int previousEnd = -1;
        for (Segment segment : sorted) {
            if (segment.startMinute() < previousEnd)
                throw new IllegalArgumentException("Segmentos de rotina não podem se sobrepor");
            previousEnd = segment.endMinute();
        }
        this.segments = List.copyOf(sorted);
    }

    /** Converte o relógio de 24.000 ticks do Minecraft em minutos locais normalizados. */
    public static int minuteOfDay(long worldTimeOfDay) {
        long ticks = Math.floorMod(worldTimeOfDay, (long) MINECRAFT_DAY_TICKS);
        return (int) (ticks * MINUTES_PER_DAY / MINECRAFT_DAY_TICKS);
    }

    public static DailyRoutine empty() {
        return new DailyRoutine(List.of());
    }

    public List<Segment> segments() {
        return segments;
    }

    /** Retorna null quando o perfil não possui atividade definida naquele horário. */
    public Segment segmentAt(int minuteOfDay) {
        int minute = Math.floorMod(minuteOfDay, MINUTES_PER_DAY);
        int low = 0;
        int high = segments.size() - 1;

        // Busca binária: consultas continuam rápidas mesmo em agendas detalhadas.
        while (low <= high) {
            int middle = (low + high) >>> 1;
            Segment segment = segments.get(middle);
            if (minute < segment.startMinute()) {
                high = middle - 1;
            } else if (minute >= segment.endMinute()) {
                low = middle + 1;
            } else {
                return segment;
            }
        }
        return null;
    }

    public Activity activityAt(int minuteOfDay) {
        Segment segment = segmentAt(minuteOfDay);
        return segment == null ? null : segment.activity();
    }

    public String destinationAt(int minuteOfDay) {
        Segment segment = segmentAt(minuteOfDay);
        return segment == null ? null : segment.destinationId();
    }
}
