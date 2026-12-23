package io.github.lukvi.verdenworld.player;

import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.ExplorationProgress;
import io.github.lukvi.verdenworld.core.SkillProgress;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Progresso persistente dos jogadores, guardado uma vez no estado do Overworld. */
public final class PlayerProgressState extends PersistentState {
    private static final String SAVE_ID = "verden_player_progress";
    private static final Type<PlayerProgressState> TYPE =
            new Type<>(PlayerProgressState::new, PlayerProgressState::fromNbt, null);

    private final Map<UUID, PlayerProgress> players = new HashMap<>();
    private final Map<UUID, ExplorationProgress> exploration = new HashMap<>();
    private final Map<UUID, Set<UUID>> knownVillagers = new HashMap<>();

    public static PlayerProgressState get(ServerWorld world) {
        ServerWorld overworld = world.getServer().getOverworld();
        return overworld.getPersistentStateManager().getOrCreate(TYPE, SAVE_ID);
    }

    public PlayerProgress get(UUID playerId) {
        return players.getOrDefault(playerId, PlayerProgress.empty());
    }

    public ExplorationProgress exploration(UUID playerId) {
        return exploration.getOrDefault(playerId, ExplorationProgress.empty());
    }

    /** Registra uma área nova; retorna true apenas na primeira descoberta. */
    public boolean discoverArea(UUID playerId, int blockX, int blockZ) {
        ExplorationProgress before = exploration(playerId);
        ExplorationProgress after = before.discovering(blockX, blockZ);
        if (after == before) return false;
        exploration.put(playerId, after);
        markDirty();
        return true;
    }

    /** Registra o primeiro contato com um aldeão específico para este jogador. */
    public boolean meetVillager(UUID playerId, UUID villagerId) {
        Set<UUID> contacts = knownVillagers.computeIfAbsent(playerId, ignored -> new HashSet<>());
        if (!contacts.add(villagerId)) return false;
        markDirty();
        return true;
    }

    public int knownVillagerCount(UUID playerId) {
        return knownVillagers.getOrDefault(playerId, Set.of()).size();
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

        NbtCompound savedExploration = nbt.getCompound("exploration");
        for (String playerKey : savedExploration.getKeys()) {
            try {
                UUID playerId = UUID.fromString(playerKey);
                state.exploration.put(playerId,
                        ExplorationProgress.fromVisitedCells(savedExploration.getLongArray(playerKey)));
            } catch (IllegalArgumentException ignored) {
                // Ignora apenas o registro inválido e mantém os demais dados.
            }
        }

        NbtCompound savedContacts = nbt.getCompound("known_villagers");
        for (String playerKey : savedContacts.getKeys()) {
            try {
                UUID playerId = UUID.fromString(playerKey);
                Set<UUID> contacts = new HashSet<>();
                NbtCompound villagers = savedContacts.getCompound(playerKey);
                for (String villagerKey : villagers.getKeys()) {
                    try { contacts.add(UUID.fromString(villagerKey)); }
                    catch (IllegalArgumentException ignored) { /* UUID de aldeão inválido. */ }
                }
                state.knownVillagers.put(playerId, contacts);
            } catch (IllegalArgumentException ignored) {
                // UUID de jogador inválido.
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

        NbtCompound savedExploration = new NbtCompound();
        exploration.forEach((playerId, progress) ->
                savedExploration.putLongArray(playerId.toString(), progress.toLongArray()));
        nbt.put("exploration", savedExploration);

        NbtCompound savedContacts = new NbtCompound();
        knownVillagers.forEach((playerId, contacts) -> {
            NbtCompound villagers = new NbtCompound();
            contacts.forEach(villagerId -> villagers.putBoolean(villagerId.toString(), true));
            savedContacts.put(playerId.toString(), villagers);
        });
        nbt.put("known_villagers", savedContacts);
        return nbt;
    }
}
