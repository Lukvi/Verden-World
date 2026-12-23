package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Progresso individual da introdução, persistido no Overworld. */
public final class IntroductionProgressState extends PersistentState {
    private static final String SAVE_ID = "verden_introduction_progress";
    private static final Type<IntroductionProgressState> TYPE =
            new Type<>(IntroductionProgressState::new, IntroductionProgressState::fromNbt, null);

    public record Progress(int stage, int choice) { }
    private final Map<UUID, Progress> progress = new HashMap<>();

    public static IntroductionProgressState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, SAVE_ID);
    }

    public Progress get(UUID playerId) {
        return progress.getOrDefault(playerId, new Progress(0, -1));
    }

    public void set(UUID playerId, int stage, int choice) {
        progress.put(playerId, new Progress(Math.max(0, Math.min(99, stage)),
                Math.max(-1, Math.min(3, choice))));
        markDirty();
    }

    private static IntroductionProgressState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        IntroductionProgressState state = new IntroductionProgressState();
        NbtCompound players = nbt.getCompound("players");
        for (String key : players.getKeys()) {
            try {
                UUID id = UUID.fromString(key);
                NbtCompound saved = players.getCompound(key);
                state.progress.put(id, new Progress(
                        Math.max(0, Math.min(99, saved.getInt("stage"))),
                        Math.max(-1, Math.min(3, saved.getInt("choice")))));
            } catch (IllegalArgumentException ignored) {
                // Um registro inválido não impede a recuperação dos demais jogadores.
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        NbtCompound players = new NbtCompound();
        progress.forEach((id, value) -> {
            NbtCompound saved = new NbtCompound();
            saved.putInt("stage", value.stage());
            saved.putInt("choice", value.choice());
            players.put(id.toString(), saved);
        });
        nbt.put("players", players);
        return nbt;
    }
}
