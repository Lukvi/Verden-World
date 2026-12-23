package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Progresso e identidade escolhida pelo jogador, persistidos no Overworld. */
public final class IntroductionProgressState extends PersistentState {
    private static final String SAVE_ID = "verden_introduction_progress";
    private static final Type<IntroductionProgressState> TYPE =
            new Type<>(IntroductionProgressState::new, IntroductionProgressState::fromNbt, null);
    public record Progress(int stage, int choice) { }
    private final Map<UUID, Progress> progress = new HashMap<>();
    private final Map<UUID, String> characterNames = new HashMap<>();

    public static IntroductionProgressState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, SAVE_ID);
    }
    public Progress get(UUID playerId) { return progress.getOrDefault(playerId, new Progress(0, -1)); }
    public String characterName(UUID id) { return characterNames.getOrDefault(id, ""); }
    public void setCharacterName(UUID id, String name) { characterNames.put(id, name); markDirty(); }
    public void set(UUID id, int stage, int choice) {
        progress.put(id, new Progress(Math.max(0, Math.min(99, stage)), Math.max(-1, Math.min(3, choice))));
        markDirty();
    }
    private static IntroductionProgressState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        IntroductionProgressState state = new IntroductionProgressState();
        NbtCompound players = nbt.getCompound("players");
        for (String key : players.getKeys()) try {
            UUID id = UUID.fromString(key);
            NbtCompound saved = players.getCompound(key);
            state.progress.put(id, new Progress(Math.max(0, Math.min(99, saved.getInt("stage"))),
                    Math.max(-1, Math.min(3, saved.getInt("choice")))));
            String name = saved.getString("character_name");
            if (!name.isBlank()) state.characterNames.put(id, name);
        } catch (IllegalArgumentException ignored) { }
        return state;
    }
    @Override public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        NbtCompound players = new NbtCompound();
        java.util.Set<UUID> ids = new java.util.HashSet<>(progress.keySet());
        ids.addAll(characterNames.keySet());
        for (UUID id : ids) {
            NbtCompound saved = new NbtCompound();
            Progress value = progress.getOrDefault(id, new Progress(0, -1));
            saved.putInt("stage", value.stage());
            saved.putInt("choice", value.choice());
            String name = characterNames.get(id);
            if (name != null) saved.putString("character_name", name);
            players.put(id.toString(), saved);
        }
        nbt.put("players", players);
        return nbt;
    }
}