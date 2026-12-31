package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog;
import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog.Entry;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.minecraft.world.Heightmap;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import io.github.lukvi.verdenworld.core.DailyRoutine;
import io.github.lukvi.verdenworld.core.GuardAlertPolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.PopulationPolicy;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.core.WorkshopProductionPolicy;
import io.github.lukvi.verdenworld.core.WorkstationReservationPolicy;
import io.github.lukvi.verdenworld.core.WalkableTargetResolver;
import io.github.lukvi.verdenworld.core.RoutineCachePolicy;
import io.github.lukvi.verdenworld.core.RoutineDestinationResolver;
import io.github.lukvi.verdenworld.core.ResidentHomePolicy;
import io.github.lukvi.verdenworld.core.ResidentEventRoutinePolicy;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.entity.TavernSeatEntity;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.event.ResidentWorkshopService;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.LivingEntity;
import io.github.lukvi.verdenworld.entity.VerdenLycanthropeEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import java.util.WeakHashMap;
import net.minecraft.block.Blocks;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;

import java.util.List;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Set;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Rotinas dos residentes distribuídos; preserva a agenda original de Amália, Tomás e Ivo em Flerin. */
public final class ResidentRoutineService {
    private static final Map<String, Entry> ENTRY_BY_ID = indexPopulation();
    private record WorkstationCache(int phase, long expiresAt, BlockPos approach) { }
    private static final Map<String, WorkstationCache> WORKSTATION_CACHE = new HashMap<>();
    private static final DailyRoutine AMALIA = new DailyRoutine(List.of(
            segment(0,300,DailyRoutine.Activity.HOME,"home"), segment(300,840,DailyRoutine.Activity.WORK,"bakery"),
            segment(840,1020,DailyRoutine.Activity.SOCIAL,"square"), segment(1020,1440,DailyRoutine.Activity.HOME,"home")));
    private static final DailyRoutine TOMAS = new DailyRoutine(List.of(
            segment(0,360,DailyRoutine.Activity.HOME,"home"), segment(360,720,DailyRoutine.Activity.WORK,"fields"),
            segment(720,900,DailyRoutine.Activity.REST,"home"), segment(900,1140,DailyRoutine.Activity.SOCIAL,"square"),
            segment(1140,1440,DailyRoutine.Activity.HOME,"home")));
    private static final DailyRoutine IVO = new DailyRoutine(List.of(
            segment(0, 420, DailyRoutine.Activity.HOME, "home"),
            segment(420, 960, DailyRoutine.Activity.WORK, "workshop"),
            segment(960, 1140, DailyRoutine.Activity.SOCIAL, "square"),
            segment(1140, 1440, DailyRoutine.Activity.HOME, "home")
    ));
    private static final DailyRoutine LINA = new DailyRoutine(List.of(
            segment(0, 360, DailyRoutine.Activity.HOME, "home"),
            segment(360, 720, DailyRoutine.Activity.WORK, "tavern"),
            segment(720, 900, DailyRoutine.Activity.SOCIAL, "tavern"),
            segment(900, 1200, DailyRoutine.Activity.WORK, "tavern"),
            segment(1200, 1440, DailyRoutine.Activity.HOME, "home")
    ));

    private record CachedApproach(String key, String dimension, BlockPos position, long expiresAt) { }
    private static final int MAX_CACHED_APPROACHES = 512;
    private static final long BED_CACHE_TTL = 600L;
    private static final long WORK_CACHE_TTL = 200L;
    private static final long AMBIENT_CACHE_TTL = 200L;
    private static final Map<UUID, CachedApproach> BED_APPROACH_CACHE = new LinkedHashMap<>(64, 0.75F, true);
    private static final Map<UUID, CachedApproach> WORK_APPROACH_CACHE = new LinkedHashMap<>(64, 0.75F, true);
    private static final Map<UUID, CachedApproach> AMBIENT_APPROACH_CACHE = new LinkedHashMap<>(64, 0.75F, true);
    /** Recarga global por mundo para impedir que vários guardas disparem o mesmo aviso. */
    private static final Map<ServerWorld, Long> NAGDAAR_ALERT_COOLDOWNS = new WeakHashMap<>();
    /** Reservas temporárias impedem que dois moradores disputem a mesma face de uma oficina. */
    private static final long WORKSTATION_RESERVATION_TTL = 240L;
    private static final Map<ServerWorld, Map<BlockPos, WorkstationReservationPolicy.Reservation>>
            WORKSTATION_RESERVATIONS = new WeakHashMap<>();

    private ResidentRoutineService() { }

    /**
     * Destinos de cama/oficina são caros de localizar. Reutilizamos o resultado
     * por alguns segundos, validando o piso a cada ciclo e sem forçar chunks.
     * O cache é limitado e vive apenas na sessão do servidor.
     */
    private static BlockPos cachedApproach(Map<UUID, CachedApproach> cache,
                                           VerdenResidentEntity resident, ServerWorld world,
                                           String key, long ttl,
                                           java.util.function.Predicate<BlockPos> sourceStillValid,
                                           java.util.function.Supplier<BlockPos> search) {
        long now = PlayerProgressState.persistentWorldTime(world);
        String dimension = world.getRegistryKey().getValue().toString();
        CachedApproach cached = cache.get(resident.getUuid());
        if (cached != null
                && io.github.lukvi.verdenworld.core.DimensionCachePolicy.matches(cached.dimension(), dimension)
                && cached.key().equals(key) && now < cached.expiresAt()) {
            if (cached.position() == null) return null;
            // O ponto de aproximação pode continuar caminhável mesmo depois
            // de a cama/oficina ser removida. Valide também a estrutura de origem.
            if (!sourceStillValid.test(cached.position())) {
                cache.remove(resident.getUuid());
            } else {
                // Mantém a altura original: camas e oficinas podem estar dentro de edifícios.
                // Usar o heightmap aqui deslocaria o destino em cache para o telhado.
                BlockPos validated = findWalkablePositionAtY(world,
                        cached.position().getX(), cached.position().getY(), cached.position().getZ());
                if (validated != null) return validated;
                cache.remove(resident.getUuid());
            }
        } else if (cached != null) {
            cache.remove(resident.getUuid());
        }

        BlockPos result = search.get();
        cache.put(resident.getUuid(), new CachedApproach(key, dimension,
                result == null ? null : result.toImmutable(),
                now + RoutineCachePolicy.cacheDuration(ttl, result != null)));
        while (cache.size() > MAX_CACHED_APPROACHES) {
            UUID eldest = cache.keySet().iterator().next();
            cache.remove(eldest);
        }
        return result;
    }

    private static DailyRoutine.Segment segment(int start, int end, DailyRoutine.Activity activity, String destination) {
        return new DailyRoutine.Segment(start, end, activity, destination);
    }
    public static void register() { ServerTickEvents.END_WORLD_TICK.register(ResidentRoutineService::tick); }

    private static Map<String,Entry> indexPopulation() {
        Map<String,Entry> map=new HashMap<>();
        for (Entry e:ResidentPopulationCatalog.entries())
            map.put(e.profile().id(),e);
        return Map.copyOf(map);
    }

    private static void tick(ServerWorld world) {
        long persistentTime = PlayerProgressState.persistentWorldTime(world);
        if (persistentTime % 100L != 0L) return;
        if (!(world.getChunkManager().getChunkGenerator() instanceof io.github.lukvi.verdenworld.world.VerdenChunkGenerator)) return;
        Location flerin = VerdenWorldMod.terrain().byId.get("flerin");
        ServerWorld overworld = world.getServer().getOverworld();
        int minuteOfDay = DailyRoutine.minuteOfDay(overworld.getTimeOfDay());
        long worldDay = VerdenCalendar.atWorldTicks(persistentTime).dayOfWorld();

        // A ausência de Flerin não deve suspender as rotinas das outras localidades.
        // Cada subsistema resolve sua própria região e só depende dos chunks já carregados.
        if (flerin != null) {
            var localEvents = PlayerProgressState.get(world).worldEvents()
                    .activeOn(worldDay, flerin.region.toLowerCase(java.util.Locale.ROOT));
            String eventDestination = ResidentEventRoutinePolicy.destination(localEvents, worldDay,
                    world.isThundering() || world.isRaining());
            Box villageArea = new Box(flerin.x - 420, world.getBottomY(), flerin.z - 360,
                    flerin.x + 420, world.getTopY(), flerin.z + 360);
            for (VerdenResidentEntity resident : world.getEntitiesByType(VerdenWorldMod.RESIDENT,
                    villageArea, candidate -> candidate.isAlive() && !PartyService.inParty(candidate))) {
                DailyRoutine routine = switch (resident.getProfileId()) {
                    case "amalia" -> AMALIA;
                    case "tomas" -> TOMAS;
                    case "ivo" -> IVO;
                    default -> null;
                };
                if (routine == null) continue;
                // A cama é preferível, mas a falta de uma residência construída
                // não deve suspender o trabalho, a vida social ou o descanso do morador.
                ResidentHomeAssignmentService.ensureHome(world, resident, flerin);
                DailyRoutine.Segment currentSegment = routine.segmentAt(minuteOfDay);
                String destination = eventDestination != null ? eventDestination
                        : currentSegment == null ? null : currentSegment.destinationId();
                DailyRoutine.Activity activity = eventDestination != null
                        ? ("home".equals(eventDestination) ? DailyRoutine.Activity.HOME : DailyRoutine.Activity.SOCIAL)
                        : currentSegment == null ? null : currentSegment.activity();
                if (activity != DailyRoutine.Activity.WORK) releaseWorkstationReservation(world, resident);
                if (keepResidentOnParkBench(resident, activity)) continue;
                if (destination == null) continue;

                int[] offset = destinationOffset(resident.getProfileId(), destination);
                int x = flerin.x + offset[0];
                int z = flerin.z + offset[1];

                ParkBenchTarget parkBench = activity == DailyRoutine.Activity.SOCIAL
                        ? findParkBenchTarget(world, resident, flerin) : null;
                BlockPos safeTarget;
                if (activity == DailyRoutine.Activity.HOME || activity == DailyRoutine.Activity.REST) {
                    // HOME significa a casa atribuída ao próprio morador, nunca
                    // um ponto genérico da vila nem a cama aleatória de terceiros.
                    // Evita procurar um waypoint genérico que seria descartado logo depois.
                    BlockPos bedApproach = findNearestBedApproach(world, resident);
                    if (bedApproach == null) {
                        String restKey = "rest_without_home:" + activity.name();
                        resident.updateRoutineDestination(restKey);
                        resident.getNavigation().stop();
                        resident.performRoutineActivity(activity);
                        continue;
                    }
                    safeTarget = bedApproach;
                } else {
                    // Para trabalho e convívio, procura um bloco realmente caminhável
                    // perto do destino. A busca não carrega chunks à força e evita
                    // água, paredes, tetos baixos ou bordas sem piso.
                    safeTarget = parkBench != null ? parkBench.approach()
                            : findWalkablePosition(world, x, z, 4);
                    if (safeTarget == null) continue;
                }

                if (activity == DailyRoutine.Activity.WORK) {
                    BlockPos workstationApproach = findNearestWorkstationApproach(world, resident,
                            safeTarget.getX(), safeTarget.getY(), safeTarget.getZ());
                    if (workstationApproach != null) safeTarget = workstationApproach;
                }
                x = safeTarget.getX();
                z = safeTarget.getZ();
                int y = safeTarget.getY();
                double distance = resident.squaredDistanceTo(x + 0.5, y, z + 0.5);
                String destinationKey = destination + ":" + x + ":" + z;
                boolean destinationChanged = resident.updateRoutineDestination(destinationKey);
                if (distance <= 4.0) {
                    resident.getNavigation().stop();
                    if (activity == DailyRoutine.Activity.WORK) {
                        ResidentWorkshopService.tryProduce(world, resident);
                    }
                    if (parkBench != null && !(resident.getVehicle() instanceof TavernSeatEntity)) {
                        trySeatResidentAtBench(world, resident, parkBench.bench());
                    }
                    resident.performRoutineActivity(activity);
                } else if (destinationChanged || resident.getNavigation().isIdle()) {
                    resident.getNavigation().startMovingTo(x + 0.5, y, z + 0.5, 0.65);
                }
            }
        }
        tickAmbientResidents(world, minuteOfDay, worldDay);
        tickVillaes(world, minuteOfDay, worldDay);
        tickNagdaarPatrols(world);
    }


    /**
     * Agenda genérica para figurantes das demais localidades próximas.
     * Horários e pontos são adaptações de gameplay; nenhum perfil recebe
     * profissão, residência ou rotina canônica por este mecanismo.
     */
    private static void tickAmbientResidents(ServerWorld world, int minuteOfDay, long worldDay) {
        var terrain = VerdenWorldMod.terrain();
        Set<String> activeLocalities = new HashSet<>();
        for (var player : world.getPlayers()) {
            if (player.isSpectator()) continue;
            for (Location location : terrain.locations) {
                if (location.pending || !isRoutineSettlement(location)) continue;
                double dx = location.x - player.getX();
                double dz = location.z - player.getZ();
                double reach = PopulationPolicy.extent(location.isCapital(), location.kind)
                        + PopulationPolicy.LOCAL_RADIUS;
                if (dx * dx + dz * dz <= reach * reach) activeLocalities.add(location.id);
            }
        }

        for (String localityId : activeLocalities) {
            Location location = terrain.byId.get(localityId);
            if (location == null || !world.getChunkManager().isChunkLoaded(location.x >> 4, location.z >> 4)) continue;
            var localEvents = PlayerProgressState.get(world).worldEvents().activeOn(
                    worldDay, location.region.toLowerCase(java.util.Locale.ROOT));
            String eventDestination = ResidentEventRoutinePolicy.destination(localEvents, worldDay,
                    world.isThundering() || world.isRaining());
            boolean weatherEvent = "home".equals(eventDestination);
            boolean communityEvent = "square".equals(eventDestination);
            int extent = PopulationPolicy.extent(location.isCapital(), location.kind);
            Box area = new Box(location.x - extent, world.getBottomY(), location.z - extent,
                    location.x + extent, world.getTopY(), location.z + extent);
            for (VerdenResidentEntity resident : world.getEntitiesByType(VerdenWorldMod.RESIDENT,
                    area, ResidentRoutineService::usesAmbientRoutine)) {
                // A falta de cama não deve congelar a vida diurna da localidade.
                // Tentamos atribuir uma casa, mas a rotina social/trabalho continua;
                // sem endereço, o descanso noturno preserva o morador onde está.
                if (!"traveler".equals(resident.getProfileId()))
                    ResidentHomeAssignmentService.ensureHome(world, resident, location);
                int spreadX = Math.floorMod(resident.getUuid().hashCode(), 17) - 8;
                int spreadZ = Math.floorMod(resident.getUuid().hashCode() >>> 4, 17) - 8;
                int scheduleOffset = io.github.lukvi.verdenworld.core.AmbientRoutinePlanner
                        .scheduleOffsetMinutes(resident.getUuid().hashCode());
                var plan = io.github.lukvi.verdenworld.core.AmbientRoutinePlanner.plan(
                        resident.getProfileId(), minuteOfDay,
                        world.isThundering() || world.isRaining() || weatherEvent,
                        communityEvent, scheduleOffset);
                // Parte dos moradores passa o turno em casa, para as casas terem gente.
                if (!communityEvent && resident.getHomeAnchor() != null
                        && PopulationPolicy.staysHome(resident.getUuid().hashCode(), minuteOfDay))
                    plan = new io.github.lukvi.verdenworld.core.AmbientRoutinePlanner.Plan(
                            DailyRoutine.Activity.REST, 0, 0, true, 0.0);
                DailyRoutine.Activity activity = plan.activity();

                // A rotina genérica e a dos moradores nomeados usam a mesma
                // regra para preservar o assento social ou liberá-lo ao trocar de atividade.
                if (keepResidentOnParkBench(resident, activity)) continue;

                if (plan.remainInPlace()) {
                    // Figurantes genéricos também procuram uma cama real quando
                    // descansam. Sem cama próxima, preservam o comportamento
                    // anterior e permanecem onde estão.
                    BlockPos homeAnchor = resident.getHomeAnchor();
                    BlockPos bedApproach = homeAnchor == null ? null
                            : findNearestBedApproach(world, resident);
                    if (bedApproach != null) {
                        String restKey = "ambient_bed_rest:" + bedApproach.getX()
                                + ":" + bedApproach.getY() + ":" + bedApproach.getZ();
                        boolean changed = resident.updateRoutineDestination(restKey);
                        if (resident.squaredDistanceTo(bedApproach.getX() + 0.5,
                                bedApproach.getY(), bedApproach.getZ() + 0.5) <= 4.0) {
                            resident.getNavigation().stop();
                            resident.performRoutineActivity(activity);
                        } else if (changed || resident.getNavigation().isIdle()) {
                            resident.getNavigation().startMovingTo(bedApproach.getX() + 0.5,
                                    bedApproach.getY(), bedApproach.getZ() + 0.5, 0.58);
                        }
                    } else {
                        String restKey = "ambient_rest:" + resident.getBlockX() + ":" + resident.getBlockZ();
                        resident.updateRoutineDestination(restKey);
                        resident.getNavigation().stop();
                        resident.performRoutineActivity(activity);
                    }
                    continue;
                }

                // Os destinos variam por arquétipo, mantendo a identidade de cada
                // figurante e sem atribuir profissões ou costumes canônicos.
                // Cada um vive em volta da própria casa (ou de onde apareceu); só os
                // eventos da comunidade levam todos à praça, no centro.
                BlockPos base = communityEvent ? null : resident.getHomeAnchor() != null
                        ? resident.getHomeAnchor() : resident.getAmbientAnchor();
                int desiredX = (base == null ? location.x : base.getX()) + plan.offsetX() + spreadX;
                int desiredZ = (base == null ? location.z : base.getZ()) + plan.offsetZ() + spreadZ;
                // A agenda só muda a cada poucos minutos; procurar um piso caminhável
                // a cada ciclo de 100 ticks repetia dezenas de leituras por residente.
                // Cache individual curto mantém os destinos responsivos a alterações do jogador.
                String approachKey = activity.name() + ":" + desiredX + ":" + desiredZ;
                ParkBenchTarget parkBench = activity == DailyRoutine.Activity.SOCIAL
                        ? findParkBenchTarget(world, resident, location) : null;
                BlockPos safeTarget = parkBench != null ? parkBench.approach()
                        : cachedApproach(AMBIENT_APPROACH_CACHE, resident, world,
                        approachKey, AMBIENT_CACHE_TTL,
                        approach -> world.getChunkManager().isChunkLoaded(
                                approach.getX() >> 4, approach.getZ() >> 4),
                        () -> findWalkablePosition(world, desiredX, desiredZ, 4));
                if (safeTarget == null) continue;
                int targetX = safeTarget.getX();
                int targetZ = safeTarget.getZ();
                int y = safeTarget.getY();
                String destination = "ambient:" + activity.name() + ":" + targetX + ":" + targetZ;
                boolean changed = resident.updateRoutineDestination(destination);
                if (resident.squaredDistanceTo(targetX + 0.5, y, targetZ + 0.5) <= 4.0) {
                    resident.getNavigation().stop();
                    if (parkBench != null && !(resident.getVehicle() instanceof TavernSeatEntity)) {
                        trySeatResidentAtBench(world, resident, parkBench.bench());
                    }
                    resident.performRoutineActivity(activity);
                } else if (changed || resident.getNavigation().isIdle()) {
                    resident.getNavigation().startMovingTo(targetX + 0.5, y, targetZ + 0.5,
                            plan.movementSpeed());
                }
            }
        }
    }

    /**
     * Conserva o residente no banco durante a janela social e libera o assento
     * quando a agenda muda. A entidade temporária remove a si mesma ao ficar vazia.
     */
    private static boolean keepResidentOnParkBench(VerdenResidentEntity resident,
                                                    DailyRoutine.Activity activity) {
        if (!(resident.getVehicle() instanceof TavernSeatEntity)) return false;
        if (activity == DailyRoutine.Activity.SOCIAL) {
            resident.performRoutineActivity(activity);
            return true;
        }
        resident.stopRiding();
        return false;
    }

    /** Alvos de bancos gerados deterministicamente nos pequenos parques públicos. */
    private record ParkBenchTarget(BlockPos bench, BlockPos approach) { }

    /**
     * Os bancos são colocados em coordenadas fixas por SettlementPocketParks.
     * Consultamos somente esses seis pontos e apenas em chunks já carregados.
     */
    private static ParkBenchTarget findParkBenchTarget(ServerWorld world,
                                                         VerdenResidentEntity resident,
                                                         Location location) {
        int[][] offsets = location.isCapital()
                ? new int[][]{{-60, -40}, {-56, -40}, {60, 40}, {64, 40}, {6, -102}, {10, -102}}
                : new int[][]{{-60, -40}, {-56, -40}, {60, 40}, {64, 40}};
        int[][] directions = {{0, -1}, {0, 1}};
        ParkBenchTarget best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int[] offset : offsets) {
            int x = location.x + offset[0];
            int z = location.z + offset[1];
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;
            int benchY = VerdenWorldMod.terrain().sample(x, z).surface + 1;
            BlockPos bench = new BlockPos(x, benchY, z);
            if (!world.getBlockState(bench).isOf(VerdenWorldMod.VERDEN_BENCH)
                    || isParkBenchOccupied(world, bench)) continue;
            for (int[] direction : directions) {
                BlockPos approach = findWalkablePositionAtY(world,
                        x + direction[0], benchY, z + direction[1]);
                if (approach == null) continue;
                double distance = resident.squaredDistanceTo(
                        approach.getX() + 0.5D, approach.getY(), approach.getZ() + 0.5D);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = new ParkBenchTarget(bench.toImmutable(), approach.toImmutable());
                }
            }
        }
        return best;
    }

    /** Ocupa o banco apenas quando não existe jogador ou morador usando-o. */
    private static void trySeatResidentAtBench(ServerWorld world, VerdenResidentEntity resident,
                                                BlockPos bench) {
        if (resident.getVehicle() != null
                || !world.getBlockState(bench).isOf(VerdenWorldMod.VERDEN_BENCH)) return;
        if (isParkBenchOccupied(world, bench)) return;

        TavernSeatEntity seat = VerdenWorldMod.TAVERN_SEAT.create(world);
        if (seat == null) return;
        seat.refreshPositionAndAngles(bench.getX() + 0.5D, bench.getY() + 0.625D,
                bench.getZ() + 0.5D, resident.getYaw(), 0.0F);
        if (!world.spawnEntity(seat)) return;
        if (!resident.startRiding(seat, true)) seat.discard();
    }

    /** A mesma verificação é usada na escolha do destino e no embarque para evitar filas em bancos ocupados. */
    private static boolean isParkBenchOccupied(ServerWorld world, BlockPos bench) {
        Box seatArea = new Box(bench.getX() + 0.2D, bench.getY() + 0.45D, bench.getZ() + 0.2D,
                bench.getX() + 0.8D, bench.getY() + 0.9D, bench.getZ() + 0.8D);
        return !world.getOtherEntities(null, seatArea,
                entity -> entity instanceof TavernSeatEntity && entity.hasPassengers()).isEmpty();
    }

    private static boolean usesAmbientRoutine(VerdenResidentEntity resident) {
        String id = resident.getProfileId();
        return resident.isAlive() && !resident.isAiDisabled() && !PartyService.inParty(resident)
                && !resident.getCommandTags().contains(ShopLifeService.CUSTOMER)
                && !resident.getCommandTags().contains(BountyService.HUNTER)
                && !resident.getCommandTags().contains(StreetSceneService.BUSY)
                && !resident.getCommandTags().contains(CrowdService.CROWD)
                && !resident.getCommandTags().contains(ShopLifeService.CHILD) && (id.startsWith("local_") || "local".equals(id)
                || "traveler".equals(id));
    }

    private static boolean isRoutineSettlement(Location location) {
        return !location.pending && location.isSettlement();
    }

    /** Rotina original de gameplay para a responsável pela taverna de Villaes. */
    private static void tickVillaes(ServerWorld world, int minuteOfDay, long worldDay) {
        Location villaes = VerdenWorldMod.terrain().byId.get("villaes");
        if (villaes == null) return;
        var localEvents = PlayerProgressState.get(world).worldEvents()
                .activeOn(worldDay, villaes.region.toLowerCase(java.util.Locale.ROOT));
        DailyRoutine.Segment segment = LINA.segmentAt(minuteOfDay);
        if (segment == null) return;

        DailyRoutine.Activity activity = segment.activity();
        String eventDestination = ResidentEventRoutinePolicy.destination(localEvents, worldDay,
                world.isThundering() || world.isRaining());
        if ("home".equals(eventDestination)) {
            activity = DailyRoutine.Activity.REST;
        } else if ("square".equals(eventDestination)) {
            activity = DailyRoutine.Activity.SOCIAL;
        }

        Box area = new Box(villaes.x - 96, world.getBottomY(), villaes.z - 96,
                villaes.x + 96, world.getTopY(), villaes.z + 96);
        for (VerdenResidentEntity resident : world.getEntitiesByType(VerdenWorldMod.RESIDENT,
                area, candidate -> candidate.isAlive()
                        && "villaes_tavern_host".equals(candidate.getProfileId()))) {
            // A responsável continua atendendo a taverna mesmo se ainda não
            // houver cama atribuível; a rotina doméstica usa fallback seguro.
            ResidentHomeAssignmentService.ensureHome(world, resident, villaes);
            BlockPos safeTarget;
            if (activity == DailyRoutine.Activity.HOME || activity == DailyRoutine.Activity.REST) {
                safeTarget = findNearestBedApproach(world, resident);
                if (safeTarget == null) {
                    resident.updateRoutineDestination("rest_without_home:" + activity.name());
                    resident.getNavigation().stop();
                    resident.performRoutineActivity(activity);
                    continue;
                }
            } else {
                int targetX = villaes.x + 58;
                int targetZ = villaes.z + 60;
                safeTarget = findWalkablePosition(world, targetX, targetZ, 4);
                if (safeTarget == null) continue;
            }
            int x = safeTarget.getX();
            int z = safeTarget.getZ();
            int y = safeTarget.getY();
            String destinationKey = (activity == DailyRoutine.Activity.HOME
                    || activity == DailyRoutine.Activity.REST ? "home:" : "tavern:") + x + ":" + z;
            boolean destinationChanged = resident.updateRoutineDestination(destinationKey);
            double distance = resident.squaredDistanceTo(x + 0.5, y, z + 0.5);
            if (distance <= 4.0) {
                resident.getNavigation().stop();
                if (activity == DailyRoutine.Activity.WORK) {
                    // A chegada à taverna é o gatilho da produção física;
                    // a oficina ainda valida estação, depósito, insumos e cooldown.
                    ResidentWorkshopService.tryProduce(world, resident);
                }
                resident.performRoutineActivity(activity);
            } else if (destinationChanged || resident.getNavigation().isIdle()) {
                resident.getNavigation().startMovingTo(x + 0.5, y, z + 0.5, 0.65);
            }
        }
    }

    /**
     * Patrulha visual de gameplay baseada na existência de patrulhas em Nagdaar.
     * Os pontos e o ritmo de ronda são adaptações; não definem a planta canônica.
     */
    private static void tickNagdaarPatrols(ServerWorld world) {
        Location nagdaar = VerdenWorldMod.terrain().byId.get("nagdaar");
        if (nagdaar == null) return;
        Box area = new Box(nagdaar.x - 310, world.getBottomY(), nagdaar.z - 245,
                nagdaar.x + 310, world.getTopY(), nagdaar.z + 245);
        int gateX = nagdaar.x - 95;
        int gateSouth = nagdaar.z + 218;
        int[][] route = {{-9, -24}, {9, -24}, {9, -55}, {-9, -55}};

        for (VerdenResidentEntity guard : world.getEntitiesByType(VerdenWorldMod.RESIDENT, area,
                candidate -> candidate.isAlive()
                        && "nagdaar_patrol".equals(candidate.getProfileId())
                        && !PartyService.inParty(candidate)
                        && !candidate.getCommandTags().contains(RelationshipService.MOVED_TAG))) {
            // A patrulha interrompe o percurso quando identifica uma ameaça
            // próxima. O aviso é local e temporariamente limitado por mundo.
            LivingEntity threat = world.getEntitiesByClass(LivingEntity.class,
                    guard.getBoundingBox().expand(18.0),
                    candidate -> (candidate instanceof HostileEntity
                            || candidate instanceof VerdenLycanthropeEntity)
                            && candidate.isAlive() && !candidate.isRemoved()
                            && guard.canSee(candidate)
                            && io.github.lukvi.verdenworld.core.PatrolThreatPolicy.isWithinAlertRadius(
                                    guard.squaredDistanceTo(candidate), 18.0))
                    .stream().min(java.util.Comparator.comparingDouble(guard::squaredDistanceTo))
                    .orElse(null);
            if (threat != null) {
                guard.getNavigation().stop();
                guard.getLookControl().lookAt(threat, 30.0F, 30.0F);
                long now = PlayerProgressState.persistentWorldTime(world);
                long lastAlert = NAGDAAR_ALERT_COOLDOWNS.getOrDefault(world, Long.MIN_VALUE);
                if (GuardAlertPolicy.shouldAlert(now, lastAlert, 1200L)) {
                    NAGDAAR_ALERT_COOLDOWNS.put(world, now);
                    world.playSound(null, guard.getBlockPos(), SoundEvents.BLOCK_BELL_USE,
                            SoundCategory.NEUTRAL, 0.8F, 1.0F);
                    world.spawnParticles(ParticleTypes.ANGRY_VILLAGER, guard.getX(),
                            guard.getY() + 2.1, guard.getZ(), 3, 0.25, 0.15, 0.25, 0.01);
                    for (var player : world.getPlayers()) {
                        if (!player.isSpectator() && player.squaredDistanceTo(guard) <= 36.0 * 36.0) {
                            player.sendMessage(Text.translatable(io.github.lukvi.verdenworld.core.PatrolThreatPolicy
                                    .alertTranslationKey(threat instanceof VerdenLycanthropeEntity)), true);
                        }
                    }
                }
                continue;
            }
            int waypoint = world.isThundering() || world.isRaining() ? 0
                    : Math.floorMod((int) (PlayerProgressState.persistentWorldTime(world) / 600L)
                            + Math.floorMod(guard.getUuid().hashCode(), route.length), route.length);
            int x = gateX + route[waypoint][0];
            int z = gateSouth + route[waypoint][1];
            BlockPos safeTarget = findWalkablePosition(world, x, z, 3);
            if (safeTarget == null) continue;
            x = safeTarget.getX();
            z = safeTarget.getZ();
            int y = safeTarget.getY();
            String destination = "gate_patrol:" + waypoint + ":" + x + ":" + z;
            boolean changed = guard.updateRoutineDestination(destination);
            if (guard.squaredDistanceTo(x + 0.5, y, z + 0.5) <= 4.0) {
                guard.getNavigation().stop();
            } else if (changed || guard.getNavigation().isIdle()) {
                guard.getNavigation().startMovingTo(x + 0.5, y, z + 0.5, 0.72);
            }
        }
    }

    /**
     * Encontra uma cama num raio doméstico curto e escolhe um dos lados livres
     * para o morador se aproximar. O endereço residencial persiste em NBT.
     */
    private static BlockPos findNearestBedApproach(ServerWorld world, VerdenResidentEntity resident) {
        BlockPos anchor = resident.getHomeAnchor();
        if (anchor == null) return null;
        String cacheKey = anchor.getX() + ":" + anchor.getY() + ":" + anchor.getZ();
        return cachedApproach(BED_APPROACH_CACHE, resident, world, cacheKey, BED_CACHE_TTL,
                approach -> hasAdjacentBed(world, approach)
                        && !isBedApproachOccupied(world, resident, approach),
                () -> scanNearestBedApproach(world, resident, anchor));
    }

    /**
     * Evita que dois moradores reservem o mesmo espaço de descanso ao lado
     * de uma cama. A consulta é local, limitada ao bloco de aproximação e
     * nunca carrega chunks; o próprio residente não bloqueia seu destino.
     */
    private static boolean isBedApproachOccupied(ServerWorld world, VerdenResidentEntity resident,
                                                  BlockPos approach) {
        if (!world.getChunkManager().isChunkLoaded(approach.getX() >> 4, approach.getZ() >> 4)) return true;
        Box occupiedSpace = new Box(approach);
        return !world.getEntitiesByType(VerdenWorldMod.RESIDENT, occupiedSpace,
                candidate -> candidate.isAlive() && candidate != resident).isEmpty();
    }

    private static boolean hasAdjacentBed(ServerWorld world, BlockPos approach) {
        int[][] sides = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] side : sides) {
            int x = approach.getX() + side[0];
            int z = approach.getZ() + side[1];
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;
            if (world.getBlockState(new BlockPos(x, approach.getY(), z)).isIn(BlockTags.BEDS)) return true;
        }
        return false;
    }

    private static BlockPos scanNearestBedApproach(ServerWorld world, VerdenResidentEntity resident,
                                                    BlockPos anchor) {
        List<RoutineDestinationResolver.Position> candidates = new ArrayList<>();
        for (int dx = -ResidentHomePolicy.HORIZONTAL_RADIUS;
             dx <= ResidentHomePolicy.HORIZONTAL_RADIUS; dx++) {
            for (int dz = -ResidentHomePolicy.HORIZONTAL_RADIUS;
                 dz <= ResidentHomePolicy.HORIZONTAL_RADIUS; dz++) {
                for (int dy = ResidentHomePolicy.MIN_VERTICAL_OFFSET;
                     dy <= ResidentHomePolicy.MAX_VERTICAL_OFFSET; dy++) {
                    BlockPos bed = anchor.add(dx, dy, dz);
                    if (!world.getChunkManager().isChunkLoaded(bed.getX() >> 4, bed.getZ() >> 4)
                            || !world.getBlockState(bed).isIn(BlockTags.BEDS)) continue;
                    int[][] sides = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                    for (int[] side : sides) {
                        BlockPos approach = findWalkablePositionAtY(world,
                                bed.getX() + side[0], bed.getY(), bed.getZ() + side[1]);
                        if (approach != null && !isBedApproachOccupied(world, resident, approach)) {
                            candidates.add(new RoutineDestinationResolver.Position(
                                    approach.getX(), approach.getY(), approach.getZ()));
                        }
                    }
                }
            }
        }
        RoutineDestinationResolver.Position nearest = RoutineDestinationResolver.nearest(
                resident.getBlockX(), resident.getBlockY(), resident.getBlockZ(), candidates);
        return nearest == null ? null : new BlockPos(nearest.x(), nearest.y(), nearest.z());
    }

    /**
     * Oficinas são resolvidas por ocupação dos três moradores iniciais.
     * Perfis genéricos não recebem profissão por inferência.
     */
    private static BlockPos findNearestWorkstationApproach(ServerWorld world, VerdenResidentEntity resident,
                                                              int targetX, int targetY, int targetZ) {
        String profile = resident.getProfileId();
        if (!"amalia".equals(profile) && !"tomas".equals(profile) && !"ivo".equals(profile)) return null;
        String cacheKey = profile + ":" + targetX + ":" + targetY + ":" + targetZ;
        BlockPos approach = cachedApproach(WORK_APPROACH_CACHE, resident, world, cacheKey, WORK_CACHE_TTL,
                candidate -> hasAdjacentWorkstation(world, profile, candidate)
                        && claimWorkstationApproach(world, resident, profile, candidate),
                () -> scanNearestWorkstationApproach(world, resident, profile, targetX, targetY, targetZ));
        // A busca inicial ainda não passa pelo validador do cache; reivindique o
        // resultado também nesse caminho antes de entregá-lo à navegação.
        if (approach == null) {
            // Sem posto alcançável, o residente não deve bloquear uma estação
            // da atividade anterior até o fim do TTL.
            releaseWorkstationReservation(world, resident);
        } else if (!claimWorkstationApproach(world, resident, profile, approach)) {
            WORK_APPROACH_CACHE.remove(resident.getUuid());
            releaseWorkstationReservation(world, resident);
            return null;
        }
        return approach;
    }

    /**
     * Reserva um bloco de aproximação por um curto período. A reserva é por
     * mundo, expira sozinha e só é renovada pelo próprio residente.
     */
    private static boolean claimWorkstationApproach(ServerWorld world, VerdenResidentEntity resident,
                                                      String profile, BlockPos approach) {
        if (isWorkstationApproachOccupied(world, resident, approach)) return false;
        BlockPos station = findAdjacentWorkstation(world, profile, approach);
        if (station == null) return false;
        long now = PlayerProgressState.persistentWorldTime(world);
        Map<BlockPos, WorkstationReservationPolicy.Reservation> reservations =
                WORKSTATION_RESERVATIONS.computeIfAbsent(world, ignored -> new HashMap<>());
        reservations.entrySet().removeIf(entry ->
                WorkstationReservationPolicy.isExpired(entry.getValue(), now));
        // A reserva pertence ao posto, não ao lado de aproximação: moradores
        // diferentes não podem contornar a exclusividade chegando por faces opostas.
        BlockPos reservationKey = station.toImmutable();
        // A troca é atômica: se o novo posto estiver ocupado, o residente
        // conserva a reserva que já tinha em vez de ficar sem estação.
        return WorkstationReservationPolicy.tryReserve(
                reservations, reservationKey, resident.getUuid(), now, WORKSTATION_RESERVATION_TTL);
    }

    private static boolean isWorkstationApproachOccupied(ServerWorld world, VerdenResidentEntity resident,
                                                           BlockPos approach) {
        if (!world.getChunkManager().isChunkLoaded(approach.getX() >> 4, approach.getZ() >> 4)) return true;
        Box occupiedSpace = new Box(approach);
        return !world.getEntitiesByType(VerdenWorldMod.RESIDENT, occupiedSpace,
                candidate -> candidate.isAlive() && candidate != resident).isEmpty();
    }

    private static void releaseWorkstationReservation(ServerWorld world, VerdenResidentEntity resident) {
        Map<BlockPos, WorkstationReservationPolicy.Reservation> reservations = WORKSTATION_RESERVATIONS.get(world);
        if (reservations == null) return;
        UUID owner = resident.getUuid();
        reservations.entrySet().removeIf(entry -> entry.getValue().owner().equals(owner));
        if (reservations.isEmpty()) WORKSTATION_RESERVATIONS.remove(world);
    }

    private static boolean hasAdjacentWorkstation(ServerWorld world, String profile, BlockPos approach) {
        return findAdjacentWorkstation(world, profile, approach) != null;
    }

    private static BlockPos findAdjacentWorkstation(ServerWorld world, String profile, BlockPos approach) {
        int[][] sides = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] side : sides) {
            int x = approach.getX() + side[0];
            int z = approach.getZ() + side[1];
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;
            BlockPos station = new BlockPos(x, approach.getY(), z);
            if (isWorkstationFor(profile, world.getBlockState(station))) return station;
        }
        return null;
    }

    private static BlockPos scanNearestWorkstationApproach(ServerWorld world, VerdenResidentEntity resident,
                                                              String profile, int targetX, int targetY, int targetZ) {
        List<RoutineDestinationResolver.Position> candidates = new ArrayList<>();
        for (int dx = -9; dx <= 9; dx++) for (int dz = -9; dz <= 9; dz++) {
            for (int dy = -10; dy <= 4; dy++) {
                BlockPos station = new BlockPos(targetX + dx, targetY + dy, targetZ + dz);
                if (!world.getChunkManager().isChunkLoaded(station.getX() >> 4, station.getZ() >> 4)
                        || !isWorkstationFor(profile, world.getBlockState(station))) continue;
                int[][] sides = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                for (int[] side : sides) {
                    BlockPos approach = findWalkablePositionAtY(world,
                            station.getX() + side[0], station.getY(), station.getZ() + side[1]);
                    if (approach != null
                            && !isWorkstationApproachOccupied(world, resident, approach)) {
                        Map<BlockPos, WorkstationReservationPolicy.Reservation> reservations =
                                WORKSTATION_RESERVATIONS.get(world);
                        WorkstationReservationPolicy.Reservation reservation = reservations == null
                                ? null : reservations.get(station.toImmutable());
                        long now = PlayerProgressState.persistentWorldTime(world);
                        if (WorkstationReservationPolicy.isAvailable(reservation, resident.getUuid(), now)) {
                            candidates.add(new RoutineDestinationResolver.Position(
                                    approach.getX(), approach.getY(), approach.getZ()));
                        }
                    }
                }
            }
        }
        RoutineDestinationResolver.Position nearest = RoutineDestinationResolver.nearest(
                resident.getBlockX(), resident.getBlockY(), resident.getBlockZ(), candidates);
        return nearest == null ? null : new BlockPos(nearest.x(), nearest.y(), nearest.z());
    }

    private static boolean isWorkstationFor(String profile, net.minecraft.block.BlockState state) {
        String stationId = state.isOf(Blocks.FURNACE) ? "minecraft:furnace"
                : state.isOf(Blocks.SMOKER) ? "minecraft:smoker"
                : state.isOf(Blocks.BLAST_FURNACE) ? "minecraft:blast_furnace"
                : state.isOf(Blocks.COMPOSTER) ? "minecraft:composter"
                : state.isOf(Blocks.CRAFTING_TABLE) ? "minecraft:crafting_table"
                : state.isOf(Blocks.STONECUTTER) ? "minecraft:stonecutter"
                : state.isOf(Blocks.LOOM) ? "minecraft:loom" : null;
        return WorkshopProductionPolicy.supportsWorkstation(profile, stationId);
    }

    /**
     * Resolve a aproximação na mesma altura da cama/oficina. A altura por
     * heightmap levaria NPCs para cima do telhado quando o bloco fica dentro
     * de uma construção coberta.
     */
    private static BlockPos findWalkablePositionAtY(ServerWorld world, int x, int y, int z) {
        if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) return null;
        BlockPos feet = new BlockPos(x, y, z);
        BlockPos head = feet.up();
        BlockPos floor = feet.down();
        return world.getBlockState(feet).isAir() && world.getBlockState(head).isAir()
                && world.getFluidState(feet).isEmpty() && world.getFluidState(head).isEmpty()
                && ResidentPopulationService.isSafeResidentGround(world, floor) ? feet : null;
    }

    /**
     * Resolve um destino para o bloco caminhável mais próximo, sem gerar chunks.
     * A busca é pequena e só ocorre na atualização periódica das rotinas.
     */
    private static BlockPos findWalkablePosition(ServerWorld world, int targetX, int targetZ, int radius) {
        WalkableTargetResolver.Offset offset = WalkableTargetResolver.nearest(
                targetX, targetZ, radius, (x, z) ->
                        ResidentPopulationService.findSafeStandPosition(world, x, z) != null);
        if (offset == null) return null;
        // Recalcula a mesma posição segura a partir do piso geográfico; nunca usa
        // a altura máxima do chunk, que pode corresponder ao telhado de uma casa.
        return ResidentPopulationService.findSafeStandPosition(world, offset.x(), offset.z());
    }

    private static int[] destinationOffset(String profile, String destination) {
        if ("home".equals(destination)) {
            return switch (profile) {
                case "amalia" -> new int[]{-12, -7};
                case "tomas" -> new int[]{13, -4};
                default -> new int[]{2, 14};
            };
        }
        return switch (destination) {
            case "bakery" -> new int[]{100, -98};
            case "fields" -> new int[]{260, 190};
            case "workshop" -> new int[]{-300, -100};
            case "square" -> new int[]{8, 12};
            default -> new int[]{8, 12};
        };
    }

    /** Agenda legada preservada sem alterar a população ou a geração de Flerin. */
    private static void tickFlerinDemoResidents(ServerWorld world,int minute) {
        Location flerin=VerdenWorldMod.terrain().byId.get("flerin");
        if(flerin==null) return;
        Box area=new Box(flerin.x-420,world.getBottomY(),flerin.z-360,flerin.x+420,world.getTopY(),flerin.z+360);
        for(VerdenResidentEntity resident:world.getEntitiesByType(VerdenWorldMod.RESIDENT,area,VerdenResidentEntity::isAlive)) {
            if (resident.hasVehicle()) continue;
            DailyRoutine routine=switch(resident.getProfileId()) { case "amalia"->AMALIA; case "tomas"->TOMAS; case "ivo"->IVO; default->null; };
            if(routine==null) continue;
            String destination=routine.destinationAt(minute);
            if(destination==null) continue;
            int[] offset=destinationOffset(resident.getProfileId(),destination);
            int x=flerin.x+offset[0],z=flerin.z+offset[1];
            world.getChunk(x>>4,z>>4);
            int y=world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,x,z);
            double distance=resident.squaredDistanceTo(x+0.5,y,z+0.5);
            if(distance<=4.0) resident.getNavigation().stop();
            else if(resident.getNavigation().isIdle()) resident.getNavigation().startMovingTo(x+0.5,y,z+0.5,0.65);
        }
    }
}