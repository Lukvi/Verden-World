package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** O dia do último presente que cada jogador deu a cada morador. */
public final class GiftState extends PersistentState {
    private static final Type<GiftState> TYPE = new Type<>(GiftState::new, GiftState::fromNbt, null);
    private final Map<String, Long> days = new HashMap<>();

    public static GiftState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_gifts");
    }

    public boolean givenOn(UUID player, UUID npc, long day) {
        return days.getOrDefault(player + "/" + npc, -1L) == day;
    }

    public void record(UUID player, UUID npc, long day) {
        days.put(player + "/" + npc, day);
        markDirty();
    }

    private static GiftState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        GiftState state = new GiftState();
        for (String key : nbt.getKeys()) state.days.put(key, nbt.getLong(key));
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        days.forEach(nbt::putLong);
        return nbt;
    }
}
