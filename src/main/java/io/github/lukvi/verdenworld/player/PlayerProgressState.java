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
    private static final int MAX_AURA = 100;
    private static final int AURA_REGEN_INTERVAL_TICKS = 80;
    private final Map<UUID, Integer> aura = new HashMap<>();
    private final Map<UUID, Long> lastAuraTick = new HashMap<>();
    private final Map<UUID, Set<String>> learnedAbilities = new HashMap<>();
    private final Map<UUID, Set<String>> pageLearnedAbilities = new HashMap<>();
    private final Map<UUID, Set<String>> discoveredLore = new HashMap<>();
    private final Map<UUID, List<String>> equippedAbilities = new HashMap<>();
    private final Map<UUID, Map<String, Long>> abilityCooldowns = new HashMap<>();
    private boolean initialResidentsSpawned;
    private final Set<String> spawnedPopulationSettlements = new HashSet<>();
    private final Set<String> spawnedPopulationResidents = new HashSet<>();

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

    public boolean populationSettlementSpawned(String settlementId) {
        return spawnedPopulationSettlements.contains(settlementId);
    }

    public void markPopulationSettlementSpawned(String settlementId) {
        if (spawnedPopulationSettlements.add(settlementId)) markDirty();
    }

    public boolean populationResidentSpawned(String residentId) {
        return spawnedPopulationResidents.contains(residentId);
    }

    public void markPopulationResidentSpawned(String residentId) {
        if (spawnedPopulationResidents.add(residentId)) markDirty();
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


    public int aura(UUID playerId) { return aura.getOrDefault(playerId, MAX_AURA); }
    public int maxAura() { return MAX_AURA; }

    /** Recupera 1 ponto de Aura a cada 4 segundos de tempo do mundo. */
    public int regenerateAura(UUID playerId, long worldTick) {
        long previous = lastAuraTick.getOrDefault(playerId, worldTick);
        if (!lastAuraTick.containsKey(playerId)) {
            lastAuraTick.put(playerId, worldTick);
            aura.putIfAbsent(playerId, MAX_AURA);
            markDirty();
            return aura(playerId);
        }
        if (aura(playerId) >= MAX_AURA) {
            if (worldTick - previous >= AURA_REGEN_INTERVAL_TICKS) {
                lastAuraTick.put(playerId, worldTick);
                markDirty();
            }
            return MAX_AURA;
        }
        long elapsed = Math.max(0L, worldTick - previous);
        int restored = (int) Math.min(MAX_AURA, elapsed / AURA_REGEN_INTERVAL_TICKS);
        if (restored > 0) {
            aura.put(playerId, Math.min(MAX_AURA, aura(playerId) + restored));
            lastAuraTick.put(playerId, previous + (long) restored * AURA_REGEN_INTERVAL_TICKS);
            markDirty();
        }
        return aura(playerId);
    }

    public boolean spendAura(UUID playerId, int amount) {
        if (amount < 0 || aura(playerId) < amount) return false;
        aura.put(playerId, aura(playerId) - amount);
        markDirty();
        return true;
    }

    public boolean learnAbility(UUID playerId, String abilityId) {
        boolean added = learnedAbilities.computeIfAbsent(playerId, ignored -> new HashSet<>()).add(abilityId);
        if (added) markDirty();
        return added;
    }
    /** Registra que a habilidade foi assimilada a partir de uma página encontrada. */
    public boolean learnAbilityFromPage(UUID playerId, String abilityId) {
        if (!learnAbility(playerId, abilityId)) return false;
        pageLearnedAbilities.computeIfAbsent(playerId, ignored -> new HashSet<>()).add(abilityId);
        markDirty();
        return true;
    }
    public Set<String> pageLearnedAbilities(UUID playerId) {
        return Set.copyOf(pageLearnedAbilities.getOrDefault(playerId, Set.of()));
    }
    /** Registra uma relíquia lida sem destruir o artefato. */
    public boolean discoverLore(UUID playerId, String recordId) {
        boolean added = discoveredLore.computeIfAbsent(playerId, ignored -> new HashSet<>()).add(recordId);
        if (added) markDirty();
        return added;
    }
    public Set<String> discoveredLore(UUID playerId) {
        return Set.copyOf(discoveredLore.getOrDefault(playerId, Set.of()));
    }
    public boolean knowsAbility(UUID playerId, String abilityId) {
        return learnedAbilities.getOrDefault(playerId, Set.of()).contains(abilityId);
    }
    public Set<String> learnedAbilities(UUID playerId) {
        return Set.copyOf(learnedAbilities.getOrDefault(playerId, Set.of()));
    }
    public List<String> equippedAbilities(UUID playerId) {
        return List.copyOf(equippedAbilities.getOrDefault(playerId, List.of()));
    }
    public boolean equipAbility(UUID playerId, int slot, String abilityId, int slotCount) {
        if (slot < 0 || slot >= slotCount || !knowsAbility(playerId, abilityId)) return false;
        List<String> slots = new ArrayList<>(equippedAbilities.getOrDefault(playerId, List.of()));
        while (slots.size() < slotCount) slots.add("");
        if (slots.size() > slotCount) slots = new ArrayList<>(slots.subList(0, slotCount));
        slots.set(slot, abilityId == null ? "" : abilityId);
        equippedAbilities.put(playerId, slots);
        markDirty();
        return true;
    }
    public boolean isAbilityOnCooldown(UUID playerId, String abilityId, long worldTick) {
        return abilityCooldowns.getOrDefault(playerId, Map.of()).getOrDefault(abilityId, 0L) > worldTick;
    }
    public void setAbilityCooldown(UUID playerId, String abilityId, long untilTick) {
        abilityCooldowns.computeIfAbsent(playerId, ignored -> new HashMap<>()).put(abilityId, untilTick);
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
        NbtCompound savedPopulation = nbt.getCompound("spawned_population_settlements");
        for (String settlementId : savedPopulation.getKeys()) {
            if (savedPopulation.getBoolean(settlementId)) state.spawnedPopulationSettlements.add(settlementId);
        }
        NbtCompound savedPopulationResidents = nbt.getCompound("spawned_population_residents");
        for (String residentId : savedPopulationResidents.getKeys()) {
            if (savedPopulationResidents.getBoolean(residentId)) state.spawnedPopulationResidents.add(residentId);
        }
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


        NbtCompound savedAura = nbt.getCompound("aura");
        for (String key : savedAura.getKeys()) {
            try {
                UUID id = UUID.fromString(key);
                NbtCompound data = savedAura.getCompound(key);
                state.aura.put(id, Math.max(0, Math.min(MAX_AURA, data.getInt("value"))));
                state.lastAuraTick.put(id, Math.max(0L, data.getLong("last_tick")));
            } catch (IllegalArgumentException ignored) { }
        }
        NbtCompound savedAbilities = nbt.getCompound("abilities");
        for (String key : savedAbilities.getKeys()) {
            try {
                UUID id = UUID.fromString(key);
                NbtCompound data = savedAbilities.getCompound(key);
                Set<String> learned = new HashSet<>();
                NbtCompound learnedNbt = data.getCompound("learned");
                for (String ability : learnedNbt.getKeys()) if (learnedNbt.getBoolean(ability)) learned.add(ability);
                state.learnedAbilities.put(id, learned);
                Set<String> fromPages = new HashSet<>();
                NbtCompound pageLearned = data.getCompound("page_learned");
                for (String ability : pageLearned.getKeys())
                    if (pageLearned.getBoolean(ability)) fromPages.add(ability);
                state.pageLearnedAbilities.put(id, fromPages);
                NbtCompound slots = data.getCompound("slots");
                List<String> equipped = new ArrayList<>();
                for (int i = 0; i < 4; i++) equipped.add(slots.getString("slot_" + i));
                state.equippedAbilities.put(id, equipped);
                NbtCompound cooldowns = data.getCompound("cooldowns");
                Map<String, Long> cooldownMap = new HashMap<>();
                for (String ability : cooldowns.getKeys()) cooldownMap.put(ability, Math.max(0L, cooldowns.getLong(ability)));
                state.abilityCooldowns.put(id, cooldownMap);
            } catch (IllegalArgumentException ignored) { }
        }
        NbtCompound savedLore = nbt.getCompound("discovered_lore");
        for (String playerKey : savedLore.getKeys()) {
            try {
                UUID playerId = UUID.fromString(playerKey);
                NbtCompound records = savedLore.getCompound(playerKey);
                Set<String> found = new HashSet<>();
                for (String recordId : records.getKeys()) if (records.getBoolean(recordId)) found.add(recordId);
                state.discoveredLore.put(playerId, found);
            } catch (IllegalArgumentException ignored) { }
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
        NbtCompound savedPopulation = new NbtCompound();
        spawnedPopulationSettlements.forEach(id -> savedPopulation.putBoolean(id, true));
        nbt.put("spawned_population_settlements", savedPopulation);
        NbtCompound savedPopulationResidents = new NbtCompound();
        spawnedPopulationResidents.forEach(id -> savedPopulationResidents.putBoolean(id, true));
        nbt.put("spawned_population_residents", savedPopulationResidents);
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


        NbtCompound savedAura = new NbtCompound();
        Set<UUID> auraPlayers = new HashSet<>(aura.keySet());
        auraPlayers.addAll(lastAuraTick.keySet());
        for (UUID id : auraPlayers) {
            NbtCompound data = new NbtCompound();
            data.putInt("value", aura(id));
            data.putLong("last_tick", lastAuraTick.getOrDefault(id, 0L));
            savedAura.put(id.toString(), data);
        }
        nbt.put("aura", savedAura);

        NbtCompound savedAbilities = new NbtCompound();
        Set<UUID> abilityPlayers = new HashSet<>(learnedAbilities.keySet());
        abilityPlayers.addAll(equippedAbilities.keySet());
        abilityPlayers.addAll(abilityCooldowns.keySet());
        for (UUID id : abilityPlayers) {
            NbtCompound data = new NbtCompound();
            NbtCompound learned = new NbtCompound();
            learnedAbilities.getOrDefault(id, Set.of()).forEach(key -> learned.putBoolean(key, true));
            data.put("learned", learned);
            NbtCompound pageLearned = new NbtCompound();
            pageLearnedAbilities.getOrDefault(id, Set.of()).forEach(key -> pageLearned.putBoolean(key, true));
            data.put("page_learned", pageLearned);
            NbtCompound slots = new NbtCompound();
            List<String> equipped = equippedAbilities.getOrDefault(id, List.of());
            for (int i = 0; i < 4; i++) slots.putString("slot_" + i, i < equipped.size() ? equipped.get(i) : "");
            data.put("slots", slots);
            NbtCompound cooldowns = new NbtCompound();
            abilityCooldowns.getOrDefault(id, Map.of()).forEach(cooldowns::putLong);
            data.put("cooldowns", cooldowns);
            savedAbilities.put(id.toString(), data);
        }
        nbt.put("abilities", savedAbilities);

        NbtCompound savedLore = new NbtCompound();
        discoveredLore.forEach((playerId, records) -> {
            NbtCompound found = new NbtCompound();
            records.forEach(recordId -> found.putBoolean(recordId, true));
            savedLore.put(playerId.toString(), found);
        });
        nbt.put("discovered_lore", savedLore);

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
