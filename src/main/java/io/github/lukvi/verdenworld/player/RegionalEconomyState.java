package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;

/** Estoques persistentes produzidos, consumidos e transportados entre assentamentos. */
public final class RegionalEconomyState extends PersistentState {
    private static final String SAVE_ID = "verden_regional_economy";
    private static final Type<RegionalEconomyState> TYPE =
            new Type<>(RegionalEconomyState::new, RegionalEconomyState::fromNbt, null);
    private final Map<String, Map<String, Integer>> stocks = new HashMap<>();
    private long lastSimulatedDay;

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
