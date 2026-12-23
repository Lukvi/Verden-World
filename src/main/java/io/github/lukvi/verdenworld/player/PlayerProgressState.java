package io.github.lukvi.verdenworld.player;

import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.SkillProgress;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Progresso persistente dos jogadores, guardado uma vez no estado do Overworld. */
public final class PlayerProgressState extends PersistentState {
    private static final String SAVE_ID = "verden_player_progress";
    private static final Type<PlayerProgressState> TYPE =
            new Type<>(PlayerProgressState::new, PlayerProgressState::fromNbt, null);

    private final Map<UUID, PlayerProgress> players = new HashMap<>();

    public static PlayerProgressState get(ServerWorld world) {
        ServerWorld overworld = world.getServer().getOverworld();
        return overworld.getPersistentStateManager().getOrCreate(TYPE, SAVE_ID);
    }

    public PlayerProgress get(UUID playerId) {
        return players.getOrDefault(playerId, PlayerProgress.empty());
    }

    public SkillProgress earn(UUID playerId, PlayerProgress.Skill skill, long amount) {
        PlayerProgress before = get(playerId);
        PlayerProgress after = before.earning(skill, amount);
        if (after != before) {
            players.put(playerId, after);
            markDirty();
        }
        return after.skill(skill);
    }

    private static PlayerProgressState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        PlayerProgressState state = new PlayerProgressState();
        NbtCompound savedPlayers = nbt.getCompound("players");
        for (String playerKey : savedPlayers.getKeys()) {
            try {
                UUID playerId = UUID.fromString(playerKey);
                NbtCompound savedSkills = savedPlayers.getCompound(playerKey);
                PlayerProgress progress = PlayerProgress.empty();
                for (PlayerProgress.Skill skill : PlayerProgress.Skill.values()) {
                    if (!savedSkills.contains(skill.name())) continue;
                    long experience = Math.max(0L, savedSkills.getLong(skill.name()));
                    if (experience > 0L) progress = progress.earning(skill, experience);
                }
                state.players.put(playerId, progress);
            } catch (IllegalArgumentException ignored) {
                // Uma chave corrompida não deve impedir o carregamento dos demais jogadores.
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        NbtCompound savedPlayers = new NbtCompound();
        players.forEach((playerId, progress) -> {
            NbtCompound savedSkills = new NbtCompound();
            progress.skills().forEach((skill, value) -> {
                if (value.experience() > 0L) savedSkills.putLong(skill.name(), value.experience());
            });
            savedPlayers.put(playerId.toString(), savedSkills);
        });
        nbt.put("players", savedPlayers);
        return nbt;
    }
}
