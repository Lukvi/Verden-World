package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Estoques persistentes produzidos, consumidos e transportados entre assentamentos. */
public final class RegionalEconomyState extends PersistentState {
    private static final String SAVE_ID = "verden_regional_economy";
    private static final Type<RegionalEconomyState> TYPE =
            new Type<>(RegionalEconomyState::new, RegionalEconomyState::fromNbt, null);
    private final Map<String, Map<String, Integer>> stocks = new HashMap<>();
    private final List<PendingShipment> pendingShipments = new ArrayList<>();
    private long nextShipmentId = 1L;
    private long lastSimulatedDay;

    private record PendingShipment(long id, String from, String to, String itemId, int quantity, long arrivalDay) { }

    /** Reserva a carga na origem e agenda sua chegada; nunca teletransporta estoque. */
    public int scheduleTransfer(String from, String to, String itemId, int requested, long arrivalDay) {
        if (from == null || to == null || from.equals(to) || itemId == null || requested <= 0 || arrivalDay <= lastSimulatedDay)
            return 0;
        int available = stock(from, itemId);
        int capacity = 100000 - stock(to, itemId) - pendingShipments.stream()
                .filter(p -> p.to().equals(to) && p.itemId().equals(itemId)).mapToInt(PendingShipment::quantity).sum();
        int moved = Math.min(requested, Math.min(available, Math.max(0, capacity)));
        if (moved <= 0) return 0;
        apply(from, itemId, -moved);
        pendingShipments.add(new PendingShipment(nextShipmentId++, from, to, itemId, moved, arrivalDay));
        markDirty();
        return moved;
    }

    /** Entrega somente remessas cujo tempo de viagem terminou. Capacidade excedente fica em trânsito. */
    public int deliverArrivals(long day) {
        int delivered = 0;
        List<PendingShipment> deferred = new ArrayList<>();
        Iterator<PendingShipment> iterator = pendingShipments.iterator();
        while (iterator.hasNext()) {
            PendingShipment shipment = iterator.next();
            if (shipment.arrivalDay() > day) continue;
            int room = Math.max(0, 100000 - stock(shipment.to(), shipment.itemId()));
            int amount = Math.min(room, shipment.quantity());
            if (amount > 0) {
                apply(shipment.to(), shipment.itemId(), amount);
                delivered += amount;
            }
            iterator.remove();
            if (amount < shipment.quantity()) {
                deferred.add(new PendingShipment(shipment.id(), shipment.from(), shipment.to(),
                        shipment.itemId(), shipment.quantity() - amount, day + 1));
            }
        }
        pendingShipments.addAll(deferred);
        if (delivered > 0 || !deferred.isEmpty()) markDirty();
        return delivered;
    }

    public int pendingShipmentCount() { return pendingShipments.size(); }

    public static RegionalEconomyState get(ServerWorld world) {
        ServerWorld overworld = world.getServer().getOverworld();
        return overworld.getPersistentStateManager().getOrCreate(TYPE, SAVE_ID);
    }

    public long lastSimulatedDay() { return lastSimulatedDay; }

    public boolean beginDay(long day) {
        if (day < 1 || day <= lastSimulatedDay) return false;
        lastSimulatedDay = day;
        markDirty();
        return true;
    }

    public int stock(String settlementId, String itemId) {
        return stocks.getOrDefault(settlementId, Map.of()).getOrDefault(itemId, 0);
    }

    public void apply(String settlementId, String itemId, int delta) {
        if (settlementId == null || settlementId.isBlank() || itemId == null || itemId.isBlank()) return;
        Map<String, Integer> local = stocks.computeIfAbsent(settlementId, ignored -> new HashMap<>());
        int next = Math.max(0, Math.min(100000, local.getOrDefault(itemId, 0) + delta));
        local.put(itemId, next);
        markDirty();
    }

    /** Transfere estoque sem criar ou destruir mercadoria, respeitando o limite de armazenamento. */
    public int transfer(String from, String to, String itemId, int requested) {
        if (from == null || to == null || from.equals(to) || itemId == null || requested <= 0) return 0;
        int available = stock(from, itemId);
        int capacity = 100000 - stock(to, itemId);
        int moved = Math.min(requested, Math.min(available, capacity));
        if (moved <= 0) return 0;
        apply(from, itemId, -moved);
        apply(to, itemId, moved);
        return moved;
    }

    public Map<String, Integer> snapshot(String settlementId) {
        return Map.copyOf(stocks.getOrDefault(settlementId, Map.of()));
    }

    public Map<String, Map<String, Integer>> snapshotAll() {
        Map<String, Map<String, Integer>> copy = new HashMap<>();
        stocks.forEach((settlement, goods) -> copy.put(settlement, Map.copyOf(goods)));
        return Map.copyOf(copy);
    }

    private static RegionalEconomyState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        RegionalEconomyState state = new RegionalEconomyState();
        state.lastSimulatedDay = Math.max(0L, nbt.getLong("last_simulated_day"));
        state.nextShipmentId = Math.max(1L, nbt.getLong("next_shipment_id"));
        NbtCompound pending = nbt.getCompound("pending_shipments");
        int pendingCount = Math.max(0, Math.min(10000, pending.getInt("count")));
        for (int i = 0; i < pendingCount; i++) {
            NbtCompound entry = pending.getCompound("entry_" + i);
            String from = entry.getString("from"), to = entry.getString("to"), item = entry.getString("item");
            int quantity = entry.getInt("quantity");
            long arrival = entry.getLong("arrival_day"), id = entry.getLong("id");
            if (!from.isBlank() && !to.isBlank() && !item.isBlank() && quantity > 0 && arrival > 0) {
                state.pendingShipments.add(new PendingShipment(id, from, to, item, quantity, arrival));
                state.nextShipmentId = Math.max(state.nextShipmentId, id + 1);
            }
        }
        NbtCompound saved = nbt.getCompound("stocks");
        for (String settlement : saved.getKeys()) {
            NbtCompound goods = saved.getCompound(settlement);
            Map<String, Integer> local = new HashMap<>();
            for (String item : goods.getKeys()) {
                int amount = goods.getInt(item);
                if (amount > 0) local.put(item, Math.min(100000, amount));
            }
            if (!local.isEmpty()) state.stocks.put(settlement, local);
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        nbt.putLong("last_simulated_day", lastSimulatedDay);
        nbt.putLong("next_shipment_id", nextShipmentId);
        NbtCompound pending = new NbtCompound();
        pending.putInt("count", pendingShipments.size());
        for (int i = 0; i < pendingShipments.size(); i++) {
            PendingShipment shipment = pendingShipments.get(i);
            NbtCompound entry = new NbtCompound();
            entry.putLong("id", shipment.id()); entry.putString("from", shipment.from());
            entry.putString("to", shipment.to()); entry.putString("item", shipment.itemId());
            entry.putInt("quantity", shipment.quantity()); entry.putLong("arrival_day", shipment.arrivalDay());
            pending.put("entry_" + i, entry);
        }
        nbt.put("pending_shipments", pending);
        NbtCompound saved = new NbtCompound();
        stocks.forEach((settlement, goods) -> {
            NbtCompound local = new NbtCompound();
            goods.forEach(local::putInt);
            saved.put(settlement, local);
        });
        nbt.put("stocks", saved);
        return nbt;
    }
}
