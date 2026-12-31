package io.github.lukvi.verdenworld.player;

import io.github.lukvi.verdenworld.core.Prosa;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Marcas de cada jogador no banco de prosa: cenas feitas, missões abertas e assuntos do dia. */
public final class ProsaState extends PersistentState {
    private static final Type<ProsaState> TYPE = new Type<>(ProsaState::new, ProsaState::fromNbt, null);
    private final Map<UUID, Map<String, Prosa.Mark>> marks = new HashMap<>();

    public static ProsaState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_prosa");
    }

    /** O mapa vivo; quem alterar deve chamar markDirty. */
    public Map<String, Prosa.Mark> of(UUID player) {
        return marks.computeIfAbsent(player, id -> new HashMap<>());
    }

    private static ProsaState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        ProsaState state = new ProsaState();
        for (String key : nbt.getKeys()) {
            try {
                NbtCompound entries = nbt.getCompound(key);
                Map<String, Prosa.Mark> map = state.of(UUID.fromString(key));
                for (String name : entries.getKeys()) {
                    NbtCompound e = entries.getCompound(name);
                    map.put(name, new Prosa.Mark(e.getString("npc"), e.getLong("day")));
                }
            } catch (IllegalArgumentException ignored) { }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        marks.forEach((player, map) -> {
            NbtCompound entries = new NbtCompound();
            map.forEach((name, mark) -> {
                NbtCompound e = new NbtCompound();
                e.putString("npc", mark.npc());
                e.putLong("day", mark.day());
                entries.put(name, e);
            });
            nbt.put(player.toString(), entries);
        });
        return nbt;
    }
}
