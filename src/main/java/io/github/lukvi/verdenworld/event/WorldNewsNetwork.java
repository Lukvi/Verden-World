package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.WorldEvent;
import io.github.lukvi.verdenworld.core.WorldNewsDelivery;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Simula a circulação de notícias por rotas comerciais e viajantes.
 * Os prazos são adaptações de gameplay: 35 km por dia de viagem.
 * Não cria eventos canônicos nem teletransporta informação entre regiões.
 */
public final class WorldNewsNetwork {
    private static final double BLOCKS_PER_DAY = 35_000.0;
    private WorldNewsNetwork() { }

    private record RegionCenter(double x, double z, boolean coastal) { }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Soma o prazo sem overflow: uma notícia extremamente antiga ou um mundo
     * com relógio próximo do limite não pode interromper o tick de eventos.
     */
    /**
     * Notícias sobre eventos futuros só começam a viajar quando o evento
     * efetivamente começa. Eventos já iniciados podem ser noticiados no dia
     * da publicação administrativa.
     */
    public static long departureDay(long publishedDay, long eventStartDay) {
        if (publishedDay < 1 || eventStartDay < 1)
            throw new IllegalArgumentException("Dia de publicação ou início inválido");
        return Math.max(publishedDay, eventStartDay);
    }

    public static long arrivalDay(long departureDay, int travelDays) {
        if (departureDay < 1) throw new IllegalArgumentException("Dia de partida inválido");
        long duration = Math.max(1L, travelDays);
        return departureDay > Long.MAX_VALUE - duration
                ? Long.MAX_VALUE : departureDay + duration;
    }

    public static List<WorldNewsDelivery> dispatch(WorldEvent event, List<Location> locations, long departureDay) {
        if (event == null || locations == null || departureDay < 1) throw new IllegalArgumentException("Dados de viagem inválidos");
        // A rede nunca pode transportar informação antes do acontecimento existir.
        departureDay = departureDay(departureDay, event.startDay());
        // A rede nunca antecipa o início do acontecimento, mesmo que um chamador
        // passe por engano o dia de publicação de um evento futuro.
        long effectiveDepartureDay = departureDay(departureDay, event.startDay());
        Map<String, double[]> sums = new HashMap<>();
        Map<String, Boolean> coastal = new HashMap<>();
        Map<String, Integer> counts = new HashMap<>();
        for (Location location : locations) {
            if (location == null || location.pending || location.region == null || location.region.isBlank()
                    || !Double.isFinite(location.x) || !Double.isFinite(location.z)) continue;
            String region = normalize(location.region);
            double[] sum = sums.computeIfAbsent(region, ignored -> new double[2]);
            sum[0] += location.x;
            sum[1] += location.z;
            counts.merge(region, 1, Integer::sum);
            String kind = normalize(location.kind);
            if (kind.contains("porto") || kind.contains("ilha"))
                coastal.put(region, true);
        }
        Map<String, RegionCenter> centers = new HashMap<>();
        sums.forEach((region, sum) -> {
            int count = counts.get(region);
            centers.put(region, new RegionCenter(sum[0] / count, sum[1] / count, coastal.getOrDefault(region, false)));
        });

        String origin = normalize(event.regionId());
        if (origin.isBlank()) return List.of();
        RegionCenter from = centers.get(origin);
        if (from == null) return List.of();
        List<WorldNewsDelivery> deliveries = new ArrayList<>();
        for (Map.Entry<String, RegionCenter> entry : centers.entrySet()) {
            String destination = entry.getKey();
            if (destination.equals(origin)) continue;
            RegionCenter to = entry.getValue();
            double distance = Math.hypot(to.x - from.x, to.z - from.z);
            int travelDays = Math.max(1, (int) Math.ceil(distance / BLOCKS_PER_DAY));
            long arrivalDay = arrivalDay(effectiveDepartureDay, travelDays);
            String carrier = (from.coastal && to.coastal) ? "navio mercante"
                    : (distance > 140_000.0 ? "viajantes de longa distância" : "caravana mercante");
            deliveries.add(new WorldNewsDelivery(event.id(), destination, arrivalDay, carrier));
        }
        deliveries.sort(java.util.Comparator.comparingLong(WorldNewsDelivery::arrivalDay)
                .thenComparing(WorldNewsDelivery::regionId));
        return List.copyOf(deliveries);
    }
}
