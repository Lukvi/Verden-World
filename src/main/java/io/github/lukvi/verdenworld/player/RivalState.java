package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.UUID;

/**
 * O rival e o ladrão atuais de cada jogador, e os que viraram amigos. Cada ficha guarda "name",
 * "home", "face", "won" (vitórias do jogador) e "lost".
 */
public final class RivalState extends PersistentState {
    private static final Type<RivalState> TYPE = new Type<>(RivalState::new, RivalState::fromNbt, null);
    private NbtCompound players = new NbtCompound();

    public static RivalState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_rivais");
    }

    /** Cópia da ficha; vazia se não há. @param role "duel", "thief" ou "friend" */
    public NbtCompound sheet(UUID player, String role) {
        return players.getCompound(player.toString()).getCompound(role).copy();
    }

    public void save(UUID player, String role, NbtCompound sheet) {
        NbtCompound entry = players.getCompound(player.toString());
        if (sheet == null) entry.remove(role);
        else entry.put(role, sheet.copy());
        players.put(player.toString(), entry);
        markDirty();
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        nbt.put("players", players);
        return nbt;
    }

    private static RivalState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        RivalState state = new RivalState();
        state.players = nbt.getCompound("players");
        return state;
    }
}
