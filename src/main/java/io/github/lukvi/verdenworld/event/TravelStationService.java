package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VoyagePath;
import io.github.lukvi.verdenworld.entity.LandVehicleEntity;
import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.SailingVesselEntity;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import io.github.lukvi.verdenworld.world.StationSpots;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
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
    public static final String SKY = "verden_station_sky";
    private static final double APPEAR = 160, VANISH = 224, ANNOUNCE = 400;

    private static final Map<String, List<Entity>> ACTIVE = new HashMap<>();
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
                    if (boat) StationSpots.quay(VerdenWorldMod.terrain(), town).ifPresent(q -> pier(world, q));
                    else depot(world, spot);
                    ACTIVE.put(key, spawn(world, spot, boat));
                }
            }
        }
    }

    /** Onde o veículo do posto espera. Vazio quando a cidade não tem estrada ou água. */
    public static Optional<VoyagePath.Point> spot(String key, Location town, boolean boat) {
        return boat ? StationSpots.quay(VerdenWorldMod.terrain(), town).map(StationSpots.Quay::berth)
                : StationSpots.carriage(VerdenWorldMod.terrain(), town);
    }

    private static boolean ground(ServerWorld world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        return state.isOf(Blocks.GRASS_BLOCK) || state.isOf(Blocks.DIRT) || state.isOf(Blocks.DIRT_PATH)
                || state.isOf(Blocks.COARSE_DIRT) || state.isOf(Blocks.SAND) || state.isOf(Blocks.GRAVEL)
                || state.isOf(Blocks.STONE) || state.isOf(Blocks.SNOW_BLOCK);
    }

    private static void put(ServerWorld world, BlockPos pos, BlockState state) {
        if (world.getBlockState(pos).isReplaceable()) world.setBlockState(pos, state);
    }

    private static int surface(ServerWorld world, int x, int z) {
        world.getChunk(x >> 4, z >> 4);
        return world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    /** Mastro com bandeira e lanterna, que se vê de longe. */
    private static void mast(ServerWorld world, int x, int y, int z, int height, BlockState flag) {
        for (int i = 0; i < height; i++) put(world, new BlockPos(x, y + i, z), Blocks.SPRUCE_FENCE.getDefaultState());
        put(world, new BlockPos(x, y + height, z), Blocks.LANTERN.getDefaultState());
        for (int i = 1; i <= 2; i++) for (int h = 1; h <= 2; h++)
            put(world, new BlockPos(x + i, y + height - h, z), flag);
    }

    /**
     * Estação: um abrigo ao lado de onde a carruagem espera. Só troca terra e pedra do chão e ocupa
     * ar; não derruba nada do que já existe.
     */
    private static void depot(ServerWorld world, VoyagePath.Point spot) {
        int cx = (int) Math.floor(spot.x()) - 7, cz = (int) Math.floor(spot.z());
        int y = surface(world, cx, cz);
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            BlockPos floor = new BlockPos(cx + dx, y - 1, cz + dz);
            if (ground(world, floor)) world.setBlockState(floor, Math.abs(dx) == 3 || Math.abs(dz) == 3
                    ? Blocks.STONE_BRICKS.getDefaultState() : Blocks.SPRUCE_PLANKS.getDefaultState());
        }
        for (int dx : new int[]{-2, 2}) for (int dz : new int[]{-2, 2})
            for (int h = 0; h < 3; h++)
                put(world, new BlockPos(cx + dx, y + h, cz + dz), Blocks.SPRUCE_FENCE.getDefaultState());
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++)
            put(world, new BlockPos(cx + dx, y + 3, cz + dz), Blocks.DARK_OAK_SLAB.getDefaultState());
        put(world, new BlockPos(cx - 2, y, cz), Blocks.BARREL.getDefaultState());
        put(world, new BlockPos(cx - 2, y, cz + 1), Blocks.HAY_BLOCK.getDefaultState());
        mast(world, cx, y + 4, cz, 6, Blocks.YELLOW_WOOL.getDefaultState());
    }

    /** Píer da margem até o barco, um bloco acima da água, parando antes do casco. */
    private static void pier(ServerWorld world, StationSpots.Quay quay) {
        double dx = quay.berth().x() - quay.shore().x(), dz = quay.berth().z() - quay.shore().z();
        double length = Math.hypot(dx, dz);
        if (length < 3) return;
        int bx = (int) Math.floor(quay.berth().x()), bz = (int) Math.floor(quay.berth().z());
        int y = surface(world, bx, bz) - 1;
        for (double d = 0; d <= length - 2.5; d += 0.5) {
            int x = (int) Math.floor(quay.shore().x() + dx / length * d);
            int z = (int) Math.floor(quay.shore().z() + dz / length * d);
            world.getChunk(x >> 4, z >> 4);
            for (int side = 0; side <= 1; side++)
                put(world, new BlockPos(x + (Math.abs(dz) > Math.abs(dx) ? side : 0), y + 1,
                        z + (Math.abs(dz) > Math.abs(dx) ? 0 : side)), Blocks.SPRUCE_SLAB.getDefaultState());
        }
        int sx = (int) Math.floor(quay.shore().x()), sz = (int) Math.floor(quay.shore().z());
        mast(world, sx, surface(world, sx, sz), sz, 7, Blocks.BLUE_WOOL.getDefaultState());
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
                    + Math.round(Math.hypot(dx, dz)) + " blocos ao " + direction
                    + ". Procure a bandeira amarela ou o ícone de carruagem no mapa."), false);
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
        if (!boat) balloon(world, station, spot.x() - 7, spot.z() + 12);
        return station;
    }

    /** Ao lado da estação, o balão preso ao chão e o balonista. */
    private static void balloon(ServerWorld world, List<Entity> station, double x, double z) {
        double y = surface(world, (int) Math.floor(x), (int) Math.floor(z));
        var balloon = VerdenWorldMod.BALLOON_ENTITY.create(world);
        VerdenResidentEntity pilot = VerdenWorldMod.RESIDENT.create(world);
        var entry = ResidentPopulationCatalog.entries().stream()
                .filter(e -> e.profile().occupation().equals("Cocheiro")).findFirst().orElse(null);
        if (balloon == null || pilot == null || entry == null) return;
        balloon.setOnVoyage();
        balloon.refreshPositionAndAngles(x, y, z, 0, 0);
        balloon.addCommandTag(SKY);
        add(world, station, balloon);
        pilot.assignProfile(ResidentProfile.byId(entry.profile().id()));
        pilot.refreshPositionAndAngles(x + 2.5, y, z, 90, 0);
        pilot.setAiDisabled(true);
        pilot.setCustomName(Text.literal("Balonista · clique para voar"));
        pilot.setCustomNameVisible(true);
        pilot.addCommandTag(SKY);
        add(world, station, pilot);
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
