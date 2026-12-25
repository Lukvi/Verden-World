package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Um encargo ativo por jogador, salvo no Overworld. */
public final class ErrandState extends PersistentState {
    private static final String SAVE_ID = "verden_errands";
    private static final Type<ErrandState> TYPE = new Type<>(ErrandState::new, ErrandState::fromNbt, null);

    public record Active(UUID giver, String settlement, String itemId, int amount, int monters, int experience) { }

    private final Map<UUID, Active> active = new HashMap<>();
    /** Moradores que já tiveram um encargo concluído por este jogador no dia guardado. */
    private final Map<UUID, Set<UUID>> done = new HashMap<>();
    private long doneDay = -1;

    public static ErrandState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, SAVE_ID);
    }

    public Active active(UUID player) { return active.get(player); }

    public void accept(UUID player, Active errand) { active.put(player, errand); markDirty(); }

    public void abandon(UUID player) { if (active.remove(player) != null) markDirty(); }

    public boolean doneToday(UUID player, UUID giver, long day) {
        return doneDay == day && done.getOrDefault(player, Set.of()).contains(giver);
    }

    public void complete(UUID player, long day) {
        Active errand = active.remove(player);
        if (errand == null) return;
        if (doneDay != day) { done.clear(); doneDay = day; }
        done.computeIfAbsent(player, ignored -> new HashSet<>()).add(errand.giver());
        markDirty();
    }

    private static ErrandState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        ErrandState state = new ErrandState();
        state.doneDay = nbt.getLong("done_day");
        NbtCompound players = nbt.getCompound("players");
        for (String key : players.getKeys()) {
            try {
                UUID id = UUID.fromString(key);
                NbtCompound saved = players.getCompound(key);
                if (saved.containsUuid("giver")) {
                    state.active.put(id, new Active(saved.getUuid("giver"), saved.getString("settlement"),
                            saved.getString("item"), saved.getInt("amount"), saved.getInt("monters"),
                            saved.getInt("experience")));
                }
                NbtCompound completed = saved.getCompound("done");
                for (String giver : completed.getKeys()) {
                    state.done.computeIfAbsent(id, ignored -> new HashSet<>()).add(UUID.fromString(giver));
                }
            } catch (IllegalArgumentException ignored) { }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        nbt.putLong("done_day", doneDay);
        NbtCompound players = new NbtCompound();
        Set<UUID> ids = new HashSet<>(active.keySet());
        ids.addAll(done.keySet());
        for (UUID id : ids) {
            NbtCompound saved = new NbtCompound();
            Active errand = active.get(id);
            if (errand != null) {
                saved.putUuid("giver", errand.giver());
                saved.putString("settlement", errand.settlement());
                saved.putString("item", errand.itemId());
                saved.putInt("amount", errand.amount());
                saved.putInt("monters", errand.monters());
                saved.putInt("experience", errand.experience());
            }
            NbtCompound completed = new NbtCompound();
            for (UUID giver : done.getOrDefault(id, Set.of())) completed.putBoolean(giver.toString(), true);
            saved.put("done", completed);
            players.put(id.toString(), saved);
        }
        nbt.put("players", players);
        return nbt;
    }
}
