package io.github.lukvi.verdenworld.sim;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.sim.CharacterProfile;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

/** Dados salvos junto do mundo (data/verden_world_sim.dat). */
public class SimState extends PersistentState {
    private final Map<UUID, CharacterProfile> characters = new HashMap<>();
    /** Linhas que não puderam ser lidas são preservadas, para nunca apagar um personagem. */
    private final NbtCompound unreadable = new NbtCompound();

    private static final PersistentState.Type<SimState> TYPE = new PersistentState.Type<>(SimState::new, SimState::read, null);

    public static SimState of(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_world_sim");
    }
    public CharacterProfile character(UUID id) { return characters.get(id); }
    public void setCharacter(UUID id, CharacterProfile p) { characters.put(id, p); markDirty(); }
    public void removeCharacter(UUID id) { characters.remove(id); unreadable.remove(id.toString()); markDirty(); }

    private static SimState read(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        SimState s = new SimState();
        NbtCompound all = nbt.getCompound("characters");
        for (String key : all.getKeys()) {
            try { s.characters.put(UUID.fromString(key), CharacterProfile.parse(all.getString(key))); }
            catch (RuntimeException e) {
                VerdenWorldMod.LOG.warn("Personagem {} não lido: {}", key, e.toString());
                s.unreadable.putString(key, all.getString(key));
            }
        }
        return s;
    }
    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        NbtCompound all = unreadable.copy();
        characters.forEach((id, p) -> all.putString(id.toString(), p.serialize()));
        nbt.put("characters", all);
        return nbt;
    }
}
