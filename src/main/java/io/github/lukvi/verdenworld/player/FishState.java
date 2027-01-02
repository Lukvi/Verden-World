package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** O que cada jogador já pescou: quantas vezes e o maior tamanho. */
public final class FishState extends PersistentState {
    public record Catch(int count, int best) { }

    private static final Type<FishState> TYPE = new Type<>(FishState::new, FishState::fromNbt, null);
    private final Map<UUID, Map<String, Catch>> books = new HashMap<>();

    public static FishState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_fish");
    }

    /** Caderno do jogador; quem alterar deve chamar markDirty. */
    public Map<String, Catch> of(UUID player) {
        return books.computeIfAbsent(player, id -> new LinkedHashMap<>());
    }

    private static FishState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        FishState state = new FishState();
        for (String id : nbt.getKeys()) {
            try {
                NbtCompound saved = nbt.getCompound(id);
                var book = state.of(UUID.fromString(id));
                for (String fish : saved.getKeys()) {
                    int[] c = saved.getIntArray(fish);
                    if (c.length == 2) book.put(fish, new Catch(c[0], c[1]));
                }
            } catch (IllegalArgumentException ignored) {
                // Entrada estragada: o caderno dela se perde.
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        books.forEach((id, book) -> {
            NbtCompound saved = new NbtCompound();
            book.forEach((fish, c) -> saved.putIntArray(fish, new int[] {c.count(), c.best()}));
            nbt.put(id.toString(), saved);
        });
        return nbt;
    }
}
