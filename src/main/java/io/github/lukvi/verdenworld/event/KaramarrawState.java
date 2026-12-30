package io.github.lukvi.verdenworld.event;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.UUID;

/** Quem já passou pelo desembarque em Karamarraw. */
final class KaramarrawState extends PersistentState {
    private static final PersistentState.Type<KaramarrawState> TYPE =
            new PersistentState.Type<>(KaramarrawState::new, KaramarrawState::read, null);
    private NbtCompound seen = new NbtCompound();

    static KaramarrawState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_world_karamarraw");
    }

    private static KaramarrawState read(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        KaramarrawState state = new KaramarrawState();
        state.seen = nbt.getCompound("seen");
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        nbt.put("seen", seen.copy());
        return nbt;
    }

    boolean landed(UUID player) {
        return seen.getBoolean(player.toString());
    }

    void markLanded(UUID player) {
        seen.putBoolean(player.toString(), true);
        markDirty();
    }
}
