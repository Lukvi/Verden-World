package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.DailyRoutine;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.core.WorldEvent;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.world.Heightmap;

import java.util.List;
import java.util.HashSet;
import java.util.Set;

/**
 * Primeira camada de rotina dos moradores iniciais.
 * Os horários e pontos são adaptações de gameplay, não afirmações de cânone.
 */
public final class ResidentRoutineService {
    private static final DailyRoutine AMALIA = new DailyRoutine(List.of(
            segment(0, 300, DailyRoutine.Activity.HOME, "home"),
            segment(300, 840, DailyRoutine.Activity.WORK, "bakery"),
            segment(840, 1020, DailyRoutine.Activity.SOCIAL, "square"),
            segment(1020, 1440, DailyRoutine.Activity.HOME, "home")
    ));
    private static final DailyRoutine TOMAS = new DailyRoutine(List.of(
            segment(0, 360, DailyRoutine.Activity.HOME, "home"),
            segment(360, 720, DailyRoutine.Activity.WORK, "fields"),
            segment(720, 900, DailyRoutine.Activity.REST, "home"),
            segment(900, 1140, DailyRoutine.Activity.SOCIAL, "square"),
            segment(1140, 1440, DailyRoutine.Activity.HOME, "home")
    ));
    private static final DailyRoutine IVO = new DailyRoutine(List.of(
            segment(0, 420, DailyRoutine.Activity.HOME, "home"),
            segment(420, 960, DailyRoutine.Activity.WORK, "workshop"),
            segment(960, 1140, DailyRoutine.Activity.SOCIAL, "square"),
            segment(1140, 1440, DailyRoutine.Activity.HOME, "home")
    ));
    private static final DailyRoutine LINA = new DailyRoutine(List.of(
            segment(0, 360, DailyRoutine.Activity.REST, "tavern"),
            segment(360, 720, DailyRoutine.Activity.WORK, "tavern"),
            segment(720, 900, DailyRoutine.Activity.SOCIAL, "tavern"),
            segment(900, 1200, DailyRoutine.Activity.WORK, "tavern"),
            segment(1200, 1440, DailyRoutine.Activity.REST, "tavern")
    ));

    private ResidentRoutineService() { }

    private static DailyRoutine.Segment segment(int start, int end, DailyRoutine.Activity activity, String destination) {
        return new DailyRoutine.Segment(start, end, activity, destination);
    }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(ResidentRoutineService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 100L != 0L) return;
        if (!(world.getChunkManager().getChunkGenerator() instanceof io.github.lukvi.verdenworld.world.VerdenChunkGenerator)) return;
        Location flerin = VerdenWorldMod.terrain().byId.get("flerin");
        if (flerin == null) return;

        int minuteOfDay = (int) ((world.getTimeOfDay() % 24000L) * DailyRoutine.MINUTES_PER_DAY / 24000L);
        long worldDay = VerdenCalendar.atWorldTicks(world.getTime()).dayOfWorld();
        var localEvents = PlayerProgressState.get(world).worldEvents()
                .activeOn(worldDay, flerin.region.toLowerCase(java.util.Locale.ROOT));
        String eventDestination = world.isThundering() || world.isRaining() ? "home" : null;
        if (eventDestination == null) for (WorldEvent event : localEvents) {
            if (event.category() == WorldEvent.Category.WEATHER) {
                eventDestination = "home";
                break;
            }
            if (event.category() == WorldEvent.Category.TRADE
                    || event.category() == WorldEvent.Category.COMMUNITY
                    || event.category() == WorldEvent.Category.TRAVEL
                    || event.category() == WorldEvent.Category.DISCOVERY) {
                eventDestination = "square";
            }
        }
        Box villageArea = new Box(flerin.x - 420, world.getBottomY(), flerin.z - 360,
                flerin.x + 420, world.getTopY(), flerin.z + 360);
        for (VerdenResidentEntity resident : world.getEntitiesByType(VerdenWorldMod.RESIDENT,
                villageArea, VerdenResidentEntity::isAlive)) {
            DailyRoutine routine = switch (resident.getProfileId()) {
                case "amalia" -> AMALIA;
                case "tomas" -> TOMAS;
                case "ivo" -> IVO;
                default -> null;
            };
            if (routine == null) continue;
            DailyRoutine.Segment currentSegment = routine.segmentAt(minuteOfDay);
            String destination = eventDestination != null ? eventDestination
                    : currentSegment == null ? null : currentSegment.destinationId();
            DailyRoutine.Activity activity = eventDestination != null
                    ? ("home".equals(eventDestination) ? DailyRoutine.Activity.HOME : DailyRoutine.Activity.SOCIAL)
                    : currentSegment == null ? null : currentSegment.activity();
            if (destination == null) continue;

            int[] offset = destinationOffset(resident.getProfileId(), destination);
            int x = flerin.x + offset[0];
            int z = flerin.z + offset[1];

            // Procura um bloco realmente caminhável perto do destino desejado.
            // Não carrega chunks à força e não envia moradores para água, paredes,
            // tetos baixos ou bordas sem piso.
            BlockPos safeTarget = findWalkablePosition(world, x, z, 4);
            if (safeTarget == null) continue;
            x = safeTarget.getX();
            z = safeTarget.getZ();
            int y = safeTarget.getY();
            double distance = resident.squaredDistanceTo(x + 0.5, y, z + 0.5);
            String destinationKey = destination + ":" + x + ":" + z;
            boolean destinationChanged = resident.updateRoutineDestination(destinationKey);
            if (distance <= 4.0) {
                resident.getNavigation().stop();
                resident.performRoutineActivity(activity);
            } else if (destinationChanged || resident.getNavigation().isIdle()) {
                resident.getNavigation().startMovingTo(x + 0.5, y, z + 0.5, 0.65);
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
            for (Location location : terrain.locations) {
                if (location.pending || !isRoutineSettlement(location)) continue;
                double dx = location.x - player.getX();
                double dz = location.z - player.getZ();
                if (dx * dx + dz * dz <= 220.0 * 220.0) activeLocalities.add(location.id);
            }
        }

        for (String localityId : activeLocalities) {
            Location location = terrain.byId.get(localityId);
            if (location == null || !world.getChunkManager().isChunkLoaded(location.x >> 4, location.z >> 4)) continue;
            var localEvents = PlayerProgressState.get(world).worldEvents().activeOn(
                    worldDay, location.region.toLowerCase(java.util.Locale.ROOT));
            boolean weatherEvent = localEvents.stream()
                    .anyMatch(event -> event.category() == WorldEvent.Category.WEATHER);
            boolean communityEvent = localEvents.stream().anyMatch(event ->
                    event.category() == WorldEvent.Category.COMMUNITY
                            || event.category() == WorldEvent.Category.TRADE
                            || event.category() == WorldEvent.Category.TRAVEL
                            || event.category() == WorldEvent.Category.DISCOVERY);
            Box area = new Box(location.x - 112, world.getBottomY(), location.z - 112,
                    location.x + 112, world.getTopY(), location.z + 112);
            for (VerdenResidentEntity resident : world.getEntitiesByType(VerdenWorldMod.RESIDENT,
                    area, ResidentRoutineService::usesAmbientRoutine)) {
                int spreadX = Math.floorMod(resident.getUuid().hashCode(), 17) - 8;
                int spreadZ = Math.floorMod(resident.getUuid().hashCode() >>> 4, 17) - 8;
                boolean traveler = "traveler".equals(resident.getProfileId());
                DailyRoutine.Activity activity;
                int targetX;
                int targetZ;

                if (world.isThundering() || world.isRaining() || weatherEvent
                        || minuteOfDay < 360 || minuteOfDay >= 1200) {
                    activity = DailyRoutine.Activity.REST;
                    targetX = resident.getBlockX();
                    targetZ = resident.getBlockZ();
                } else if (communityEvent) {
                    activity = DailyRoutine.Activity.SOCIAL;
                    targetX = location.x + 8 + spreadX;
                    targetZ = location.z + 14 + spreadZ;
                } else if (traveler) {
                    activity = DailyRoutine.Activity.TRAVEL;
                    int direction = minuteOfDay < 840 ? 1 : -1;
                    targetX = location.x + direction * 48 + spreadX;
                    targetZ = location.z - 28 + spreadZ;
                } else if (minuteOfDay < 660) {
                    activity = DailyRoutine.Activity.WORK;
                    targetX = location.x + 26 + spreadX;
                    targetZ = location.z - 18 + spreadZ;
                } else if (minuteOfDay < 900) {
                    activity = DailyRoutine.Activity.SOCIAL;
                    targetX = location.x + 8 + spreadX;
                    targetZ = location.z + 14 + spreadZ;
                } else {
                    activity = DailyRoutine.Activity.SHOPPING;
                    targetX = location.x - 24 + spreadX;
                    targetZ = location.z + 18 + spreadZ;
                }

                if (activity == DailyRoutine.Activity.REST) {
                    String restKey = "ambient_rest:" + resident.getBlockX() + ":" + resident.getBlockZ();
                    resident.updateRoutineDestination(restKey);
                    resident.getNavigation().stop();
                    resident.performRoutineActivity(activity);
                    continue;
                }

                if (!world.getChunkManager().isChunkLoaded(targetX >> 4, targetZ >> 4)) continue;
                int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, targetX, targetZ);
                var feet = new net.minecraft.util.math.BlockPos(targetX, y, targetZ);
                if (!world.getBlockState(feet).isAir() || !world.getBlockState(feet.up()).isAir()
                        || !world.getBlockState(feet.down()).isSolidBlock(world, feet.down())
                        || !world.getFluidState(feet).isEmpty()) continue;
                String destination = "ambient:" + activity.name() + ":" + targetX + ":" + targetZ;
                boolean changed = resident.updateRoutineDestination(destination);
                if (resident.squaredDistanceTo(targetX + 0.5, y, targetZ + 0.5) <= 4.0) {
                    resident.getNavigation().stop();
                    resident.performRoutineActivity(activity);
                } else if (changed || resident.getNavigation().isIdle()) {
                    resident.getNavigation().startMovingTo(targetX + 0.5, y, targetZ + 0.5,
                            traveler ? 0.72 : 0.62);
                }
            }
        }
    }

    private static boolean usesAmbientRoutine(VerdenResidentEntity resident) {
        String id = resident.getProfileId();
        return resident.isAlive() && (id.startsWith("local_") || "local".equals(id)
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
        if (world.isThundering() || world.isRaining()
                || localEvents.stream().anyMatch(event -> event.category() == WorldEvent.Category.WEATHER)) {
            activity = DailyRoutine.Activity.REST;
        } else if (!localEvents.isEmpty()) {
            activity = DailyRoutine.Activity.SOCIAL;
        }

        Box area = new Box(villaes.x - 96, world.getBottomY(), villaes.z - 96,
                villaes.x + 96, world.getTopY(), villaes.z + 96);
        int x = villaes.x + 58;
        int z = villaes.z + 60;
        BlockPos safeTarget = findWalkablePosition(world, x, z, 4);
        if (safeTarget == null) return;
        x = safeTarget.getX();
        z = safeTarget.getZ();
        int y = safeTarget.getY();
        String destinationKey = "tavern:" + x + ":" + z;
        for (VerdenResidentEntity resident : world.getEntitiesByType(VerdenWorldMod.RESIDENT,
                area, candidate -> candidate.isAlive()
                        && "villaes_tavern_host".equals(candidate.getProfileId()))) {
            boolean destinationChanged = resident.updateRoutineDestination(destinationKey);
            double distance = resident.squaredDistanceTo(x + 0.5, y, z + 0.5);
            if (distance <= 4.0) {
                resident.getNavigation().stop();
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
                        && "nagdaar_patrol".equals(candidate.getProfileId()))) {
            int waypoint = world.isThundering() || world.isRaining() ? 0
                    : Math.floorMod((int) (world.getTime() / 600L)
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
     * Resolve um destino para o bloco caminhável mais próximo, sem gerar chunks.
     * A busca é pequena e só ocorre na atualização periódica das rotinas.
     */
    private static BlockPos findWalkablePosition(ServerWorld world, int targetX, int targetZ, int radius) {
        BlockPos best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int x = targetX + dx;
                int z = targetZ + dz;
                int distance = dx * dx + dz * dz;
                if (distance > bestDistance || !world.getChunkManager().isChunkLoaded(x >> 4, z >> 4))
                    continue;
                int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
                BlockPos feet = new BlockPos(x, y, z);
                BlockPos head = feet.up();
                BlockPos floor = feet.down();
                if (!world.getBlockState(feet).isAir() || !world.getBlockState(head).isAir()
                        || !world.getFluidState(feet).isEmpty() || !world.getFluidState(head).isEmpty()
                        || !world.getBlockState(floor).isSolidBlock(world, floor)) continue;
                best = feet.toImmutable();
                bestDistance = distance;
            }
        }
        return best;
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
            case "bakery" -> new int[]{52, -128};
            case "fields" -> new int[]{260, 190};
            case "workshop" -> new int[]{-235, 12};
            case "square" -> new int[]{8, 12};
            default -> new int[]{8, 12};
        };
    }
}
