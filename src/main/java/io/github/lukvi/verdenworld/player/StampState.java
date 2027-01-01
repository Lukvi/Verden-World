package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Carimbos da caderneta de cada jogador, na ordem em que foram ganhos. */
public final class StampState extends PersistentState {
    public record Stamp(String sign, long day) { }

    private static final Type<StampState> TYPE = new Type<>(StampState::new, StampState::fromNbt, null);
    private final Map<UUID, Map<String, Stamp>> books = new HashMap<>();

    public static StampState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_stamps");
    }

    /** Lugar para carimbo; quem alterar deve chamar markDirty. */
    public Map<String, Stamp> of(UUID player) {
        return books.computeIfAbsent(player, id -> new LinkedHashMap<>());
    }

    private static StampState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        StampState state = new StampState();
        for (String id : nbt.getKeys()) {
            try {
                var book = state.of(UUID.fromString(id));
                NbtList list = nbt.getList(id, NbtElement.COMPOUND_TYPE);
                for (int i = 0; i < list.size(); i++) {
                    NbtCompound e = list.getCompound(i);
                    book.put(e.getString("town"), new Stamp(e.getString("sign"), e.getLong("day")));
                }
            } catch (IllegalArgumentException ignored) {
                // Entrada estragada: a caderneta recomeça.
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        books.forEach((id, book) -> {
            NbtList list = new NbtList();
            book.forEach((town, stamp) -> {
                NbtCompound e = new NbtCompound();
                e.putString("town", town);
                e.putString("sign", stamp.sign());
                e.putLong("day", stamp.day());
                list.add(e);
            });
            nbt.put(id.toString(), list);
        });
        return nbt;
    }
}
