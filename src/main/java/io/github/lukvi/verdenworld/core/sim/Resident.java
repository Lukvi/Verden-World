package io.github.lukvi.verdenworld.core.sim;

import java.util.List;

/**
 * Habitante. A posição é uma função pura da hora do dia e da rotina, então quem está longe
 * "vive" sem precisar de entidade carregada nem de processamento por tick.
 */
public record Resident(String id, String name, String locality, String occupation, List<Stop> routine) {
    /** A partir da hora 'hour', a pessoa vai para (e fica em) 'placeId'. */
    public record Stop(int hour, String placeId) { }
    public record State(double dx, double dz, Place destination, boolean walking) { }
    /** Blocos percorridos por hora de jogo (1 hora = 50 s reais, cerca de 2,5 blocos/s). */
    public static final double BLOCKS_PER_HOUR = 125;

    public State stateAt(double hour, PlaceRegistry places) {
        int i = routine.size() - 1;               // antes da primeira parada vale a última (dia anterior)
        for (int k = 0; k < routine.size(); k++) if (routine.get(k).hour() <= hour) i = k;
        Stop now = routine.get(i);
        Place to = places.get(now.placeId()), from = places.get(routine.get((i + routine.size() - 1) % routine.size()).placeId());
        // Cada habitante fica alguns blocos afastado do centro do lugar, para não se sobreporem.
        double ox = Math.floorMod(id.hashCode(), 7) - 3, oz = Math.floorMod(id.hashCode() / 7, 7) - 3;
        double elapsed = (hour - now.hour() + 24) % 24;
        double dist = Math.hypot(to.dx() - from.dx(), to.dz() - from.dz());
        double frac = dist == 0 ? 1 : Math.min(1, elapsed * BLOCKS_PER_HOUR / dist);
        return new State(from.dx() + (to.dx() - from.dx()) * frac + ox, from.dz() + (to.dz() - from.dz()) * frac + oz, to, frac < 1);
    }
}
