package io.github.lukvi.verdenworld.entity;

import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.EntityData;
import net.minecraft.util.math.Vec3d;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.ai.brain.WalkTarget;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.EntityType;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import io.github.lukvi.verdenworld.core.NpcSheet;
import io.github.lukvi.verdenworld.compat.AnotherFurnitureSeatCompat;
import io.github.lukvi.verdenworld.compat.HandcraftedSeatCompat;
import io.github.lukvi.verdenworld.compat.ImmersiveFurnitureSeatCompat;
import io.github.lukvi.verdenworld.event.ResidentConversationService;
import io.github.lukvi.verdenworld.event.ResidentAidService;
import io.github.lukvi.verdenworld.event.NpcCombatService;
import io.github.lukvi.verdenworld.event.PartyService;
import io.github.lukvi.verdenworld.event.RelationshipService;
import io.github.lukvi.verdenworld.core.PartyPolicy;
import io.github.lukvi.verdenworld.core.DailyRoutine;
import io.github.lukvi.verdenworld.core.TravelerDeparturePolicy;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import net.minecraft.server.world.ServerWorld;
import java.util.UUID;

/**
 * Habitante de Verden: mantém a IA social, agenda e navegação base de um aldeão,
 * mas recebe renderização de jogador, skin individual e perfil próprio.
 */
public final class VerdenResidentEntity extends VillagerEntity {
    /** Passo de gente: o mesmo dos aldeões do Minecraft. */
    public static final double BASE_SPEED = 0.5;
    private static final TrackedData<String> PROFILE_ID = DataTracker.registerData(
            VerdenResidentEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<Boolean> INTRODUCTION_CROWD = DataTracker.registerData(
            VerdenResidentEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Integer> INTRODUCTION_CROWD_SLOT = DataTracker.registerData(
            VerdenResidentEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** A fala do balão sobre a cabeça; vazia quando ninguém está falando. */
    private static final TrackedData<String> SPEECH = DataTracker.registerData(
            VerdenResidentEntity.class, TrackedDataHandlerRegistry.STRING);
    private int speechTicks;
    private String routineDestination = "";
    private BlockPos homeAnchor;
    /** Onde o figurante apareceu: a rotina de quem não tem casa acontece por perto. */
    private BlockPos ambientAnchor;
    private String homeAnchorDimension;
    private long lastWorkshopProductionTick = Long.MIN_VALUE;
    private final io.github.lukvi.verdenworld.core.WorkshopCooldownLedger workshopCooldowns =
            new io.github.lukvi.verdenworld.core.WorkshopCooldownLedger();
    private long travelerDepartureTick = Long.MAX_VALUE;
    private ResidentIdentity identity;
    private String givenName = "";
    private boolean identityEquipmentAssigned;
    private UUID introductionCrowdOwner;
    private BlockPos introductionCrowdAnchor;
    private BlockPos introductionCrowdTarget;
    private int introductionCrowdSlot = -1;
    private BlockPos routineStorageCache;
    private long routineStorageCacheUntil;
    private boolean routineStorageScanCached;

    public VerdenResidentEntity(EntityType<? extends VillagerEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(PROFILE_ID, ResidentProfile.AMALIA.id());
        builder.add(INTRODUCTION_CROWD, false);
        builder.add(INTRODUCTION_CROWD_SLOT, -1);
        builder.add(SPEECH, "");
    }

    /** Mostra um balão de fala por {@code ticks}. */
    public void say(String text, int ticks) {
        dataTracker.set(SPEECH, text);
        speechTicks = ticks;
    }

    public String getSpeech() {
        return dataTracker.get(SPEECH);
    }

    /** Marca um figurante temporário da abertura, sem lhe atribuir profissão ou equipamento de combate. */
    public void assignIntroductionCrowd(UUID owner, BlockPos anchor, int slot, ResidentProfile profile) {
        if (owner == null || anchor == null || profile == null || slot < 0) {
            throw new IllegalArgumentException("Dados inválidos para figurante cinematográfico");
        }
        introductionCrowdOwner = owner;
        introductionCrowdAnchor = anchor.toImmutable();
        introductionCrowdTarget = null;
        introductionCrowdSlot = slot;
        dataTracker.set(INTRODUCTION_CROWD, true);
        dataTracker.set(INTRODUCTION_CROWD_SLOT, slot);
        dataTracker.set(PROFILE_ID, profile.id());
        setCustomNameVisible(false);
        setInvulnerable(true);
        setPersistent();
    }

    public UUID getIntroductionCrowdOwner() { return introductionCrowdOwner; }
    public boolean isIntroductionCrowd() { return dataTracker.get(INTRODUCTION_CROWD); }
    public int getIntroductionCrowdSlot() { return dataTracker.get(INTRODUCTION_CROWD_SLOT); }

    public void assignProfile(ResidentProfile profile) {
        dataTracker.set(PROFILE_ID, profile.id());
        setCustomName(net.minecraft.text.Text.literal(profile.displayName()));
        setCustomNameVisible(true);
        if (identity == null) identity = ResidentIdentity.generate(getUuid());
        applyIdentityEquipment();
        setPersistent();
    }

    public String getProfileId() {
        return dataTracker.get(PROFILE_ID);
    }

    public ResidentProfile getResidentProfile() {
        return ResidentProfile.byId(getProfileId());
    }

    /** O nome próprio, guardado com o morador desde a primeira vez que é pedido. */
    public String getGivenName() {
        String profile = getProfileId();
        // Quem já tem nome nos perfis do mod continua com ele.
        if ("amalia".equals(profile) || "tomas".equals(profile) || "ivo".equals(profile))
            return getResidentProfile().displayName();
        if (givenName.isEmpty()) givenName = NpcSheet.name(getUuid(), getIdentity().race());
        return givenName;
    }

    /** Para quem entra numa família e passa a usar o sobrenome da casa. */
    public void setGivenName(String name) {
        givenName = name;
    }

    /** Depois da primeira conversa, a plaquinha passa a mostrar o nome além do ofício. */
    public void introduceSelf() {
        String job = getResidentProfile().displayName();
        if (getCustomName() != null && getCustomName().getString().equals(job) && !getGivenName().equals(job)) {
            setCustomName(net.minecraft.text.Text.literal(getGivenName() + ", " + job.toLowerCase(java.util.Locale.ROOT)));
            setCustomNameVisible(true);
        }
    }

    public ResidentIdentity getIdentity() {
        if (identity == null) identity = ResidentIdentity.generate(getUuid());
        return identity;
    }

    /** O ovo de habitante gera um morador comum, já com nome, temperamento e aparência. */
    @Override
    public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason reason,
                                 EntityData data) {
        EntityData result = super.initialize(world, difficulty, reason, data);
        if (reason == SpawnReason.SPAWN_EGG) {
            assignProfile(ResidentProfile.ambientLocal("ovo", random.nextInt(1000)));
            assignIdentity("");
        }
        return result;
    }

    public void assignIdentity(String locationId) {
        identity = ResidentIdentity.generate(getUuid(), locationId);
        applyIdentityEquipment();
    }

    /**
     * Adaptação visual baseada no campo de armas da subclasse do Tomo.
     * Quem sai armado também luta (veja reactToDanger); a maioria continua
     * desarmada, sem transformar todo morador em guarda.
     */
    private void applyIdentityEquipment() {
        if (identity == null) return;
        equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0F);
        if (ResidentProfile.NAGDAAR_PATROL.id().equals(getProfileId())) {
            // Equipamento simples de gameplay para tornar a patrulha legível;
            // não estabelece armadura ou padrão militar canônico.
            equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
            setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0F);
            identityEquipmentAssigned = true;
            return;
        }
        if (ResidentProfile.MARKET_VENDOR.id().equals(getProfileId())) {
            // Comerciantes permanecem desarmados; a identidade aleatória não os converte em combatentes.
            identityEquipmentAssigned = true;
            return;
        }
        // A maioria dos moradores comuns permanece desarmada; viajantes e uma
        // minoria aleatória podem portar equipamento de sua subclasse RPG.
        if (!"traveler".equals(getProfileId()) && Math.floorMod(getUuid().hashCode(), 5) != 0) {
            identityEquipmentAssigned = true;
            return;
        }
        var characterClass = io.github.lukvi.verdenworld.VerdenWorldMod.rpgCanon()
                .characterClass(identity.characterClass());
        if (characterClass == null) return;
        var subclass = characterClass.subclasses().get(identity.subclass());
        if (subclass == null) return;

        String weapons = subclass.weapons().toLowerCase(java.util.Locale.ROOT);
        ItemStack item = ItemStack.EMPTY;
        if (weapons.contains("arco") || weapons.contains("bestas")) {
            item = new ItemStack(weapons.contains("bestas") && !weapons.contains("arco")
                    ? Items.CROSSBOW : Items.BOW);
        } else if (weapons.contains("adagas") || weapons.contains("espadas")
                || weapons.contains("espada")) {
            item = new ItemStack(Items.IRON_SWORD);
        } else if (weapons.contains("machados")) {
            item = new ItemStack(Items.IRON_AXE);
        } else if (weapons.contains("lanças")) {
            item = new ItemStack(Items.TRIDENT);
        } else if (weapons.contains("cajados")) {
            item = new ItemStack(Items.STICK);
        } else if (weapons.contains("varinhas")) {
            item = new ItemStack(Items.BLAZE_ROD);
        }
        if (!item.isEmpty()) {
            equipStack(EquipmentSlot.MAINHAND, item);
            setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0F);
        }
        identityEquipmentAssigned = true;
    }

    /**
     * Atualiza o destino da rotina sem interromper a navegação a cada consulta.
     * Retorna true somente quando o destino realmente mudou.
     */
    public boolean updateRoutineDestination(String destinationKey) {
        if (destinationKey == null || destinationKey.equals(routineDestination)) return false;
        // A troca de agenda precisa liberar assentos antes de a IA tentar caminhar.
        // Sem isso, um residente montado permaneceria preso à cadeira e nunca
        // alcançaria a distância necessária para executar a próxima atividade.
        AnotherFurnitureSeatCompat.standUp(this);
        HandcraftedSeatCompat.standUp(this);
        ImmersiveFurnitureSeatCompat.standUp(this);
        routineDestination = destinationKey;
        getNavigation().stop();
        return true;
    }

    public String getRoutineDestination() {
        return routineDestination;
    }

    /** Endereço físico de referência do morador; persiste entre sessões e não força chunks. */
    public BlockPos getAmbientAnchor() { return ambientAnchor; }

    public void setAmbientAnchor(BlockPos position) {
        ambientAnchor = position == null ? null : position.toImmutable();
    }

    public BlockPos getHomeAnchor() {
        if (homeAnchor == null) return null;
        String currentDimension = getWorld().getRegistryKey().getValue().toString();
        if (homeAnchorDimension == null || !homeAnchorDimension.equals(currentDimension)) {
            clearHomeAnchor();
            return null;
        }
        return homeAnchor.toImmutable();
    }

    public void setHomeAnchor(BlockPos position) {
        if (position != null) {
            homeAnchor = position.toImmutable();
            homeAnchorDimension = getWorld().getRegistryKey().getValue().toString();
        }
    }

    public void clearHomeAnchor() {
        homeAnchor = null;
        homeAnchorDimension = null;
    }

    /** Agenda a partida de um viajante de encontro, sem afetar moradores permanentes. */
    public void scheduleTravelerDeparture(long worldTick, long lifetimeTicks) {
        travelerDepartureTick = TravelerDeparturePolicy.departureTick(worldTick, lifetimeTicks);
    }

    public boolean canProduceWorkshopAt(long worldTick,
            io.github.lukvi.verdenworld.core.WorkshopProductionPolicy.Recipe recipe) {
        if (recipe == null) return false;
        String key = recipe.workstationId() + "|" + recipe.outputItemId();
        return workshopCooldowns.canProduce(key, worldTick, lastWorkshopProductionTick,
                recipe.cooldownTicks());
    }

    public boolean canProduceAnyWorkshopAt(long worldTick, String profileId) {
        for (var recipe : io.github.lukvi.verdenworld.core.WorkshopProductionPolicy.recipes()) {
            if (recipe.profileId().equals(profileId) && canProduceWorkshopAt(worldTick, recipe)) return true;
        }
        return false;
    }

    public void markWorkshopProduction(long worldTick,
            io.github.lukvi.verdenworld.core.WorkshopProductionPolicy.Recipe recipe) {
        if (recipe == null) return;
        workshopCooldowns.markProduced(recipe.workstationId() + "|" + recipe.outputItemId(), worldTick);
    }
    /**
     * Pequena ação visual no destino da agenda. Não concede profissão, item ou
     * conhecimento: apenas comunica a atividade atual por animação/atenção.
     */
    public void performRoutineActivity(DailyRoutine.Activity activity) {
        // O serviço de rotinas já chama este método em intervalos de 100 ticks.
        // Não sincronizar com age % 100: entidades criadas em fases diferentes
        // poderiam nunca coincidir com o relógio global e perder todas as ações.
        if (getWorld().isClient || activity == null || !isAlive()) return;

        boolean maySit = activity == DailyRoutine.Activity.REST
                || activity == DailyRoutine.Activity.HOME
                || activity == DailyRoutine.Activity.SOCIAL;
        if (!maySit) {
            // Todas as integrações de assentos precisam desmontar o residente;
            // caso contrário, ele permaneceria montado durante trabalho/viagem.
            AnotherFurnitureSeatCompat.standUp(this);
            HandcraftedSeatCompat.standUp(this);
            ImmersiveFurnitureSeatCompat.standUp(this);
        } else if (AnotherFurnitureSeatCompat.isSeated(this)
                || HandcraftedSeatCompat.isSeated(this)
                || ImmersiveFurnitureSeatCompat.isSeated(this)) {
            return;
        }
        if (random.nextInt(3) != 0) return;
        if (maySit && (AnotherFurnitureSeatCompat.trySit(this)
                || HandcraftedSeatCompat.trySit(this)
                || ImmersiveFurnitureSeatCompat.trySit(this))) return;

        if (activity == DailyRoutine.Activity.WORK) {
            // Gesto simples de trabalho: não inventa profissão nem ferramenta.
            swingHand(Hand.MAIN_HAND);
            return;
        }
        if (activity == DailyRoutine.Activity.SOCIAL) {
            VerdenResidentEntity neighbor = getWorld().getEntitiesByClass(
                    VerdenResidentEntity.class,
                    getBoundingBox().expand(7.0D),
                    candidate -> candidate != this && candidate.isAlive() && !candidate.isRemoved()
            ).stream().min((a, b) -> Double.compare(squaredDistanceTo(a), squaredDistanceTo(b))).orElse(null);
            if (neighbor != null) {
                getLookControl().lookAt(neighbor, 25.0F, 25.0F);
                // Um gesto ocasional dá variedade visual sem criar diálogo ou
                // personalidade canônica para figurantes de gameplay.
                if (random.nextInt(4) == 0) swingHand(Hand.MAIN_HAND);
            } else {
                // Quando não há outro residente para conversar, o morador
                // reconhece um visitante próximo em vez de olhar para o vazio.
                var nearbyPlayer = getWorld().getPlayers().stream()
                        .filter(player -> !player.isSpectator()
                                && squaredDistanceTo(player) <= 49.0D
                                && canSee(player))
                        .min(java.util.Comparator.comparingDouble(this::squaredDistanceTo))
                        .orElse(null);
                if (nearbyPlayer != null) {
                    getLookControl().lookAt(nearbyPlayer, 25.0F, 25.0F);
                    if (random.nextInt(4) == 0) swingHand(Hand.MAIN_HAND);
                }
            }
            return;
        }
        if (activity == DailyRoutine.Activity.SHOPPING) {
            BlockPos nearestStorage = findNearbyRoutineStorage();
            if (nearestStorage != null) {
                getLookControl().lookAt(nearestStorage.getX() + 0.5,
                        nearestStorage.getY() + 0.5, nearestStorage.getZ() + 0.5);
                if (random.nextInt(4) == 0) swingHand(Hand.MAIN_HAND);
            } else {
                getLookControl().lookAt(getX() + 2.0D, getEyeY(), getZ() + 2.0D);
            }
            return;
        }
        if (activity == DailyRoutine.Activity.TRAVEL) {
            getLookControl().lookAt(
                    getX() + random.nextDouble() * 6.0D - 3.0D,
                    getEyeY(),
                    getZ() + random.nextDouble() * 6.0D - 3.0D
            );
            if (random.nextInt(5) == 0) swingHand(Hand.MAIN_HAND);
            return;
        }
        if (activity == DailyRoutine.Activity.REST || activity == DailyRoutine.Activity.HOME) {
            // Pausa ambiental: o morador descansa no destino da rotina, observa
            // o entorno e não recebe itens, cama ou profissão fictícios.
            getLookControl().lookAt(
                    getX() + random.nextDouble() * 4.0D - 2.0D,
                    getEyeY(),
                    getZ() + random.nextDouble() * 4.0D - 2.0D
            );
        }
    }

    /**
     * Reutiliza por dez segundos o armazenamento observado durante compras.
     * A busca original inspeciona 484 posições; a posição em cache é validada
     * antes do uso para reagir quando o jogador remove ou substitui o bloco.
     */
    private BlockPos findNearbyRoutineStorage() {
        long now = getWorld().getTime();
        if (routineStorageScanCached && now < routineStorageCacheUntil) {
            if (routineStorageCache == null) return null;
            if (isRoutineStorageChunkLoaded(routineStorageCache)
                    && isRoutineStorage(getWorld().getBlockState(routineStorageCache))
                    && squaredDistanceTo(routineStorageCache.getX() + 0.5,
                            routineStorageCache.getY() + 0.5, routineStorageCache.getZ() + 0.5) <= 36.0D) {
                return routineStorageCache;
            }
        }

        routineStorageCache = null;
        routineStorageCacheUntil = now + 200L;
        routineStorageScanCached = true;
        double bestDistance = 36.0D;
        BlockPos origin = getBlockPos();
        for (int dx = -5; dx <= 5; dx++) for (int dy = -1; dy <= 2; dy++)
            for (int dz = -5; dz <= 5; dz++) {
                BlockPos candidate = origin.add(dx, dy, dz);
                if (!isRoutineStorageChunkLoaded(candidate)) continue;
                if (!isRoutineStorage(getWorld().getBlockState(candidate))) continue;
                double distance = squaredDistanceTo(candidate.getX() + 0.5,
                        candidate.getY() + 0.5, candidate.getZ() + 0.5);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    routineStorageCache = candidate.toImmutable();
                }
            }
        return routineStorageCache;
    }

    private boolean isRoutineStorageChunkLoaded(BlockPos pos) {
        return getWorld() instanceof ServerWorld serverWorld
                && serverWorld.getChunkManager().isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4);
    }

    private static boolean isRoutineStorage(net.minecraft.block.BlockState state) {
        return state.isOf(Blocks.BARREL) || state.isOf(Blocks.CHEST)
                || state.isOf(Blocks.SMOKER) || state.isOf(Blocks.COMPOSTER)
                || state.isOf(Blocks.CARTOGRAPHY_TABLE) || state.isOf(Blocks.LOOM);
    }

    /**
     * Pequenos sinais de atenção entre habitantes. A IA de aldeão continua
     * responsável por caminhar e trabalhar; isto só acrescenta contato visual
     * ocasional, sem prender NPCs em grupos ou forçar rotas.
     */
    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient || !isAlive()) return;
        if (speechTicks > 0 && --speechTicks == 0) dataTracker.set(SPEECH, "");
        if (introductionCrowdOwner != null) {
            // Figurantes da abertura passeiam apenas em um pequeno retângulo da calçada
            // que lhes foi reservado. Não recebem rotinas, casas ou profissões do mundo.
            if (introductionCrowdAnchor != null && introductionCrowdTarget == null && age % 100 == 0
                    && Math.floorMod(introductionCrowdSlot, 4) != 0) {
                introductionCrowdTarget = introductionCrowdAnchor.add(
                        random.nextInt(3) - 1, 0, random.nextInt(5) - 2);
            }
            if (introductionCrowdTarget != null) {
                double tx = introductionCrowdTarget.getX() + 0.5;
                double ty = introductionCrowdTarget.getY();
                double tz = introductionCrowdTarget.getZ() + 0.5;
                if (squaredDistanceTo(tx, ty, tz) <= 1.25D) {
                    introductionCrowdTarget = null;
                    getNavigation().stop();
                } else if (age % 5 == 0) {
                    getNavigation().startMovingTo(tx, ty, tz,
                            0.30D + Math.floorMod(introductionCrowdSlot, 4) * 0.04D);
                }
            } else {
                getNavigation().stop();
            }
            if (age % 80 == 0 && random.nextInt(3) == 0) {
                VerdenResidentEntity neighbor = getWorld().getEntitiesByClass(
                        VerdenResidentEntity.class, getBoundingBox().expand(8.0D),
                        candidate -> candidate != this && candidate.isAlive()
                                && candidate.introductionCrowdOwner != null
                                && introductionCrowdOwner.equals(candidate.introductionCrowdOwner))
                        .stream().min((a, b) -> Double.compare(squaredDistanceTo(a), squaredDistanceTo(b)))
                        .orElse(null);
                if (neighbor != null) {
                    getLookControl().lookAt(neighbor, 25.0F, 25.0F);
                    if (random.nextInt(5) == 0) swingHand(Hand.MAIN_HAND);
                } else {
                    var passerby = getWorld().getPlayers().stream()
                            .filter(player -> !player.isSpectator()
                                    && squaredDistanceTo(player) <= 64.0D && canSee(player))
                            .min(java.util.Comparator.comparingDouble(this::squaredDistanceTo))
                            .orElse(null);
                    if (passerby != null) {
                        getLookControl().lookAt(passerby, 25.0F, 25.0F);
                        if (random.nextInt(7) == 0) swingHand(Hand.MAIN_HAND);
                    }
                }
            }
            return;
        }
        if (ResidentProfile.TRAVELER.id().equals(getProfileId()) && age % 100 == 0 && !PartyService.inParty(this)
                && !RelationshipService.isPartner(this)) {
            boolean playerNearby = getWorld().getPlayers().stream()
                    .anyMatch(player -> squaredDistanceTo(player) <= 48.0D * 48.0D);
            if (TravelerDeparturePolicy.shouldDepart(getWorld().getTime(), travelerDepartureTick,
                    playerNearby, isLeashed(), hasPassengers())) {
                discard();
                return;
            }
        }
        if (age % 5 == 0 && reactToDanger()) return;
        if (age % 80 != 0 || random.nextInt(3) != 0) return;

        VerdenResidentEntity neighbor = getWorld().getEntitiesByClass(
                VerdenResidentEntity.class,
                getBoundingBox().expand(5.0D),
                candidate -> candidate != this && candidate.isAlive() && !candidate.isRemoved()
        ).stream().min((a, b) -> Double.compare(squaredDistanceTo(a), squaredDistanceTo(b))).orElse(null);

        if (neighbor != null) {
            getLookControl().lookAt((Entity) neighbor, 20.0F, 20.0F);
        }
    }

    /**
     * Mundo vivo: o temperamento e a amizade decidem quem luta, quem recua e quem foge.
     * Membros do grupo seguem a postura escolhida e defendem o líder.
     */
    private boolean reactToDanger() {
        if (isLeashed() || hasVehicle() || isSleeping() || isBaby()) return false;
        var member = PartyService.member(this);
        // Caído: não reage até se levantar.
        if (member != null && member.downUntil > 0) return true;
        var leader = member == null ? null : getWorld().getPlayerByUuid(PartyService.leader(this));
        HostileEntity threat = findThreat(leader);
        if (threat == null) return false;
        var temperament = NpcSheet.temperament(getUuid());
        boolean patrol = ResidentProfile.NAGDAAR_PATROL.id().equals(getProfileId());
        boolean armed = member != null || patrol || ResidentProfile.TRAVELER.id().equals(getProfileId())
                || !getMainHandStack().isEmpty() || onDuty() || defends(temperament, threat);
        if (member != null) {
            double near = Math.sqrt(Math.min(squaredDistanceTo(threat),
                    leader == null ? Double.MAX_VALUE : leader.squaredDistanceTo(threat)));
            boolean threatening = threat.getTarget() == this || leader != null
                    && (threat.getTarget() == leader || leader.getAttacking() == threat
                    || leader.getAttacker() == threat);
            if (!PartyPolicy.engages(PartyService.stance(member), near, threatening)) return false;
            // Longe demais do líder, alcançá-lo vem antes da luta.
            if (!member.waiting && leader != null && squaredDistanceTo(leader) > 16.0D * 16.0D) return false;
        }
        int level = member != null ? member.level : NpcSheet.level(getUuid(), patrol);
        boolean ranged = armed && NpcCombatService.ranged(this, getIdentity(), level);
        boolean retreating = getHealth() <= getMaxHealth() * PartyPolicy.retreatHealth(temperament)
                || threat instanceof CreeperEntity && !ranged;
        getLookControl().lookAt(threat, 30.0F, 30.0F);
        if (armed) {
            // Sem isto o pânico de aldeão desfaz a postura de luta.
            getBrain().forget(MemoryModuleType.HURT_BY);
            getBrain().forget(MemoryModuleType.HURT_BY_ENTITY);
            getBrain().forget(MemoryModuleType.NEAREST_HOSTILE);
            NpcCombatService.act(this, getIdentity(), level, threat, retreating, true);
        }
        if (armed && !retreating) {
            double distance = distanceTo(threat);
            // Quem recebeu ordem de esperar luta sem sair do lugar.
            if (member != null && member.waiting
                    || ranged && distance <= 12.0D && distance >= 5.0D) {
                getBrain().forget(MemoryModuleType.WALK_TARGET);
                getNavigation().stop();
                return true;
            }
            if (!ranged || distance > 12.0D) {
                if (distance > 2.5D) getBrain().remember(MemoryModuleType.WALK_TARGET,
                        new WalkTarget(threat, 0.7F, 1));
                return true;
            }
        }
        Vec3d away = getPos().subtract(threat.getPos()).multiply(1.0D, 0.0D, 1.0D)
                .normalize().multiply(10.0D);
        getBrain().remember(MemoryModuleType.WALK_TARGET,
                new WalkTarget(getPos().add(away), 0.8F, 1));
        return true;
    }

    /** O monstro que o líder enfrenta vem primeiro; senão, o mais próximo à vista. */
    /** Guardas e soldados lutam por ofício, com ou sem arma na mão. */
    private boolean onDuty() {
        if (isBaby() || getCustomName() == null) return false;
        String job = getCustomName().getString().toLowerCase(java.util.Locale.ROOT);
        return job.contains("guarda") || job.contains("soldado");
    }

    private HostileEntity findThreat(PlayerEntity leader) {
        if (leader != null) {
            for (var target : new net.minecraft.entity.LivingEntity[] {leader.getAttacking(), leader.getAttacker()}) {
                if (target instanceof HostileEntity hostile && hostile.isAlive()
                        && squaredDistanceTo(hostile) <= 16.0D * 16.0D && canSee(hostile)) return hostile;
            }
        }
        return getWorld().getEntitiesByClass(HostileEntity.class,
                        getBoundingBox().expand(12.0D, 4.0D, 12.0D),
                        mob -> mob.isAlive() && !(mob instanceof EndermanEntity) && canSee(mob))
                .stream().min(java.util.Comparator.comparingDouble(this::squaredDistanceTo))
                .orElse(null);
    }

    /** Corajosos entram na briga sem arma; amigos de confiança, para defender quem está sendo atacado. */
    private boolean defends(NpcSheet.Temperament temperament, HostileEntity threat) {
        if (ResidentProfile.isCourt(getProfileId()) || isBaby()) return false;
        int affinity = 0;
        if (threat.getTarget() instanceof ServerPlayerEntity target) {
            var bond = io.github.lukvi.verdenworld.player.PlayerProgressState.get(target.getServerWorld())
                    .villagerBond(target.getUuid(), getUuid());
            affinity = bond == null ? 0 : bond.affinity();
        }
        return PartyPolicy.fightsUnarmed(temperament, affinity);
    }

    /**
     * Permite conduzir um residente com guia para acomodá-lo em cadeiras
     * compatíveis do Another Furniture. O uso é voluntário e controlado pelo
     * jogador; a IA não escolhe assentos automaticamente nesta etapa.
     */
    @Override
    public boolean canBeLeashed() {
        return true;
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (introductionCrowdOwner != null) return ActionResult.PASS;
        // Criança só conversa fiado: sem presentes, grupo, laços ou romance.
        if (isBaby()) {
            if (!getWorld().isClient && hand == Hand.MAIN_HAND)
                player.sendMessage(net.minecraft.text.Text.literal("Criança: "
                        + io.github.lukvi.verdenworld.core.ShopPolicy.childLine(random.nextInt(1000))), false);
            return ActionResult.SUCCESS;
        }
        if (!getWorld().isClient && player instanceof ServerPlayerEntity serverPlayer) {
            if (io.github.lukvi.verdenworld.event.TavernService.tryServeTravelStew(serverPlayer, this))
                return ActionResult.SUCCESS;
            if (ResidentAidService.tryHelp(serverPlayer, this, hand)) return ActionResult.SUCCESS;
            ResidentConversationService.begin(serverPlayer, this);
            getNavigation().stop();
            io.github.lukvi.verdenworld.event.ResidentDialogueService.open(serverPlayer, this);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putString("verden_resident_profile", getProfileId());
        if (introductionCrowdOwner != null) {
            nbt.putString("verden_intro_crowd_owner", introductionCrowdOwner.toString());
            nbt.putInt("verden_intro_crowd_slot", introductionCrowdSlot);
        }
        if (introductionCrowdAnchor != null) {
            nbt.putInt("verden_intro_crowd_x", introductionCrowdAnchor.getX());
            nbt.putInt("verden_intro_crowd_y", introductionCrowdAnchor.getY());
            nbt.putInt("verden_intro_crowd_z", introductionCrowdAnchor.getZ());
        }
        nbt.putString("verden_routine_destination", routineDestination);
        if (ambientAnchor != null) nbt.putLong("verden_ambient_anchor", ambientAnchor.asLong());
        nbt.putLong("verden_last_workshop_production", lastWorkshopProductionTick);
        NbtCompound workshopTicks = new NbtCompound();
        workshopCooldowns.snapshot().forEach(workshopTicks::putLong);
        nbt.put("verden_workshop_recipe_ticks", workshopTicks);
        nbt.putLong("verden_traveler_departure", travelerDepartureTick);
        BlockPos savedHome = getHomeAnchor();
        if (savedHome != null) {
            nbt.putInt("verden_home_x", savedHome.getX());
            nbt.putInt("verden_home_y", savedHome.getY());
            nbt.putInt("verden_home_z", savedHome.getZ());
            nbt.putString("verden_home_dimension", homeAnchorDimension);
        }
        ResidentIdentity savedIdentity = getIdentity();
        nbt.putString("verden_race", savedIdentity.race());
        nbt.putString("verden_given_name", givenName);
        nbt.putString("verden_class", savedIdentity.characterClass());
        nbt.putString("verden_subclass", savedIdentity.subclass());
        nbt.putBoolean("verden_identity_equipment_assigned", identityEquipmentAssigned);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        // Moradores já salvos guardaram a velocidade antiga (0,7): passam a andar como os novos.
        var speed = getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (speed != null) speed.setBaseValue(BASE_SPEED);
        ambientAnchor = nbt.contains("verden_ambient_anchor")
                ? BlockPos.fromLong(nbt.getLong("verden_ambient_anchor")) : null;
        if (nbt.contains("verden_resident_profile")) {
            dataTracker.set(PROFILE_ID, nbt.getString("verden_resident_profile"));
        }
        introductionCrowdOwner = null;
        if (nbt.contains("verden_intro_crowd_owner")) {
            try { introductionCrowdOwner = UUID.fromString(nbt.getString("verden_intro_crowd_owner")); }
            catch (IllegalArgumentException ignored) { introductionCrowdOwner = null; }
        }
        introductionCrowdSlot = nbt.contains("verden_intro_crowd_slot")
                ? nbt.getInt("verden_intro_crowd_slot") : -1;
        dataTracker.set(INTRODUCTION_CROWD, introductionCrowdOwner != null);
        dataTracker.set(INTRODUCTION_CROWD_SLOT, introductionCrowdSlot);
        introductionCrowdAnchor = nbt.contains("verden_intro_crowd_x")
                && nbt.contains("verden_intro_crowd_y") && nbt.contains("verden_intro_crowd_z")
                ? new BlockPos(nbt.getInt("verden_intro_crowd_x"), nbt.getInt("verden_intro_crowd_y"),
                        nbt.getInt("verden_intro_crowd_z")) : null;
        introductionCrowdTarget = null;
        routineDestination = nbt.getString("verden_routine_destination");
        lastWorkshopProductionTick = nbt.contains("verden_last_workshop_production")
                ? nbt.getLong("verden_last_workshop_production") : Long.MIN_VALUE;
        if (nbt.contains("verden_workshop_recipe_ticks")) {
            NbtCompound savedWorkshopTicks = nbt.getCompound("verden_workshop_recipe_ticks");
            java.util.Map<String, Long> restoredWorkshopTicks = new java.util.LinkedHashMap<>();
            for (String key : savedWorkshopTicks.getKeys()) {
                if (key.length() <= 128) restoredWorkshopTicks.put(key, savedWorkshopTicks.getLong(key));
            }
            workshopCooldowns.restore(restoredWorkshopTicks);
        }
        travelerDepartureTick = nbt.contains("verden_traveler_departure")
                ? nbt.getLong("verden_traveler_departure")
                : ResidentProfile.TRAVELER.id().equals(getProfileId())
                        ? TravelerDeparturePolicy.departureTick(getWorld().getTime(),
                                TravelerDeparturePolicy.DEFAULT_LIFETIME_TICKS)
                        : Long.MAX_VALUE;
        homeAnchor = nbt.contains("verden_home_x") && nbt.contains("verden_home_y")
                && nbt.contains("verden_home_z")
                ? new BlockPos(nbt.getInt("verden_home_x"), nbt.getInt("verden_home_y"),
                        nbt.getInt("verden_home_z")) : null;
        // Saves antigos não registravam a dimensão: preservamos o endereço
        // no mundo em que o residente foi carregado. Novos saves nunca cruzam dimensões.
        homeAnchorDimension = homeAnchor == null ? null
                : nbt.contains("verden_home_dimension") ? nbt.getString("verden_home_dimension")
                : getWorld().getRegistryKey().getValue().toString();
        getHomeAnchor();
        if (nbt.contains("verden_race") && nbt.contains("verden_class") && nbt.contains("verden_subclass")) {
            identity = new ResidentIdentity(nbt.getString("verden_race"),
                    nbt.getString("verden_class"), nbt.getString("verden_subclass"));
        } else {
            identity = ResidentIdentity.generate(getUuid());
        }
        givenName = nbt.getString("verden_given_name");
        identityEquipmentAssigned = nbt.getBoolean("verden_identity_equipment_assigned");
        if (!identityEquipmentAssigned) applyIdentityEquipment();
    }
}
