package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Comparator;

/** Viagens físicas entre assentamentos, persistidas independentemente dos chunks carregados. */
public final class TransportJourneyState extends PersistentState {
    private static final String SAVE_ID = "verden_transport_journeys";
    private static final int MAX_JOURNEYS = 10000;
    private static final Type<TransportJourneyState> TYPE =
            new Type<>(TransportJourneyState::new, TransportJourneyState::fromNbt, null);

    public record Journey(long id, String kind, String origin, String destination,
                          long departureDay, long arrivalDay, String status, List<String> passengerProfileIds,
                          Map<String, Integer> cargo) {
        public Journey {
            passengerProfileIds = List.copyOf(passengerProfileIds);
            cargo = Map.copyOf(cargo);
        }
    }

    private final Map<Long, Journey> journeys = new HashMap<>();
    private long nextId = 1L;

    public static TransportJourneyState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, SAVE_ID);
    }

    public boolean canSchedule() {
        return journeys.size() < MAX_JOURNEYS
                || journeys.values().stream().anyMatch(journey -> "MATERIALIZED".equals(journey.status()));
    }

    public long schedule(String kind, String origin, String destination, long departureDay,
                         long arrivalDay, List<String> passengerProfileIds, Map<String, Integer> cargo) {
        if (kind == null || origin == null || destination == null || origin.equals(destination)
                || departureDay < 1 || arrivalDay <= departureDay) return 0L;
        while (journeys.size() >= MAX_JOURNEYS) {
            Long oldestMaterialized = journeys.values().stream()
                    .filter(journey -> "MATERIALIZED".equals(journey.status()))
                    .min(Comparator.comparingLong(Journey::id))
                    .map(Journey::id).orElse(null);
            if (oldestMaterialized == null) return 0L;
            journeys.remove(oldestMaterialized);
        }
        long id = nextId++;
        Map<String, Integer> safeCargo = new HashMap<>();
        if (cargo != null) cargo.forEach((item, count) -> {
            if (item != null && !item.isBlank() && count != null && count > 0)
                safeCargo.put(item, Math.min(4096, count));
        });
        List<String> safePassengers = passengerProfileIds == null ? List.of()
                : passengerProfileIds.stream().filter(profile -> profile != null && !profile.isBlank())
                .distinct().limit(16).toList();
        journeys.put(id, new Journey(id, kind, origin, destination, departureDay,
                arrivalDay, "IN_TRANSIT", safePassengers, safeCargo));
        markDirty();
        return id;
    }

    /** Atualiza viagens mesmo quando nenhum dos veículos ou assentamentos está carregado. */
    public int advance(long day) {
        int arrived = 0;
        for (Map.Entry<Long, Journey> entry : new ArrayList<>(journeys.entrySet())) {
            Journey journey = entry.getValue();
            if (!"IN_TRANSIT".equals(journey.status()) || journey.arrivalDay() > day) continue;
            journeys.put(entry.getKey(), new Journey(journey.id(), journey.kind(), journey.origin(),
                    journey.destination(), journey.departureDay(), journey.arrivalDay(), "ARRIVED", journey.passengerProfileIds(), journey.cargo()));
            arrived++;
        }
        if (arrived > 0) markDirty();
        return arrived;
    }

    public List<Journey> arrivals() {
        return journeys.values().stream().filter(j -> "ARRIVED".equals(j.status()))
                .sorted(java.util.Comparator.comparingLong(Journey::arrivalDay).thenComparingLong(Journey::id))
                .toList();
    }

    public Journey get(long id) { return journeys.get(id); }

    public void markMaterialized(long id) {
        Journey journey = journeys.get(id);
        if (journey == null || !"ARRIVED".equals(journey.status())) return;
        journeys.put(id, new Journey(journey.id(), journey.kind(), journey.origin(), journey.destination(),
                journey.departureDay(), journey.arrivalDay(), "MATERIALIZED", journey.passengerProfileIds(), journey.cargo()));
        markDirty();
    }

    public boolean hasArrived(long id) {
        Journey journey = journeys.get(id);
        return journey != null && !"IN_TRANSIT".equals(journey.status());
    }

    public int inTransitCount() {
        return (int) journeys.values().stream().filter(j -> "IN_TRANSIT".equals(j.status())).count();
    }

    private static TransportJourneyState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        TransportJourneyState state = new TransportJourneyState();
        state.nextId = Math.max(1L, nbt.getLong("next_id"));
        int count = Math.max(0, Math.min(10000, nbt.getInt("count")));
        for (int i = 0; i < count; i++) {
            NbtCompound entry = nbt.getCompound("journey_" + i);
            long id = entry.getLong("id");
            String kind = entry.getString("kind"), origin = entry.getString("origin");
            String destination = entry.getString("destination"), status = entry.getString("status");
            List<String> passengerProfileIds = new ArrayList<>();
            int passengerCount = Math.max(0, Math.min(16, entry.getInt("passenger_count")));
            for (int passengerIndex = 0; passengerIndex < passengerCount; passengerIndex++) {
                String profileId = entry.getString("passenger_" + passengerIndex);
                if (!profileId.isBlank()) passengerProfileIds.add(profileId);
            }
            // Migração dos saves criados antes da lista de passageiros.
            if (passengerProfileIds.isEmpty()) {
                String legacyPassenger = entry.getString("passenger_profile");
                if (!legacyPassenger.isBlank()) passengerProfileIds.add(legacyPassenger);
            }
            long departure = entry.getLong("departure_day"), arrival = entry.getLong("arrival_day");
            if (id <= 0 || kind.isBlank() || origin.isBlank() || destination.isBlank()
                    || departure < 1 || arrival <= departure
                    || !(status.equals("IN_TRANSIT") || status.equals("ARRIVED") || status.equals("MATERIALIZED"))) continue;
            Map<String, Integer> cargo = new HashMap<>();
            NbtCompound goods = entry.getCompound("cargo");
            for (String item : goods.getKeys()) {
                int amount = goods.getInt(item);
                if (amount > 0) cargo.put(item, Math.min(4096, amount));
            }
            state.journeys.put(id, new Journey(id, kind, origin, destination, departure, arrival, status, passengerProfileIds, cargo));
            state.nextId = Math.max(state.nextId, id + 1);
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        nbt.putLong("next_id", nextId);
        nbt.putInt("count", journeys.size());
        int index = 0;
        for (Journey journey : journeys.values().stream().sorted(Comparator.comparingLong(Journey::id)).toList()) {
            NbtCompound entry = new NbtCompound();
            entry.putLong("id", journey.id());
            entry.putString("kind", journey.kind());
            entry.putString("origin", journey.origin());
            entry.putString("destination", journey.destination());
            entry.putLong("departure_day", journey.departureDay());
            entry.putLong("arrival_day", journey.arrivalDay());
            entry.putString("status", journey.status());
            entry.putInt("passenger_count", journey.passengerProfileIds().size());
            for (int passengerIndex = 0; passengerIndex < journey.passengerProfileIds().size(); passengerIndex++)
                entry.putString("passenger_" + passengerIndex, journey.passengerProfileIds().get(passengerIndex));
            NbtCompound cargo = new NbtCompound();
            journey.cargo().forEach(cargo::putInt);
            entry.put("cargo", cargo);
            nbt.put("journey_" + index++, entry);
        }
        return nbt;
    }
}
