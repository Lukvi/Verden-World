package io.github.lukvi.verdenworld.sim;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.sim.LifeProgress;
import io.github.lukvi.verdenworld.core.sim.LifeSkill;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

/** Progresso das atividades salvo no próprio mundo, separado do perfil visual do personagem. */
public final class LifeProgressState extends PersistentState {
    private final Map<UUID, LifeProgress> players = new HashMap<>();
    private static final PersistentState.Type<LifeProgressState> TYPE =
            new PersistentState.Type<>(LifeProgressState::new, LifeProgressState::read, null);

    public static LifeProgressState of(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_world_life");
    }

    public LifeProgress progress(UUID player) {
        return players.getOrDefault(player, LifeProgress.EMPTY);
    }

    public LifeProgress award(UUID player, LifeSkill skill, long amount) {
        LifeProgress updated = progress(player).add(skill, amount);
        if (!updated.equals(progress(player))) {
            players.put(player, updated);
            markDirty();
        }
        return updated;
    }

    private static LifeProgressState read(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        LifeProgressState state = new LifeProgressState();
        NbtCompound all = nbt.getCompound("players");
        for (String key : all.getKeys()) {
            try {
                NbtCompound p = all.getCompound(key);
                state.players.put(UUID.fromString(key), new LifeProgress(
                        p.getLong("farming"), p.getLong("cooking"), p.getLong("fishing"), p.getLong("gathering")));
            } catch (RuntimeException e) {
                VerdenWorldMod.LOG.warn("Progresso cotidiano de {} não foi carregado: {}", key, e.toString());
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        NbtCompound all = new NbtCompound();
        players.forEach((id, progress) -> {
            NbtCompound p = new NbtCompound();
            p.putLong("farming", progress.farmingXp());
            p.putLong("cooking", progress.cookingXp());
            p.putLong("fishing", progress.fishingXp());
            p.putLong("gathering", progress.gatheringXp());
            all.put(id.toString(), p);
        });
        nbt.put("players", all);
        return nbt;
    }
}
