package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.List;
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

    /** As últimas linhas da Crônica, a mais nova primeiro. */
    public List<String> entries(UUID player) {
        return strings(player, "log");
    }

    public void log(UUID player, String line) {
        push(player, "log", line, 12);
    }

    public List<String> friends(UUID player) {
        return strings(player, "friends");
    }

    public void befriend(UUID player, String name) {
        push(player, "friends", name, 8);
    }

    private List<String> strings(UUID player, String key) {
        List<String> out = new ArrayList<>();
        for (NbtElement element : players.getCompound(player.toString()).getList(key, NbtElement.STRING_TYPE))
            out.add(element.asString());
        return out;
    }

    private void push(UUID player, String key, String value, int keep) {
        NbtCompound entry = players.getCompound(player.toString());
        NbtList list = entry.getList(key, NbtElement.STRING_TYPE);
        list.add(0, NbtString.of(value));
        while (list.size() > keep) list.remove(list.size() - 1);
        entry.put(key, list);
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
