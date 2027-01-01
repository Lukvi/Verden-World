package io.github.lukvi.verdenworld.player;

import io.github.lukvi.verdenworld.core.FamePolicy;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.List;

/** Feitos de cada jogador e o título que ele escolheu usar. */
public final class FameState extends PersistentState {
    private static final Type<FameState> TYPE = new Type<>(FameState::new, FameState::fromNbt, null);
    private NbtCompound players = new NbtCompound();

    public static FameState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_fame");
    }

    private NbtCompound entry(java.util.UUID player) { return players.getCompound(player.toString()); }

    public FamePolicy.Deeds deeds(java.util.UUID player, int reputation) {
        NbtCompound saved = entry(player);
        return new FamePolicy.Deeds(saved.getInt("errands"), saved.getInt("hunts"), saved.getInt("deliveries"),
                saved.getInt("blockades"), saved.getInt("thieves"), saved.getInt("duels"), saved.getInt("children"), saved.getInt("tourneys"),
                reputation);
    }

    /** Soma um feito: "errands", "hunts", "deliveries", "blockades", "thieves", "duels" ou "children". */
    public void record(java.util.UUID player, String deed) {
        NbtCompound saved = entry(player);
        saved.putInt(deed, saved.getInt(deed) + 1);
        players.put(player.toString(), saved);
        markDirty();
    }

    public String title(java.util.UUID player) { return entry(player).getString("title"); }

    /** Passa para o próximo título conquistado; depois do último, volta a não usar nenhum. */
    public void cycleTitle(java.util.UUID player, List<String> unlocked) {
        NbtCompound saved = entry(player);
        int next = unlocked.indexOf(saved.getString("title")) + 1;
        saved.putString("title", next < unlocked.size() ? unlocked.get(next) : "");
        players.put(player.toString(), saved);
        markDirty();
    }

    private static FameState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        FameState state = new FameState();
        state.players = nbt.getCompound("players");
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        nbt.put("players", players);
        return nbt;
    }
}
