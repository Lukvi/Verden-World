package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.UUID;

/**
 * A ficha de preso de cada jogador: onde está, quanto falta e os pertences apreendidos. Cada entrada é um
 * NbtCompound que o serviço lê e grava; assim nada se perde se o servidor cair no meio da pena.
 */
public final class PrisonState extends PersistentState {
    private static final Type<PrisonState> TYPE = new Type<>(PrisonState::new, PrisonState::fromNbt, null);
    private NbtCompound players = new NbtCompound();

    public static PrisonState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_prisao");
    }

    /** A ficha do jogador; mudanças só valem depois de {@link #save}. */
    public NbtCompound of(UUID player) {
        return players.getCompound(player.toString());
    }

    public void save(UUID player, NbtCompound sheet) {
        players.put(player.toString(), sheet);
        markDirty();
    }

    private static PrisonState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        PrisonState state = new PrisonState();
        state.players = nbt.getCompound("players");
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        nbt.put("players", players);
        return nbt;
    }
}
