package io.github.lukvi.verdenworld.player;

import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.ExplorationProgress;
import io.github.lukvi.verdenworld.core.SkillProgress;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Progresso persistente dos jogadores, guardado uma vez no estado do Overworld. */
public final class PlayerProgressState extends PersistentState {
    private static final String SAVE_ID = "verden_player_progress";
    private static final Type<PlayerProgressState> TYPE =
            new Type<>(PlayerProgressState::new, PlayerProgressState::fromNbt, null);

    public record VillagerBond(UUID id, String name, int affinity, long lastInteractionDay) { }

    private final Map<UUID, PlayerProgress> players = new HashMap<>();
    private final Map<UUID, ExplorationProgress> exploration = new HashMap<>();
    private final Map<UUID, Set<UUID>> knownVillagers = new HashMap<>();
    private final Map<UUID, Map<UUID, VillagerBond>> villagerBonds = new HashMap<>();
    private final Map<UUID, Set<String>> completedRequests = new HashMap<>();
    private final Map<UUID, NbtCompound> characterSheets = new HashMap<>();
    private boolean initialResidentsSpawned;

    public static PlayerProgressState get(ServerWorld world) {
        ServerWorld overworld = world.getServer().getOverworld();
        return overworld.getPersistentStateManager().getOrCreate(TYPE, SAVE_ID);
    }

    public boolean initialResidentsSpawned() {
        return initialResidentsSpawned;
    }

    public void markInitialResidentsSpawned() {
        if (!initialResidentsSpawned) {
            initialResidentsSpawned = true;
            markDirty();
        }
    }

    public PlayerProgress get(UUID playerId) {
        return players.getOrDefault(playerId, PlayerProgress.empty());
    }

    /** A ficha RPG é independente do restante do progresso do jogador. */
    public boolean hasCharacterSheet(UUID playerId) {
        return characterSheets.containsKey(playerId);
    }

    public NbtCompound characterSheet(UUID playerId) {
        NbtCompound saved = characterSheets.get(playerId);
        return saved == null ? new NbtCompound() : saved.copy();
    }

    public void saveCharacterSheet(UUID playerId, String race, String characterClass,
                                   String subclass, List<String> professionalSkills) {
        NbtCompound sheet = new NbtCompound();
        sheet.putInt("schema_version", 1);
        sheet.putString("race", race);
        sheet.putString("class", characterClass);
        sheet.putString("subclass", subclass);
        NbtCompound skills = new NbtCompound();
        for (int i = 0; i < professionalSkills.size(); i++)
            skills.putString("skill_" + i, professionalSkills.get(i));
        skills.putInt("skill_count", professionalSkills.size());
        sheet.put("professional_skills", skills);
        characterSheets.put(playerId, sheet);
        markDirty();
    }

    public ExplorationProgress exploration(UUID playerId) {
        return exploration.getOrDefault(playerId, ExplorationProgress.empty());
    }

    public boolean discoverArea(UUID playerId, int blockX, int blockZ) {
        ExplorationProgress before = exploration(playerId);
        ExplorationProgress after = before.discovering(blockX, blockZ);
        if (after == before) return false;
        exploration.put(playerId, after);
        markDirty();
        return true;
    }

    /** Registra uma conversa/interação por dia. A primeira apresentação também é guardada. */
    public boolean interactWithVillager(UUID playerId, UUID villagerId, String name, long worldDay) {
        Set<UUID> contacts = knownVillagers.computeIfAbsent(playerId, ignored -> new HashSet<>());
        boolean firstMeeting = contacts.add(villagerId);
        Map<UUID, VillagerBond> bonds = villagerBonds.computeIfAbsent(playerId, ignored -> new HashMap<>());
        VillagerBond previous = bonds.get(villagerId);
        String safeName = name == null || name.isBlank() ? "Morador" : name;
        if (previous == null) {
            bonds.put(villagerId, new VillagerBond(villagerId, safeName, 1, worldDay));
            markDirty();
            return firstMeeting;
        }
        if (worldDay > previous.lastInteractionDay()) {
            bonds.put(villagerId, new VillagerBond(villagerId, safeName,
                    previous.affinity() + 1, worldDay));
            markDirty();
        } else if (!previous.name().equals(safeName)) {
            bonds.put(villagerId, new VillagerBond(villagerId, safeName,
                    previous.affinity(), previous.lastInteractionDay()));
            markDirty();
        }
        return firstMeeting;
    }

    public VillagerBond villagerBond(UUID playerId, UUID villagerId) {
        return villagerBonds.getOrDefault(playerId, Map.of()).get(villagerId);
    }

    public List<VillagerBond> closestVillagers(UUID playerId, int limit) {
        return villagerBonds.getOrDefault(playerId, Map.of()).values().stream()
                .sorted(Comparator.comparingInt(VillagerBond::affinity).reversed()
                        .thenComparing(VillagerBond::name, String.CASE_INSENSITIVE_ORDER))
                .limit(Math.max(0, limit)).toList();
    }

    public int knownVillagerCount(UUID playerId) {
        return knownVillagers.getOrDefault(playerId, Set.of()).size();
    }

    public boolean isRequestCompleted(UUID playerId, String requestId) {
        return completedRequests.getOrDefault(playerId, Set.of()).contains(requestId);
    }

    public boolean completeRequest(UUID playerId, String requestId) {
        Set<String> completed = completedRequests.computeIfAbsent(playerId, ignored -> new HashSet<>());
        if (!completed.add(requestId)) return false;
        markDirty();
        return true;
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
        state.initialResidentsSpawned = nbt.getBoolean("initial_residents_spawned");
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

        NbtCompound savedBonds = nbt.getCompound("villager_bonds");
        for (String playerKey : savedBonds.getKeys()) {
            try {
                UUID playerId = UUID.fromString(playerKey);
                NbtCompound villagers = savedBonds.getCompound(playerKey);
                Map<UUID, VillagerBond> bonds = new HashMap<>();
                for (String villagerKey : villagers.getKeys()) {
                    try {
                        UUID villagerId = UUID.fromString(villagerKey);
                        NbtCompound savedBond = villagers.getCompound(villagerKey);
                        bonds.put(villagerId, new VillagerBond(villagerId,
                                savedBond.getString("name"),
                                Math.max(1, savedBond.getInt("affinity")),
                                Math.max(0L, savedBond.getLong("last_day"))));
                        state.knownVillagers.computeIfAbsent(playerId, ignored -> new HashSet<>()).add(villagerId);
                    } catch (IllegalArgumentException ignored) {
                        // UUID de aldeão inválido.
                    }
                }
                state.villagerBonds.put(playerId, bonds);
            } catch (IllegalArgumentException ignored) {
                // UUID de jogador inválido.
            }
        }

        NbtCompound savedSheets = nbt.getCompound("character_sheets");
        for (String playerKey : savedSheets.getKeys()) {
            try {
                UUID playerId = UUID.fromString(playerKey);
                state.characterSheets.put(playerId, savedSheets.getCompound(playerKey).copy());
            } catch (IllegalArgumentException ignored) {
                // Uma ficha corrompida não impede carregar o restante do mundo.
            }
        }

        NbtCompound savedRequests = nbt.getCompound("completed_requests");
        for (String playerKey : savedRequests.getKeys()) {
            try {
                UUID playerId = UUID.fromString(playerKey);
                NbtCompound requests = savedRequests.getCompound(playerKey);
                Set<String> completed = new HashSet<>();
                for (String requestId : requests.getKeys()) {
                    if (requests.getBoolean(requestId)) completed.add(requestId);
                }
                state.completedRequests.put(playerId, completed);
            } catch (IllegalArgumentException ignored) {
                // UUID de jogador inválido.
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        nbt.putBoolean("initial_residents_spawned", initialResidentsSpawned);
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

        NbtCompound savedBonds = new NbtCompound();
        villagerBonds.forEach((playerId, bonds) -> {
            NbtCompound villagers = new NbtCompound();
            bonds.forEach((villagerId, bond) -> {
                NbtCompound savedBond = new NbtCompound();
                savedBond.putString("name", bond.name());
                savedBond.putInt("affinity", bond.affinity());
                savedBond.putLong("last_day", bond.lastInteractionDay());
                villagers.put(villagerId.toString(), savedBond);
            });
            savedBonds.put(playerId.toString(), villagers);
        });
        nbt.put("villager_bonds", savedBonds);

        NbtCompound savedSheets = new NbtCompound();
        characterSheets.forEach((playerId, sheet) -> savedSheets.put(playerId.toString(), sheet.copy()));
        nbt.put("character_sheets", savedSheets);

        NbtCompound savedRequests = new NbtCompound();
        completedRequests.forEach((playerId, completed) -> {
            NbtCompound requests = new NbtCompound();
            completed.forEach(requestId -> requests.putBoolean(requestId, true));
            savedRequests.put(playerId.toString(), requests);
        });
        nbt.put("completed_requests", savedRequests);
        return nbt;
    }
}
