package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Aparência de cada jogador, salva no Overworld. */
public final class AppearanceState extends PersistentState {
    private static final Type<AppearanceState> TYPE =
            new Type<>(AppearanceState::new, AppearanceState::fromNbt, null);
    private final Map<UUID, Integer> looks = new HashMap<>();

    public static AppearanceState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager()
                .getOrCreate(TYPE, "verden_appearance");
    }

    public Integer look(UUID player) { return looks.get(player); }

    public void save(UUID player, int packed) {
        looks.put(player, packed);
        markDirty();
    }

    private static AppearanceState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        AppearanceState state = new AppearanceState();
        for (String key : nbt.getKeys()) {
            try {
                state.looks.put(UUID.fromString(key), nbt.getInt(key));
            } catch (IllegalArgumentException ignored) { }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        looks.forEach((player, packed) -> nbt.putInt(player.toString(), packed));
        return nbt;
    }
}
