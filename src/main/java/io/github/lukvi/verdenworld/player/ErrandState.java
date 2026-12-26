package io.github.lukvi.verdenworld.player;

import io.github.lukvi.verdenworld.core.QuestPolicy;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Encargos ativos de cada jogador, salvos no Overworld. */
public final class ErrandState extends PersistentState {
    private static final String SAVE_ID = "verden_errands";
    private static final Type<ErrandState> TYPE = new Type<>(ErrandState::new, ErrandState::fromNbt, null);

    public record Active(UUID giver, String settlement, String kind, String itemId, String target,
                         int amount, int progress, int monters, int experience) {
        /** Para onde o jogador precisa ir para concluir. */
        public String destination() { return QuestPolicy.DELIVERY.equals(kind) ? target : settlement; }

        public Active advanced() {
            return new Active(giver, settlement, kind, itemId, target, amount,
                    Math.min(amount, progress + 1), monters, experience);
        }
    }

    private final Map<UUID, List<Active>> active = new HashMap<>();
    /** Moradores que já tiveram um encargo concluído por este jogador no dia guardado. */
    private final Map<UUID, Set<UUID>> done = new HashMap<>();
    private long doneDay = -1;

    public static ErrandState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, SAVE_ID);
    }

    public List<Active> active(UUID player) { return List.copyOf(active.getOrDefault(player, List.of())); }

    public Active from(UUID player, UUID giver) {
        return active(player).stream().filter(errand -> errand.giver().equals(giver)).findFirst().orElse(null);
    }

    public void accept(UUID player, Active errand) {
        active.computeIfAbsent(player, ignored -> new ArrayList<>()).add(errand);
        markDirty();
    }

    public void abandon(UUID player, UUID giver) {
        List<Active> list = active.get(player);
        if (list != null && list.removeIf(errand -> errand.giver().equals(giver))) markDirty();
    }

    public void update(UUID player, Active old, Active updated) {
        List<Active> list = active.get(player);
        int index = list == null ? -1 : list.indexOf(old);
        if (index < 0) return;
        list.set(index, updated);
        markDirty();
    }

    public boolean doneToday(UUID player, UUID giver, long day) {
        return doneDay == day && done.getOrDefault(player, Set.of()).contains(giver);
    }

    public void complete(UUID player, Active errand, long day) {
        List<Active> list = active.get(player);
        if (list == null || !list.remove(errand)) return;
        if (doneDay != day) { done.clear(); doneDay = day; }
        done.computeIfAbsent(player, ignored -> new HashSet<>()).add(errand.giver());
        markDirty();
    }

    private static Active read(NbtCompound saved) {
        String kind = saved.getString("kind");
        return new Active(saved.getUuid("giver"), saved.getString("settlement"),
                kind.isEmpty() ? QuestPolicy.FETCH : kind, saved.getString("item"), saved.getString("target"),
                saved.getInt("amount"), saved.getInt("progress"), saved.getInt("monters"),
                saved.getInt("experience"));
    }

    private static ErrandState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        ErrandState state = new ErrandState();
        state.doneDay = nbt.getLong("done_day");
        NbtCompound players = nbt.getCompound("players");
        for (String key : players.getKeys()) {
            try {
                UUID id = UUID.fromString(key);
                NbtCompound saved = players.getCompound(key);
                List<Active> list = new ArrayList<>();
                // Mundos antigos guardavam um único encargo direto no jogador.
                if (saved.containsUuid("giver")) list.add(read(saved));
                NbtList errands = saved.getList("errands", NbtElement.COMPOUND_TYPE);
                for (int i = 0; i < errands.size(); i++) list.add(read(errands.getCompound(i)));
                if (!list.isEmpty()) state.active.put(id, list);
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
            NbtList errands = new NbtList();
            for (Active errand : active.getOrDefault(id, List.of())) {
                NbtCompound entry = new NbtCompound();
                entry.putUuid("giver", errand.giver());
                entry.putString("settlement", errand.settlement());
                entry.putString("kind", errand.kind());
                entry.putString("item", errand.itemId());
                entry.putString("target", errand.target());
                entry.putInt("amount", errand.amount());
                entry.putInt("progress", errand.progress());
                entry.putInt("monters", errand.monters());
                entry.putInt("experience", errand.experience());
                errands.add(entry);
            }
            saved.put("errands", errands);
            NbtCompound completed = new NbtCompound();
            for (UUID giver : done.getOrDefault(id, Set.of())) completed.putBoolean(giver.toString(), true);
            saved.put("done", completed);
            players.put(id.toString(), saved);
        }
        nbt.put("players", players);
        return nbt;
    }
}
