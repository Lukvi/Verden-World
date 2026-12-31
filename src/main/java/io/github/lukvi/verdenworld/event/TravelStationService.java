package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VoyagePath;
import io.github.lukvi.verdenworld.core.WaterRouter;
import io.github.lukvi.verdenworld.entity.LandVehicleEntity;
import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.SailingVesselEntity;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.world.RoadNetworkStructures;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.vehicle.ChestBoatEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Pontos de partida: carruagem e barco esperando, com o condutor, na saída de cada cidade. */
public final class TravelStationService {
    public static final String TAG = "verden_station";
    private static final double APPEAR = 160, VANISH = 224, ANNOUNCE = 400;

    private static final Map<String, List<Entity>> ACTIVE = new HashMap<>();
    private static final Map<String, Optional<VoyagePath.Point>> SPOTS = new HashMap<>();
    private static final Set<UUID> OWNED = new HashSet<>();
    private static final Set<String> TOLD = new HashSet<>();

    private TravelStationService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (world.getTime() % 40 != 0
                    || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
            update(world, world.getPlayers().stream().filter(p -> !p.isSpectator()).map(Entity::getPos).toList());
            world.getPlayers().forEach(TravelStationService::announce);
        });
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity.getCommandTags().contains(TAG) && !OWNED.contains(entity.getUuid()))
                world.getServer().execute(entity::discard);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            ACTIVE.values().forEach(TravelStationService::remove);
            ACTIVE.clear();
            SPOTS.clear();
            TOLD.clear();
        });
    }

    /** Coloca ou tira os postos conforme os pontos de referência (as posições dos jogadores). */
    public static void update(ServerWorld world, List<Vec3d> anchors) {
        for (Location town : VerdenWorldMod.terrain().locations) {
            if (!town.isSettlement()) continue;
            boolean close = anchors.stream().anyMatch(a -> Math.hypot(a.x - town.x, a.z - town.z) < 600);
            for (boolean boat : new boolean[]{false, true}) {
                String key = town.id + (boat ? ":barco" : ":carruagem");
                VoyagePath.Point spot = close || ACTIVE.containsKey(key)
                        ? spot(key, town, boat).orElse(null) : null;
                double nearest = spot == null ? Double.MAX_VALUE : anchors.stream()
                        .mapToDouble(a -> Math.hypot(a.x - spot.x(), a.z - spot.z())).min().orElse(Double.MAX_VALUE);
                List<Entity> station = ACTIVE.get(key);
                if (station != null && (nearest > VANISH || station.stream().anyMatch(Entity::isRemoved))) {
                    remove(station);
                    ACTIVE.remove(key);
                } else if (station == null && nearest < APPEAR && world.getChunkManager().getWorldChunk(
                        (int) Math.floor(spot.x()) >> 4, (int) Math.floor(spot.z()) >> 4, false) != null) {
                    ACTIVE.put(key, spawn(world, spot, boat));
                }
            }
        }
    }

    /** Onde fica o posto: no começo da estrada ou no porto. Vazio quando a cidade não tem. */
    public static Optional<VoyagePath.Point> spot(String key, Location town, boolean boat) {
        return SPOTS.computeIfAbsent(key, ignored -> {
            if (boat) {
                WaterRouter.Water water = (x, z) -> VerdenWorldMod.terrain().sample(x, z).hasWater();
                return Optional.ofNullable(WaterRouter.harbor(water, town.x, town.z));
            }
            for (Location to : VerdenWorldMod.terrain().locations) {
                if (to == town || !to.isSettlement()) continue;
                var road = RoadNetworkStructures.roadPath(VerdenWorldMod.terrain(), town.id, to.id);
                if (road != null) return Optional.of(road.get(0));
            }
            return Optional.empty();
        });
    }

    private static void announce(ServerPlayerEntity player) {
        for (Location town : VerdenWorldMod.terrain().locations) {
            if (!town.isSettlement() || Math.hypot(town.x - player.getX(), town.z - player.getZ()) > ANNOUNCE)
                continue;
            VoyagePath.Point spot = spot(town.id + ":carruagem", town, false).orElse(null);
            if (spot == null || !TOLD.add(player.getUuidAsString() + town.id)) continue;
            double dx = spot.x() - player.getX(), dz = spot.z() - player.getZ();
            String direction = Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? "leste" : "oeste")
                    : (dz > 0 ? "sul" : "norte");
            player.sendMessage(Text.literal("Há carruagens para contratar em " + town.name + ", a "
                    + Math.round(Math.hypot(dx, dz)) + " blocos ao " + direction + "."), false);
        }
    }

    private static List<Entity> spawn(ServerWorld world, VoyagePath.Point spot, boolean boat) {
        List<Entity> station = new ArrayList<>();
        int bx = (int) Math.floor(spot.x()), bz = (int) Math.floor(spot.z());
        double y = boat ? world.getTopY(Heightmap.Type.MOTION_BLOCKING, bx, bz) - 0.75
                : world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, bx, bz);
        Entity vehicle = (boat ? VerdenWorldMod.SAILING_BOAT_ENTITY
                : VerdenWorldMod.PASSENGER_CARRIAGE_ENTITY).create(world);
        if (vehicle == null) return station;
        if (vehicle instanceof SailingVesselEntity vessel) vessel.setOnVoyage();
        vehicle.refreshPositionAndAngles(spot.x(), y, spot.z(), 0, 0);
        add(world, station, vehicle);
        String occupation = boat ? "Marinheiro" : "Cocheiro";
        VerdenResidentEntity driver = VerdenWorldMod.RESIDENT.create(world);
        var entry = ResidentPopulationCatalog.entries().stream()
                .filter(e -> e.profile().occupation().equals(occupation)).findFirst().orElse(null);
        if (driver != null && entry != null) {
            driver.assignProfile(ResidentProfile.byId(entry.profile().id()));
            driver.refreshPositionAndAngles(spot.x() + (boat ? 0 : 2), y, spot.z(), 90, 0);
            driver.setAiDisabled(true);
            driver.setCustomName(Text.literal(occupation + " · clique para viajar"));
            driver.setCustomNameVisible(true);
            add(world, station, driver);
            if (boat) driver.startRiding(vehicle, true);
        }
        HorseEntity horse = boat ? null : EntityType.HORSE.create(world);
        if (horse != null) {
            horse.refreshPositionAndAngles(spot.x(), y, spot.z() + 3, 0, 0);
            horse.setTame(true);
            horse.setAiDisabled(true);
            add(world, station, horse);
            ((ChestBoatEntity) vehicle).attachLeash(horse, true);
        }
        return station;
    }

    private static void add(ServerWorld world, List<Entity> station, Entity entity) {
        entity.addCommandTag(TAG);
        entity.setInvulnerable(true);
        OWNED.add(entity.getUuid());
        if (world.spawnEntity(entity)) station.add(entity);
    }

    private static void remove(List<Entity> station) {
        for (Entity entity : station) {
            OWNED.remove(entity.getUuid());
            if (entity instanceof LandVehicleEntity land) land.detachLeash(true, false);
            entity.discard();
        }
    }
}
