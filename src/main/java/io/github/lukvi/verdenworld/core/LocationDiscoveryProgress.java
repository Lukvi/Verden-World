package io.github.lukvi.verdenworld.core;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/** Registro imutável de localidades descobertas e do primeiro dia de visita. */
public final class LocationDiscoveryProgress {
    public static final int MAX_DISCOVERED_LOCATIONS = 512;
    private static final LocationDiscoveryProgress EMPTY = new LocationDiscoveryProgress(Map.of());
    private final Map<String, Long> discoveredDays;

    private LocationDiscoveryProgress(Map<String, Long> source) {
        this.discoveredDays = Collections.unmodifiableMap(new TreeMap<>(source));
    }

    public static LocationDiscoveryProgress empty() {
        return EMPTY;
    }

    /** Migração dos saves antigos, que guardavam somente os IDs descobertos. */
    public static LocationDiscoveryProgress fromLocationIds(String[] ids) {
        return fromLocationRecords(ids, new long[0]);
    }

    /** Restaura IDs e dias; dia zero significa descoberta anterior à versão do diário. */
    public static LocationDiscoveryProgress fromLocationRecords(String[] ids, long[] days) {
        if (ids == null || ids.length == 0) return EMPTY;
        String[] ordered = ids.clone();
        Arrays.sort(ordered, Comparator.nullsFirst(Comparator.naturalOrder()));
        Map<String, Long> restored = new TreeMap<>();
        for (String id : ordered) {
            if (!LocationDiscoveryPolicy.isValidLocationId(id) || restored.containsKey(id)) continue;
            int originalIndex = indexOf(ids, id);
            long day = days != null && originalIndex >= 0 && originalIndex < days.length
                    ? Math.max(0L, days[originalIndex]) : 0L;
            restored.put(id, day);
            if (restored.size() >= MAX_DISCOVERED_LOCATIONS) break;
        }
        return restored.isEmpty() ? EMPTY : new LocationDiscoveryProgress(restored);
    }

    private static int indexOf(String[] ids, String id) {
        for (int i = 0; i < ids.length; i++) if (id.equals(ids[i])) return i;
        return -1;
    }

    public boolean hasDiscovered(String locationId) {
        return LocationDiscoveryPolicy.isValidLocationId(locationId) && discoveredDays.containsKey(locationId);
    }

    public long firstDiscoveredDay(String locationId) {
        if (!LocationDiscoveryPolicy.isValidLocationId(locationId)) return 0L;
        return discoveredDays.getOrDefault(locationId, 0L);
    }

    public LocationDiscoveryProgress discovering(String locationId) {
        return discovering(locationId, 0L);
    }

    public LocationDiscoveryProgress discovering(String locationId, long worldDay) {
        if (!LocationDiscoveryPolicy.isValidLocationId(locationId)
                || discoveredDays.containsKey(locationId)
                || discoveredDays.size() >= MAX_DISCOVERED_LOCATIONS) return this;
        Map<String, Long> next = new TreeMap<>(discoveredDays);
        next.put(locationId, Math.max(0L, worldDay));
        return new LocationDiscoveryProgress(next);
    }

    /** IDs mais recentemente descobertos primeiro; descobertas antigas sem data ficam no fim. */
    public String[] recentlyDiscovered(int limit) {
        if (limit <= 0 || discoveredDays.isEmpty()) return new String[0];
        return discoveredDays.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry::getKey))
                .limit(limit)
                .map(Map.Entry::getKey)
                .toArray(String[]::new);
    }

    public int discoveredCount() {
        return discoveredDays.size();
    }

    public String[] toArray() {
        return discoveredDays.keySet().toArray(String[]::new);
    }

    public long[] daysArray() {
        return discoveredDays.values().stream().mapToLong(Long::longValue).toArray();
    }
}
