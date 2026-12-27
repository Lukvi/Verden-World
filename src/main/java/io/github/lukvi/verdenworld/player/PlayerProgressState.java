package io.github.lukvi.verdenworld.player;

import io.github.lukvi.verdenworld.core.AbilityLoadoutPolicy;
import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.CharacterProgress;
import io.github.lukvi.verdenworld.core.ExplorationProgress;
import io.github.lukvi.verdenworld.core.LocationDiscoveryProgress;
import io.github.lukvi.verdenworld.core.RegionalReputationPolicy;
import io.github.lukvi.verdenworld.core.MarketStockPolicy;
import io.github.lukvi.verdenworld.core.SkillProgress;
import io.github.lukvi.verdenworld.core.WorldEvent;
import io.github.lukvi.verdenworld.core.WorldEventCalendar;
import io.github.lukvi.verdenworld.core.WorldNewsDelivery;
import io.github.lukvi.verdenworld.core.WorldNewsOrderingPolicy;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtLong;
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
import java.util.TreeSet;
import java.util.UUID;

/** Progresso persistente dos jogadores, guardado uma vez no estado do Overworld. */
public final class PlayerProgressState extends PersistentState {
    private static final String SAVE_ID = "verden_player_progress";
    private static final Type<PlayerProgressState> TYPE =
            new Type<>(PlayerProgressState::new, PlayerProgressState::fromNbt, null);

    public record VillagerBond(UUID id, String name, int affinity, long lastInteractionDay) { }
    public record LycanthropyInfection(UUID entityId, long infectedDay, boolean transformed) { }

    private final Map<UUID, PlayerProgress> players = new HashMap<>();
    private final Map<UUID, CharacterProgress> characterProgress = new HashMap<>();
    private final Map<UUID, ExplorationProgress> exploration = new HashMap<>();
    private final Map<UUID, LocationDiscoveryProgress> discoveredLocations = new HashMap<>();
    private final Map<UUID, Set<UUID>> knownVillagers = new HashMap<>();
    private final Map<UUID, Map<UUID, VillagerBond>> villagerBonds = new HashMap<>();
    private final Map<UUID, LycanthropyInfection> lycanthropyInfections = new HashMap<>();
    private final Map<UUID, Set<String>> completedRequests = new HashMap<>();
    private final Map<UUID, Map<String, Integer>> regionalReputation = new HashMap<>();
    private final Map<UUID, NbtCompound> characterSheets = new HashMap<>();
    private static final int MAX_AURA = 100;
    private static final int AURA_REGEN_INTERVAL_TICKS = 80;
    private final Map<UUID, Integer> aura = new HashMap<>();
    private final Map<UUID, Long> lastAuraTick = new HashMap<>();
    private final Map<UUID, Set<String>> learnedAbilities = new HashMap<>();
    private final Map<UUID, List<String>> equippedAbilities = new HashMap<>();
    private final Map<UUID, Map<String, Long>> abilityCooldowns = new HashMap<>();
    private final Map<UUID, io.github.lukvi.verdenworld.core.CombatShieldPolicy.Shield> combatShields = new HashMap<>();
    private final Map<UUID, Map<String, io.github.lukvi.verdenworld.core.DailyAbilityUsePolicy.Usage>> dailyAbilityUses = new HashMap<>();
    private final Map<UUID, Long> abilityInvulnerabilityUntil = new HashMap<>();
    private final Map<UUID, Map<String, Integer>> abilityUses = new HashMap<>();
    private final List<WorldEvent> worldEvents = new ArrayList<>();
    private final List<WorldNewsDelivery> worldNews = new ArrayList<>();
    private final Map<String, Integer> marketStocks = new HashMap<>();
    private boolean initialResidentsSpawned;
    private final Set<String> populationResidentsSpawned = new HashSet<>();
    private final Map<UUID, Set<String>> discoveredLore = new HashMap<>();
    private long lastAutomaticEventDay;
    private long lastRegionalEconomyDay;

    public static PlayerProgressState get(ServerWorld world) {
        ServerWorld overworld = world.getServer().getOverworld();
        return overworld.getPersistentStateManager().getOrCreate(TYPE, SAVE_ID);
    }

    /** Relógio único para dados persistidos no Overworld, mesmo quando o jogador está noutra dimensão. */
    public static long persistentWorldTime(ServerWorld world) {
        return world.getServer().getOverworld().getTime();
    }

    /** Último dia cuja produção e consumo regionais foram liquidados. */
    public long lastRegionalEconomyDay() { return lastRegionalEconomyDay; }

    /** A liquidação é marcada somente depois de todos os mercados do dia serem processados. */
    public boolean markRegionalEconomyDay(long day) {
        if (day < 1 || day <= lastRegionalEconomyDay) return false;
        lastRegionalEconomyDay = day;
        markDirty();
        return true;
    }

    /** Marca um dia uma única vez para impedir eventos automáticos duplicados após reload. */
    public boolean markAutomaticEventDay(long day) {
        if (day < 1 || day <= lastAutomaticEventDay) return false;
        lastAutomaticEventDay = day;
        markDirty();
        return true;
    }

    /** Mantém apenas uma janela recente de notícias e acontecimentos concluídos. */
    public void pruneExpiredWorldEvents(long currentDay) {
        long cutoff = Math.max(1L, currentDay - 28L);
        Set<String> removed = new HashSet<>();
        worldEvents.removeIf(event -> {
            boolean expired = event.endDayExclusive() <= cutoff;
            if (expired) removed.add(event.id());
            return expired;
        });
        if (!removed.isEmpty()) {
            worldNews.removeIf(delivery -> removed.contains(delivery.eventId()));
            markDirty();
        }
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
 
    public boolean populationResidentSpawned(String residentId) {
        return residentId != null && populationResidentsSpawned.contains(residentId);
    }

    public void markPopulationResidentSpawned(String residentId) {
        if (residentId != null && !residentId.isBlank() && populationResidentsSpawned.add(residentId)) markDirty();
    }

    public boolean discoverLore(UUID playerId, String recordId) {
        if (playerId == null || recordId == null || recordId.isBlank()) return false;
        boolean added = discoveredLore.computeIfAbsent(playerId, ignored -> new HashSet<>()).add(recordId);
        if (added) markDirty();
        return added;
    }

    /** Calendário global persistente, compartilhado por todos os jogadores do mundo. */
    public WorldEventCalendar worldEvents() {
        return WorldEventCalendar.of(worldEvents);
    }

    /** Registra uma ocorrência sem permitir duplicatas ou crescimento ilimitado. */
    public boolean addWorldEvent(WorldEvent event) {
        if (worldEvents.size() >= 256 || worldEvents.stream().anyMatch(existing -> existing.id().equals(event.id())))
            return false;
        worldEvents.add(event);
        worldEvents.sort(Comparator.comparingLong(WorldEvent::startDay)
                .thenComparing(WorldEvent::regionId).thenComparing(WorldEvent::id));
        markDirty();
        return true;
    }

    /** Agenda local inclui notícias que chegaram por uma rota de viagem registrada. */
    public record RegionalNews(WorldEvent event, String carrier, long arrivalDay) { }

    public List<RegionalNews> regionalNews(String regionId, long currentDay, int limit) {
        if (limit <= 0) return List.of();
        String region = regionId == null ? "" : regionId.trim().toLowerCase(java.util.Locale.ROOT);
        List<RegionalNews> visible = new ArrayList<>();
        for (WorldEvent event : worldEvents) {
            if (event.regionId().equals(region)) {
                long arrivalDay = event.startDay();
                if (event.isNewsVisibleOn(currentDay, arrivalDay)) {
                    visible.add(new RegionalNews(event, "moradores locais", arrivalDay));
                }
                continue;
            }
            for (WorldNewsDelivery delivery : worldNews) {
                if (delivery.eventId().equals(event.id()) && delivery.regionId().equals(region)
                        && event.isNewsVisibleOn(currentDay, delivery.arrivalDay())) {
                    visible.add(new RegionalNews(event, delivery.carrier(), delivery.arrivalDay()));
                    break;
                }
            }
        }
        visible.sort(Comparator.comparing(RegionalNews::event, WorldNewsOrderingPolicy.mostRecentFirst()));
        return visible.stream().limit(limit).toList();
    }

    /** Persiste cronogramas de entrega sem duplicar o mesmo aviso na mesma região. */
    public void addWorldNewsDeliveries(List<WorldNewsDelivery> deliveries) {
        boolean changed = false;
        for (WorldNewsDelivery delivery : deliveries) {
            if (worldNews.size() >= 16384) break;
            boolean duplicate = worldNews.stream().anyMatch(existing ->
                    existing.eventId().equals(delivery.eventId()) && existing.regionId().equals(delivery.regionId()));
            if (!duplicate) {
                worldNews.add(delivery);
                changed = true;
            }
        }
        if (changed) markDirty();
    }

    /** Estoque real do mercado por região e dia; cada virada de dia inicia uma nova cotação. */
    public int marketStock(String region, String itemId, long day, int initialStock) {
        if (!MarketStockPolicy.isValidMarketKey(region, itemId, day))
            return MarketStockPolicy.initial(initialStock);
        return marketStocks.getOrDefault(marketStockKey(region, itemId, day),
                MarketStockPolicy.initial(initialStock));
    }

    /**
     * Liquida a economia diária: o estoque de ontem vira o estoque de abertura
     * de hoje, recebendo a produção e o consumo simulados. Uma chave já criada
     * nunca é liquidada duas vezes, inclusive após recarregar o mundo.
     */
    public int settleMarketStock(String region, String itemId, long day,
                                 int initialStock, int dailyDelta) {
        if (!MarketStockPolicy.isValidMarketKey(region, itemId, day))
            return MarketStockPolicy.initial(initialStock);
        String key = marketStockKey(region, itemId, day);
        Integer existing = marketStocks.get(key);
        if (existing != null) return existing;
        int openingStock = MarketStockPolicy.initial(initialStock);
        if (day > 1L) {
            String previousKey = marketStockKey(region, itemId, day - 1L);
            openingStock = marketStocks.getOrDefault(previousKey, openingStock);
        }
        int settled = MarketStockPolicy.adjust(openingStock, dailyDelta);
        marketStocks.put(key, settled);
        pruneMarketStocks(day, key);
        markDirty();
        return settled;
    }

    public int adjustMarketStock(String region, String itemId, long day, int initialStock, int delta) {
        if (!MarketStockPolicy.isValidMarketKey(region, itemId, day))
            return MarketStockPolicy.initial(initialStock);
        String key = marketStockKey(region, itemId, day);
        int updated = MarketStockPolicy.adjust(
                marketStocks.getOrDefault(key, MarketStockPolicy.initial(initialStock)), delta);
        marketStocks.put(key, updated);
        pruneMarketStocks(day, key);
        markDirty();
        return updated;
    }

    private void pruneMarketStocks(long day, String protectedKey) {
        if (marketStocks.size() <= MarketStockPolicy.MAX_ENTRIES) return;
        marketStocks.keySet().removeIf(savedKey ->
                MarketStockPolicy.shouldPruneEntry(savedKey, day, MarketStockPolicy.RETAINED_DAYS));
        MarketStockPolicy.keysToEvictExcept(
                marketStocks.keySet(), MarketStockPolicy.MAX_ENTRIES, protectedKey)
                .forEach(marketStocks::remove);
    }

    private static String marketStockKey(String region, String itemId, long day) {
        String safeRegion = region == null ? "" : region.trim().toLowerCase(java.util.Locale.ROOT);
        return safeRegion + "|" + itemId + "|" + day;
    }

    /** A mordida transmite a infecção; a transformação é resolvida apenas na lua cheia. */
    public boolean infectWithLycanthropy(UUID entityId, long day) {
        if (lycanthropyInfections.containsKey(entityId) || lycanthropyInfections.size() >= 4096) return false;
        lycanthropyInfections.put(entityId, new LycanthropyInfection(entityId, Math.max(1L, day), false));
        markDirty();
        return true;
    }

    public LycanthropyInfection lycanthropyInfection(UUID entityId) {
        return lycanthropyInfections.get(entityId);
    }

    public List<LycanthropyInfection> lycanthropyInfections() {
        return List.copyOf(lycanthropyInfections.values());
    }

    /** O antídoto só interrompe a infecção antes da transformação. */
    public boolean cureLycanthropy(UUID entityId) {
        LycanthropyInfection infection = lycanthropyInfections.get(entityId);
        if (infection == null || infection.transformed()) return false;
        lycanthropyInfections.remove(entityId);
        markDirty();
        return true;
    }

    public boolean markLycanthropyTransformed(UUID entityId) {
        LycanthropyInfection infection = lycanthropyInfections.get(entityId);
        if (infection == null || infection.transformed()) return false;
        lycanthropyInfections.put(entityId,
                new LycanthropyInfection(entityId, infection.infectedDay(), true));
        markDirty();
        return true;
    }

    public void clearLycanthropy(UUID entityId) {
        if (lycanthropyInfections.remove(entityId) != null) markDirty();
    }

    public PlayerProgress get(UUID playerId) {
        return players.getOrDefault(playerId, PlayerProgress.empty());
    }

    /** Progressão geral separada das maestrias de atividades. */
    public CharacterProgress characterProgress(UUID playerId) {
        return characterProgress.getOrDefault(playerId, CharacterProgress.empty());
    }

    public CharacterProgress earnCharacterExperience(UUID playerId, long amount) {
        if (playerId == null || amount <= 0L) return characterProgress(playerId);
        CharacterProgress before = characterProgress(playerId);
        CharacterProgress after = before.addingExperience(amount);
        if (after != before) { characterProgress.put(playerId, after); markDirty(); }
        return after;
    }

    public boolean allocateCharacterAttribute(UUID playerId, CharacterProgress.Attribute attribute) {
        if (playerId == null || attribute == null) return false;
        try {
            characterProgress.put(playerId, characterProgress(playerId).allocating(attribute, 1));
            markDirty();
            return true;
        } catch (IllegalStateException | IllegalArgumentException invalid) { return false; }
    }

    /** Deve ser chamado somente após validar e consumir o Selo de Reorientação. */
    public boolean resetCharacterAttributes(UUID playerId) {
        if (playerId == null) return false;
        CharacterProgress before = characterProgress(playerId);
        CharacterProgress after = before.resettingAttributes();
        if (after == before) return false;
        characterProgress.put(playerId, after);
        markDirty();
        return true;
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
    public int aura(UUID playerId, int maximum) {
        int safeMaximum = Math.max(1, maximum);
        int current = aura.getOrDefault(playerId, safeMaximum);
        if (current > safeMaximum) {
            aura.put(playerId, safeMaximum);
            markDirty();
            return safeMaximum;
        }
        return Math.max(0, current);
    }
    public int maxAura() { return MAX_AURA; }
    public int maxAura(int spiritBonus) { return MAX_AURA + Math.max(0, Math.min(100, spiritBonus)); }

    /** Recupera Aura usando a capacidade e o intervalo derivados dos atributos. */
    public int regenerateAura(UUID playerId, long worldTick) {
        return regenerateAura(playerId, worldTick, MAX_AURA, AURA_REGEN_INTERVAL_TICKS);
    }

    public int regenerateAura(UUID playerId, long worldTick, int maximum, int intervalTicks) {
        int safeMaximum = Math.max(1, maximum);
        int safeInterval = Math.max(1, intervalTicks);
        long previous = lastAuraTick.getOrDefault(playerId, worldTick);
        if (!lastAuraTick.containsKey(playerId)) {
            lastAuraTick.put(playerId, worldTick);
            aura.putIfAbsent(playerId, safeMaximum);
            markDirty();
            return aura(playerId, safeMaximum);
        }
        int current = aura(playerId, safeMaximum);
        if (current >= safeMaximum) {
            if (worldTick - previous >= safeInterval) {
                lastAuraTick.put(playerId, worldTick);
                markDirty();
            }
            return safeMaximum;
        }
        long elapsed = Math.max(0L, worldTick - previous);
        int restored = (int) Math.min((long) (safeMaximum - current), elapsed / safeInterval);
        if (restored > 0) {
            aura.put(playerId, current + restored);
            lastAuraTick.put(playerId, previous + (long) restored * safeInterval);
            markDirty();
        }
        return aura(playerId, safeMaximum);
    }

    public void restoreAura(UUID playerId, int amount, int maximum) {
        aura.put(playerId, Math.min(Math.max(1, maximum), aura(playerId, maximum) + Math.max(0, amount)));
        markDirty();
    }

    public void clearSlot(UUID playerId, int slot) {
        List<String> slots = new ArrayList<>(equippedAbilities.getOrDefault(playerId, List.of()));
        if (slot < 0 || slot >= slots.size()) return;
        slots.set(slot, "");
        equippedAbilities.put(playerId, slots);
        markDirty();
    }

    /** Define classe e subclasse preservando raça e perícias já anotadas na ficha. */
    public void choosePath(UUID playerId, String characterClass, String subclass) {
        NbtCompound sheet = characterSheets.containsKey(playerId) ? characterSheets.get(playerId).copy() : new NbtCompound();
        sheet.putInt("schema_version", 1);
        sheet.putString("class", characterClass);
        sheet.putString("subclass", subclass);
        characterSheets.put(playerId, sheet);
        markDirty();
    }

    public boolean spendAura(UUID playerId, int amount) {
        return spendAura(playerId, amount, MAX_AURA);
    }

    public boolean spendAura(UUID playerId, int amount, int maximum) {
        if (amount < 0) return false;
        int current = aura(playerId, maximum);
        if (current < amount) return false;
        aura.put(playerId, current - amount);
        markDirty();
        return true;
    }

    public boolean learnAbility(UUID playerId, String abilityId) {
        boolean added = learnedAbilities.computeIfAbsent(playerId, ignored -> new HashSet<>()).add(abilityId);
        if (added) markDirty();
        return added;
    }
    public boolean knowsAbility(UUID playerId, String abilityId) {
        return learnedAbilities.getOrDefault(playerId, Set.of()).contains(abilityId);
    }

    /** Propriedade persistida de habilidades adquiridas pelo grimório (compra ou Mestre). */
    public int abilityUses(UUID playerId, String abilityId) {
        return abilityUses.getOrDefault(playerId, Map.of()).getOrDefault(abilityId, 0);
    }

    /** Devolve o total depois de somar este uso. */
    public int addAbilityUse(UUID playerId, String abilityId) {
        int uses = abilityUses.computeIfAbsent(playerId, id -> new HashMap<>()).merge(abilityId, 1, Integer::sum);
        markDirty();
        return uses;
    }

    public boolean learnGrimoireAbility(UUID playerId, String abilityId) {
        return learnAbility(playerId, abilityId);
    }

    public boolean knowsGrimoireAbility(UUID playerId, String abilityId) {
        return knowsAbility(playerId, abilityId);
    }
    public Set<String> learnedAbilities(UUID playerId) {
        return Set.copyOf(learnedAbilities.getOrDefault(playerId, Set.of()));
    }
    public List<String> equippedAbilities(UUID playerId) {
        return List.copyOf(equippedAbilities.getOrDefault(playerId, List.of()));
    }
    public boolean equipAbility(UUID playerId, int slot, String abilityId, int slotCount) {
        return equipAbility(playerId, slot, abilityId, slotCount, false);
    }

    /** A ficha pode equipar capacidades inatas sem gravá-las como compras do grimório. */
    public boolean equipAbility(UUID playerId, int slot, String abilityId, int slotCount, boolean innate) {
        if (!innate && !knowsAbility(playerId, abilityId)) return false;
        AbilityLoadoutPolicy.Result result = AbilityLoadoutPolicy.equip(
                equippedAbilities.getOrDefault(playerId, List.of()), abilityId, slot, slotCount);
        if (!result.valid()) return false;
        if (!result.slots().equals(equippedAbilities.getOrDefault(playerId, List.of()))) {
            equippedAbilities.put(playerId, new ArrayList<>(result.slots()));
            markDirty();
        }
        return true;
    }
    /** Ativa uma barreira por quantidade de golpes; expiresAtTick=0 significa sem duração textual. */
    public void applyCombatShield(UUID playerId, int hits, long expiresAtTick) {
        combatShields.put(playerId, new io.github.lukvi.verdenworld.core.CombatShieldPolicy.Shield(hits, expiresAtTick));
        markDirty();
    }

    /** Consome uma carga apenas quando um ataque válido é absorvido. */
    public boolean consumeCombatShieldHit(UUID playerId, long worldTick) {
        var current = combatShields.get(playerId);
        if (current == null) return false;
        var result = io.github.lukvi.verdenworld.core.CombatShieldPolicy.absorb(current, worldTick, true);
        if (result.next() == null) combatShields.remove(playerId);
        else combatShields.put(playerId, result.next());
        if (result.blocked() || result.next() == null) markDirty();
        return result.blocked();
    }

    public boolean canUseDailyAbility(UUID playerId, String abilityId, long day, int dailyLimit) {
        var usage = dailyAbilityUses.getOrDefault(playerId, Map.of()).get(abilityId);
        return io.github.lukvi.verdenworld.core.DailyAbilityUsePolicy.canUse(usage, day, dailyLimit);
    }

    public boolean recordDailyAbilityUse(UUID playerId, String abilityId, long day, int dailyLimit) {
        Map<String, io.github.lukvi.verdenworld.core.DailyAbilityUsePolicy.Usage> uses =
                dailyAbilityUses.computeIfAbsent(playerId, ignored -> new HashMap<>());
        var result = io.github.lukvi.verdenworld.core.DailyAbilityUsePolicy.consume(uses.get(abilityId), day, dailyLimit);
        if (!result.allowed()) return false;
        uses.put(abilityId, result.next());
        markDirty();
        return true;
    }

    public void applyAbilityInvulnerability(UUID playerId, long expiresAtTick) {
        if (expiresAtTick < 1L) throw new IllegalArgumentException("Expiração inválida");
        abilityInvulnerabilityUntil.put(playerId, expiresAtTick);
        markDirty();
    }

    public boolean isAbilityInvulnerable(UUID playerId, long worldTick) {
        Long until = abilityInvulnerabilityUntil.get(playerId);
        if (until == null) return false;
        if (worldTick < until) return true;
        abilityInvulnerabilityUntil.remove(playerId);
        markDirty();
        return false;
    }

    public long remainingAbilityCooldownTicks(UUID playerId, String abilityId, long worldTick) {
        long until = abilityCooldowns.getOrDefault(playerId, Map.of()).getOrDefault(abilityId, 0L);
        return Math.max(0L, until - worldTick);
    }

    public boolean isAbilityOnCooldown(UUID playerId, String abilityId, long worldTick) {
        return abilityCooldowns.getOrDefault(playerId, Map.of()).getOrDefault(abilityId, 0L) > worldTick;
    }
    public void setAbilityCooldown(UUID playerId, String abilityId, long untilTick) {
        Map<String, Long> cooldowns = abilityCooldowns.computeIfAbsent(playerId, ignored -> new HashMap<>());
        if (cooldowns.size() > 256) {
            long expiredBefore = untilTick - io.github.lukvi.verdenworld.core.VerdenCalendar.TICKS_PER_DAY;
            cooldowns.entrySet().removeIf(entry -> entry.getKey().startsWith("animal-care:")
                    && entry.getValue() <= expiredBefore);
        }
        cooldowns.put(abilityId, untilTick);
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

    /** Registra uma localidade nomeada e o primeiro dia de visita, uma única vez por jogador. */
    public boolean discoverLocation(UUID playerId, String locationId, long worldDay) {
        LocationDiscoveryProgress before = discoveredLocations.getOrDefault(
                playerId, LocationDiscoveryProgress.empty());
        LocationDiscoveryProgress after = before.discovering(locationId, worldDay);
        if (after == before) return false;
        discoveredLocations.put(playerId, after);
        markDirty();
        return true;
    }

    /** Compatibilidade para chamadas sem calendário: o dia fica desconhecido (zero). */
    public boolean discoverLocation(UUID playerId, String locationId) {
        return discoverLocation(playerId, locationId, 0L);
    }

    public int discoveredLocationCount(UUID playerId) {
        return discoveredLocations.getOrDefault(playerId, LocationDiscoveryProgress.empty())
                .discoveredCount();
    }

    public boolean hasDiscoveredLocation(UUID playerId, String locationId) {
        return discoveredLocations.getOrDefault(playerId, LocationDiscoveryProgress.empty())
                .hasDiscovered(locationId);
    }

    /** IDs das localidades descobertas, em ordem estável, para sincronizar o atlas. */
    public String[] discoveredLocationIds(UUID playerId) {
        return discoveredLocations.getOrDefault(playerId, LocationDiscoveryProgress.empty()).toArray();
    }

    public long firstLocationDiscoveryDay(UUID playerId, String locationId) {
        return discoveredLocations.getOrDefault(playerId, LocationDiscoveryProgress.empty())
                .firstDiscoveredDay(locationId);
    }

    public String[] recentlyDiscoveredLocations(UUID playerId, int limit) {
        return discoveredLocations.getOrDefault(playerId, LocationDiscoveryProgress.empty())
                .recentlyDiscovered(limit);
    }

    /** Registra uma conversa/interação por dia. A primeira apresentação também é guardada. */
    public boolean interactWithVillager(UUID playerId, UUID villagerId, String name, long worldDay) {
        return interactWithVillager(playerId, villagerId, name, worldDay, 1);
    }

    /** O bônus de Carisma é aplicado uma vez por dia, sem permitir overflow de afinidade. */
    public boolean interactWithVillager(UUID playerId, UUID villagerId, String name,
                                        long worldDay, int affinityGain) {
        Set<UUID> contacts = knownVillagers.computeIfAbsent(playerId, ignored -> new HashSet<>());
        boolean firstMeeting = contacts.add(villagerId);
        Map<UUID, VillagerBond> bonds = villagerBonds.computeIfAbsent(playerId, ignored -> new HashMap<>());
        VillagerBond previous = bonds.get(villagerId);
        String safeName = name == null || name.isBlank() ? "Morador" : name;
        int gain = Math.max(1, Math.min(4, affinityGain));
        if (previous == null) {
            bonds.put(villagerId, new VillagerBond(villagerId, safeName, gain, worldDay));
            markDirty();
            return firstMeeting;
        }
        if (worldDay > previous.lastInteractionDay()) {
            int nextAffinity = previous.affinity() > Integer.MAX_VALUE - gain
                    ? Integer.MAX_VALUE : previous.affinity() + gain;
            bonds.put(villagerId, new VillagerBond(villagerId, safeName, nextAffinity, worldDay));
            markDirty();
        } else if (!previous.name().equals(safeName)) {
            bonds.put(villagerId, new VillagerBond(villagerId, safeName,
                    previous.affinity(), previous.lastInteractionDay()));
            markDirty();
        }
        return firstMeeting;
    }

    /** Soma afinidade fora do limite diário de conversa, como a de um presente. */
    public int addAffinity(UUID playerId, UUID villagerId, String name, long worldDay, int gain) {
        knownVillagers.computeIfAbsent(playerId, ignored -> new HashSet<>()).add(villagerId);
        Map<UUID, VillagerBond> bonds = villagerBonds.computeIfAbsent(playerId, ignored -> new HashMap<>());
        VillagerBond previous = bonds.get(villagerId);
        int affinity = (previous == null ? 0 : previous.affinity()) + Math.max(0, gain);
        bonds.put(villagerId, new VillagerBond(villagerId, name, affinity,
                previous == null ? worldDay : previous.lastInteractionDay()));
        markDirty();
        return affinity;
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

    /** Reputação independente por região; valores são progresso de gameplay. */
    public int regionalReputation(UUID playerId, String region) {
        String key = normalizeRegion(region);
        if (key.isEmpty()) return 0;
        return regionalReputation.getOrDefault(playerId, Map.of()).getOrDefault(key, 0);
    }

    public int earnRegionalReputation(UUID playerId, String region, int amount) {
        String key = normalizeRegion(region);
        if (key.isEmpty() || amount <= 0) return regionalReputation(playerId, region);
        Map<String, Integer> regions = regionalReputation.computeIfAbsent(playerId, ignored -> new HashMap<>());
        if (!regions.containsKey(key) && regions.size() >= 256) return 0;
        int before = regions.getOrDefault(key, 0);
        int after = RegionalReputationPolicy.increase(before, amount);
        if (after != before) {
            regions.put(key, after);
            markDirty();
        }
        return after;
    }

    private static String normalizeRegion(String region) {
        return region == null ? "" : region.trim().toLowerCase(java.util.Locale.ROOT);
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
        state.lastAutomaticEventDay = Math.max(0L, nbt.getLong("last_automatic_event_day"));
        state.lastRegionalEconomyDay = Math.max(0L, nbt.getLong("last_regional_economy_day"));
        NbtList savedPopulationResidents = nbt.getList("population_residents_spawned", 8);
        for (int i = 0; i < savedPopulationResidents.size(); i++) {
            String residentId = savedPopulationResidents.getString(i);
            if (!residentId.isBlank() && residentId.length() <= 128) state.populationResidentsSpawned.add(residentId);
        }
        NbtCompound savedLore = nbt.getCompound("discovered_lore");
        for (String playerKey : savedLore.getKeys()) {
            try {
                UUID playerId = UUID.fromString(playerKey);
                NbtCompound records = savedLore.getCompound(playerKey);
                Set<String> discovered = new HashSet<>();
                for (String recordId : records.getKeys()) if (records.getBoolean(recordId)) discovered.add(recordId);
                if (!discovered.isEmpty()) state.discoveredLore.put(playerId, discovered);
            } catch (IllegalArgumentException ignored) {
                // Uma chave de jogador inválida não impede carregar as demais descobertas.
            }
        }
        NbtList savedWorldEvents = nbt.getList("world_events", 10);
        for (int i = 0; i < savedWorldEvents.size() && state.worldEvents.size() < 256; i++) {
            NbtCompound savedEvent = savedWorldEvents.getCompound(i);
            try {
                WorldEvent event = new WorldEvent(savedEvent.getString("id"), savedEvent.getString("title"),
                        savedEvent.getString("description"), savedEvent.getString("region"),
                        WorldEvent.Category.valueOf(savedEvent.getString("category")),
                        WorldEvent.Origin.valueOf(savedEvent.getString("origin")),
                        savedEvent.getString("source"), savedEvent.getLong("start_day"),
                        savedEvent.getInt("duration"));
                if (state.worldEvents.stream().noneMatch(existing -> existing.id().equals(event.id())))
                    state.worldEvents.add(event);
            } catch (IllegalArgumentException ignored) {
                // Uma ocorrência corrompida não impede carregar o restante do progresso.
            }
        }
        state.worldEvents.sort(Comparator.comparingLong(WorldEvent::startDay)
                .thenComparing(WorldEvent::regionId).thenComparing(WorldEvent::id));
        NbtList savedNews = nbt.getList("world_news", 10);
        for (int i = 0; i < savedNews.size() && state.worldNews.size() < 16384; i++) {
            NbtCompound savedDelivery = savedNews.getCompound(i);
            try {
                WorldNewsDelivery delivery = new WorldNewsDelivery(savedDelivery.getString("event_id"),
                        savedDelivery.getString("region"), savedDelivery.getLong("arrival_day"),
                        savedDelivery.getString("carrier"));
                if (state.worldNews.stream().noneMatch(existing ->
                        existing.eventId().equals(delivery.eventId()) && existing.regionId().equals(delivery.regionId())))
                    state.worldNews.add(delivery);
            } catch (IllegalArgumentException ignored) {
                // Uma rota corrompida não impede carregar o restante do calendário.
            }
        }
        NbtCompound savedMarketStocks = nbt.getCompound("market_stocks");
        TreeSet<String> retainedMarketKeys = new TreeSet<>(MarketStockPolicy::compareAge);
        for (String key : savedMarketStocks.getKeys()) {
            int stock = savedMarketStocks.getInt(key);
            if (!MarketStockPolicy.isValidSavedEntry(key, stock)) continue;
            String oldest = retainedMarketKeys.isEmpty() ? null : retainedMarketKeys.first();
            if (!MarketStockPolicy.shouldKeepCandidate(key, oldest, retainedMarketKeys.size(),
                    MarketStockPolicy.MAX_ENTRIES)) continue;
            if (retainedMarketKeys.size() >= MarketStockPolicy.MAX_ENTRIES) {
                String evicted = retainedMarketKeys.pollFirst();
                state.marketStocks.remove(evicted);
            }
            retainedMarketKeys.add(key);
            state.marketStocks.put(key, stock);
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

        NbtCompound savedDiscoveredLocations = nbt.getCompound("discovered_locations");
        for (String playerKey : savedDiscoveredLocations.getKeys()) {
            try {
                UUID playerId = UUID.fromString(playerKey);
                NbtCompound savedLocations = savedDiscoveredLocations.getCompound(playerKey);
                String[] ids = savedLocations.getKeys().toArray(String[]::new);
                long[] days = new long[ids.length];
                for (int i = 0; i < ids.length; i++) {
                    // Saves anteriores armazenavam booleanos; eles continuam descobertos, mas sem data conhecida.
                    if (savedLocations.get(ids[i]) instanceof NbtLong savedDay) days[i] = savedDay.longValue();
                }
                LocationDiscoveryProgress progress = LocationDiscoveryProgress.fromLocationRecords(ids, days);
                if (progress.discoveredCount() > 0) state.discoveredLocations.put(playerId, progress);
            } catch (IllegalArgumentException ignored) {
                // UUID inválido ou entrada malformada não impede carregar o restante do mundo.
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

        NbtCompound savedInfections = nbt.getCompound("lycanthropy_infections");
        for (String entityKey : savedInfections.getKeys()) {
            try {
                UUID entityId = UUID.fromString(entityKey);
                NbtCompound saved = savedInfections.getCompound(entityKey);
                state.lycanthropyInfections.put(entityId, new LycanthropyInfection(entityId,
                        Math.max(1L, saved.getLong("infected_day")), saved.getBoolean("transformed")));
            } catch (IllegalArgumentException ignored) {
                // Um registro inválido não impede carregar os demais.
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
        NbtCompound savedShields = nbt.getCompound("combat_shields");
        for (String key : savedShields.getKeys()) {
            try {
                UUID id = UUID.fromString(key);
                NbtCompound data = savedShields.getCompound(key);
                int hits = data.getInt("hits");
                long expiresAt = Math.max(0L, data.getLong("expires_at"));
                state.combatShields.put(id, new io.github.lukvi.verdenworld.core.CombatShieldPolicy.Shield(hits, expiresAt));
            } catch (IllegalArgumentException ignored) { }
        }

        NbtCompound savedUses = nbt.getCompound("ability_uses");
        for (String player : savedUses.getKeys()) {
            try {
                NbtCompound entries = savedUses.getCompound(player);
                Map<String, Integer> uses = new HashMap<>();
                for (String ability : entries.getKeys()) uses.put(ability, entries.getInt(ability));
                state.abilityUses.put(UUID.fromString(player), uses);
            } catch (IllegalArgumentException ignored) {
                // Identificador inválido no save: ignora só esta entrada.
            }
        }
        NbtCompound savedDailyUses = nbt.getCompound("ability_daily_uses");
        for (String playerKey : savedDailyUses.getKeys()) {
            try {
                UUID playerId = UUID.fromString(playerKey);
                NbtCompound abilities = savedDailyUses.getCompound(playerKey);
                Map<String, io.github.lukvi.verdenworld.core.DailyAbilityUsePolicy.Usage> uses = new HashMap<>();
                for (String abilityId : abilities.getKeys()) {
                    NbtCompound saved = abilities.getCompound(abilityId);
                    try {
                        uses.put(abilityId, new io.github.lukvi.verdenworld.core.DailyAbilityUsePolicy.Usage(
                                saved.getLong("day"), saved.getInt("count")));
                    } catch (IllegalArgumentException ignored) { }
                }
                if (!uses.isEmpty()) state.dailyAbilityUses.put(playerId, uses);
            } catch (IllegalArgumentException ignored) { }
        }
        NbtCompound savedInvulnerability = nbt.getCompound("ability_invulnerability");
        for (String playerKey : savedInvulnerability.getKeys()) {
            try {
                UUID playerId = UUID.fromString(playerKey);
                long until = savedInvulnerability.getLong(playerKey);
                if (until > 0L) state.abilityInvulnerabilityUntil.put(playerId, until);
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

        NbtCompound savedReputation = nbt.getCompound("regional_reputation");
        for (String playerKey : savedReputation.getKeys()) {
            try {
                UUID playerId = UUID.fromString(playerKey);
                NbtCompound regions = savedReputation.getCompound(playerKey);
                Map<String, Integer> values = new HashMap<>();
                for (String region : regions.getKeys()) {
                    String normalized = normalizeRegion(region);
                    if (!normalized.isEmpty() && values.size() < 256)
                        values.put(normalized, Math.max(0, Math.min(
                                RegionalReputationPolicy.MAX_REPUTATION, regions.getInt(region))));
                }
                if (!values.isEmpty()) state.regionalReputation.put(playerId, values);
            } catch (IllegalArgumentException ignored) {
                // Uma chave inválida não impede carregar o restante do progresso.
            }
        }
        NbtCompound savedCharacterProgress = nbt.getCompound("character_progress");
        for (String playerKey : savedCharacterProgress.getKeys()) {
            try {
                UUID playerId = UUID.fromString(playerKey);
                NbtCompound saved = savedCharacterProgress.getCompound(playerKey);
                Map<CharacterProgress.Attribute, java.math.BigInteger> attributes = new HashMap<>();
                NbtCompound savedAttributes = saved.getCompound("attributes");
                for (CharacterProgress.Attribute attribute : CharacterProgress.Attribute.values()) {
                    if (!savedAttributes.contains(attribute.name())) continue;
                    try {
                        java.math.BigInteger value = new java.math.BigInteger(savedAttributes.getString(attribute.name()));
                        if (value.signum() >= 0) attributes.put(attribute, value);
                    } catch (NumberFormatException ignored) { }
                }
                state.characterProgress.put(playerId,
                        CharacterProgress.restore(saved.getString("experience"), attributes));
            } catch (IllegalArgumentException ignored) { }
        }

        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        nbt.putBoolean("initial_residents_spawned", initialResidentsSpawned);
        NbtList savedPopulationResidents = new NbtList();
        populationResidentsSpawned.stream().sorted().forEach(id -> savedPopulationResidents.add(net.minecraft.nbt.NbtString.of(id)));
        nbt.put("population_residents_spawned", savedPopulationResidents);
        NbtCompound savedLore = new NbtCompound();
        discoveredLore.forEach((playerId, records) -> {
            NbtCompound savedRecords = new NbtCompound();
            records.forEach(id -> savedRecords.putBoolean(id, true));
            savedLore.put(playerId.toString(), savedRecords);
        });
        nbt.put("discovered_lore", savedLore);
        nbt.putLong("last_automatic_event_day", lastAutomaticEventDay);
        nbt.putLong("last_regional_economy_day", lastRegionalEconomyDay);
        NbtList savedWorldEvents = new NbtList();
        for (WorldEvent event : worldEvents) {
            NbtCompound savedEvent = new NbtCompound();
            savedEvent.putString("id", event.id());
            savedEvent.putString("title", event.title());
            savedEvent.putString("description", event.description());
            savedEvent.putString("region", event.regionId());
            savedEvent.putString("category", event.category().name());
            savedEvent.putString("origin", event.origin().name());
            savedEvent.putString("source", event.sourceReference());
            savedEvent.putLong("start_day", event.startDay());
            savedEvent.putInt("duration", event.durationDays());
            savedWorldEvents.add(savedEvent);
        }
        nbt.put("world_events", savedWorldEvents);
        NbtList savedNews = new NbtList();
        for (WorldNewsDelivery delivery : worldNews) {
            NbtCompound savedDelivery = new NbtCompound();
            savedDelivery.putString("event_id", delivery.eventId());
            savedDelivery.putString("region", delivery.regionId());
            savedDelivery.putLong("arrival_day", delivery.arrivalDay());
            savedDelivery.putString("carrier", delivery.carrier());
            savedNews.add(savedDelivery);
        }
        nbt.put("world_news", savedNews);
        NbtCompound savedMarketStocks = new NbtCompound();
        marketStocks.forEach(savedMarketStocks::putInt);
        nbt.put("market_stocks", savedMarketStocks);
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

        NbtCompound savedDiscoveredLocations = new NbtCompound();
        discoveredLocations.forEach((playerId, progress) -> {
            NbtCompound locations = new NbtCompound();
            String[] ids = progress.toArray();
            long[] days = progress.daysArray();
            for (int i = 0; i < ids.length; i++) locations.putLong(ids[i], days[i]);
            savedDiscoveredLocations.put(playerId.toString(), locations);
        });
        nbt.put("discovered_locations", savedDiscoveredLocations);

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

        NbtCompound savedInfections = new NbtCompound();
        lycanthropyInfections.forEach((entityId, infection) -> {
            NbtCompound saved = new NbtCompound();
            saved.putLong("infected_day", infection.infectedDay());
            saved.putBoolean("transformed", infection.transformed());
            savedInfections.put(entityId.toString(), saved);
        });
        nbt.put("lycanthropy_infections", savedInfections);

        NbtCompound savedSheets = new NbtCompound();
        characterSheets.forEach((playerId, sheet) -> savedSheets.put(playerId.toString(), sheet.copy()));
        nbt.put("character_sheets", savedSheets);

        NbtCompound savedCharacterProgress = new NbtCompound();
        characterProgress.forEach((playerId, progress) -> {
            NbtCompound saved = new NbtCompound();
            saved.putString("experience", progress.experience().toString());
            NbtCompound attributes = new NbtCompound();
            progress.attributes().forEach((attribute, value) ->
                    attributes.putString(attribute.name(), value.toString()));
            saved.put("attributes", attributes);
            savedCharacterProgress.put(playerId.toString(), saved);
        });
        nbt.put("character_progress", savedCharacterProgress);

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

        NbtCompound savedShields = new NbtCompound();
        combatShields.forEach((playerId, shield) -> {
            NbtCompound data = new NbtCompound();
            data.putInt("hits", shield.hitsRemaining());
            data.putLong("expires_at", shield.expiresAtTick());
            savedShields.put(playerId.toString(), data);
        });
        nbt.put("combat_shields", savedShields);

        NbtCompound savedDailyUses = new NbtCompound();
        dailyAbilityUses.forEach((playerId, abilities) -> {
            NbtCompound saved = new NbtCompound();
            abilities.forEach((abilityId, usage) -> {
                NbtCompound entry = new NbtCompound();
                entry.putLong("day", usage.day());
                entry.putInt("count", usage.count());
                saved.put(abilityId, entry);
            });
            savedDailyUses.put(playerId.toString(), saved);
        });
        nbt.put("ability_daily_uses", savedDailyUses);
        NbtCompound savedUses = new NbtCompound();
        abilityUses.forEach((playerId, uses) -> {
            NbtCompound entries = new NbtCompound();
            uses.forEach(entries::putInt);
            savedUses.put(playerId.toString(), entries);
        });
        nbt.put("ability_uses", savedUses);
        NbtCompound savedInvulnerability = new NbtCompound();
        abilityInvulnerabilityUntil.forEach((playerId, until) -> savedInvulnerability.putLong(playerId.toString(), until));
        nbt.put("ability_invulnerability", savedInvulnerability);

        NbtCompound savedRequests = new NbtCompound();
        completedRequests.forEach((playerId, completed) -> {
            NbtCompound requests = new NbtCompound();
            completed.forEach(requestId -> requests.putBoolean(requestId, true));
            savedRequests.put(playerId.toString(), requests);
        });
        nbt.put("completed_requests", savedRequests);

        NbtCompound savedReputation = new NbtCompound();
        regionalReputation.forEach((playerId, regions) -> {
            NbtCompound values = new NbtCompound();
            regions.forEach(values::putInt);
            savedReputation.put(playerId.toString(), values);
        });
        nbt.put("regional_reputation", savedReputation);
        return nbt;
    }
}
