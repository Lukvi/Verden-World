package io.github.lukvi.verdenworld.core;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

/** Registro imutável de localidades nomeadas já descobertas por jogador. */
public final class LocationDiscoveryProgress {
    public static final int MAX_DISCOVERED_LOCATIONS = 512;
    private static final LocationDiscoveryProgress EMPTY = new LocationDiscoveryProgress(Set.of());
    private final Set<String> discovered;

    private LocationDiscoveryProgress(Set<String> source) {
        this.discovered = Collections.unmodifiableSet(new TreeSet<>(source));
    }

    public static LocationDiscoveryProgress empty() {
        return EMPTY;
    }

    public static LocationDiscoveryProgress fromLocationIds(String[] ids) {
        if (ids == null || ids.length == 0) return EMPTY;
        String[] ordered = ids.clone();
        Arrays.sort(ordered, java.util.Comparator.nullsFirst(java.util.Comparator.naturalOrder()));
        Set<String> restored = new TreeSet<>();
        for (String id : ordered) {
            if (!LocationDiscoveryPolicy.isValidLocationId(id)) continue;
            restored.add(id);
            if (restored.size() >= MAX_DISCOVERED_LOCATIONS) break;
        }
        return restored.isEmpty() ? EMPTY : new LocationDiscoveryProgress(restored);
    }

    public boolean hasDiscovered(String locationId) {
        return LocationDiscoveryPolicy.isValidLocationId(locationId) && discovered.contains(locationId);
    }

    public LocationDiscoveryProgress discovering(String locationId) {
        if (!LocationDiscoveryPolicy.isValidLocationId(locationId)
                || discovered.contains(locationId)
                || discovered.size() >= MAX_DISCOVERED_LOCATIONS) return this;
        Set<String> next = new TreeSet<>(discovered);
        next.add(locationId);
        return new LocationDiscoveryProgress(next);
    }

    public int discoveredCount() {
        return discovered.size();
    }

    public String[] toArray() {
        return discovered.toArray(String[]::new);
    }
}
