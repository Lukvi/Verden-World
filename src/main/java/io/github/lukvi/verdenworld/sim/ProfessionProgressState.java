package io.github.lukvi.verdenworld.sim;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.sim.Profession;
import io.github.lukvi.verdenworld.core.sim.ProfessionProgress;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

/** Progresso dos ofícios salvo por jogador no mundo, sem escolher uma profissão obrigatória. */
public final class ProfessionProgressState extends PersistentState {
    private final Map<UUID, ProfessionProgress> players = new HashMap<>();
    private static final PersistentState.Type<ProfessionProgressState> TYPE =
            new PersistentState.Type<>(ProfessionProgressState::new, ProfessionProgressState::read, null);

    public static ProfessionProgressState of(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_world_professions");
    }

    public ProfessionProgress progress(UUID player) {
        return players.getOrDefault(player, ProfessionProgress.empty());
    }

    public ProfessionProgress award(UUID player, Profession profession, long amount) {
        ProfessionProgress before = progress(player);
        ProfessionProgress after = before.add(profession, amount);
        if (after != before) {
            players.put(player, after);
            markDirty();
        }
        return after;
    }

    private static ProfessionProgressState read(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        ProfessionProgressState state = new ProfessionProgressState();
        NbtCompound all = nbt.getCompound("players");
        for (String playerId : all.getKeys()) {
            try {
                NbtCompound values = all.getCompound(playerId);
                Map<Profession, Long> xp = new EnumMap<>(Profession.class);
                for (Profession profession : Profession.values())
                    xp.put(profession, values.getLong(profession.id()));
                state.players.put(UUID.fromString(playerId), new ProfessionProgress(xp));
            } catch (RuntimeException exception) {
                VerdenWorldMod.LOG.warn("Progresso de ofícios de {} não foi carregado: {}", playerId, exception.toString());
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        NbtCompound all = new NbtCompound();
        players.forEach((playerId, progress) -> {
            NbtCompound values = new NbtCompound();
            for (Profession profession : Profession.values())
                values.putLong(profession.id(), progress.experience(profession));
            all.put(playerId.toString(), values);
        });
        nbt.put("players", all);
        return nbt;
    }
}
