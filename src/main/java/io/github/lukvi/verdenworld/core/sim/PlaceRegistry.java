package io.github.lukvi.verdenworld.core.sim;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Registro de lugares e habitantes. Linhas "a|b|c"; '#' é comentário. Uma linha com id repetido substitui a anterior. */
public final class PlaceRegistry {
    private final Map<String, Place> places = new LinkedHashMap<>();
    private final Map<String, Resident> residents = new LinkedHashMap<>();
    /** Problemas encontrados nas linhas (a linha é ignorada). */
    public final List<String> errors = new ArrayList<>();

    public Place get(String id) { return places.get(id); }
    public Collection<Place> places() { return places.values(); }
    public Collection<Resident> residents() { return residents.values(); }

    /** id|nome|tipo|localidade|distrito|dx|dz|CANON ou PROVISORIO|FIXA ou PROVISORIA|nota */
    public void loadPlaces(List<String> lines) {
        for (String line : lines) {
            if (line.isBlank() || line.startsWith("#")) continue;
            try {
                String[] f = line.split("\\|", -1);
                if (f.length != 10) throw new IllegalArgumentException("esperados 10 campos");
                places.put(f[0], new Place(f[0], f[1], Place.Type.valueOf(f[2]), f[3], f[4], Integer.parseInt(f[5]), Integer.parseInt(f[6]),
                        f[7].equals("CANON"), !f[8].equals("FIXA"), f[9]));
            } catch (RuntimeException e) { errors.add("lugar ignorado: " + line + " (" + e.getMessage() + ")"); }
        }
    }
    /** id|nome|localidade|ocupação|hora:lugar,hora:lugar (horas crescentes) */
    public void loadResidents(List<String> lines) {
        for (String line : lines) {
            if (line.isBlank() || line.startsWith("#")) continue;
            try {
                String[] f = line.split("\\|", -1);
                if (f.length != 5) throw new IllegalArgumentException("esperados 5 campos");
                List<Resident.Stop> stops = new ArrayList<>();
                int last = -1;
                for (String s : f[4].split(",")) {
                    String[] p = s.split(":");
                    int h = Integer.parseInt(p[0].trim());
                    if (h <= last || h > 23) throw new IllegalArgumentException("horas fora de ordem");
                    Place place = places.get(p[1].trim());
                    if (place == null || !place.locality().equals(f[2])) throw new IllegalArgumentException("lugar desconhecido " + p[1]);
                    stops.add(new Resident.Stop(h, place.id()));
                    last = h;
                }
                for (int k = 0; k < stops.size(); k++) {   // cada trajeto precisa caber até a parada seguinte
                    Resident.Stop a = stops.get(k), b = stops.get((k + 1) % stops.size());
                    Place from = places.get(stops.get((k + stops.size() - 1) % stops.size()).placeId()), to = places.get(a.placeId());
                    int hours = (b.hour() - a.hour() + 23) % 24 + 1;
                    if (Math.hypot(to.dx() - from.dx(), to.dz() - from.dz()) > hours * Resident.BLOCKS_PER_HOUR)
                        throw new IllegalArgumentException("não dá tempo de chegar em " + to.id());
                }
                residents.put(f[0], new Resident(f[0], f[1], f[2], f[3], List.copyOf(stops)));
            } catch (RuntimeException e) { errors.add("habitante ignorado: " + line + " (" + e.getMessage() + ")"); }
        }
    }
}
