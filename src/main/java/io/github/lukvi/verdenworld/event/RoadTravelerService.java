package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.TransportCatalog;
import io.github.lukvi.verdenworld.core.VoyagePath;
import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.world.RoadNetworkStructures;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.vehicle.ChestBoatEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Gente viajando pelas estradas: a pé ou a cavalo com carroça, só perto de quem está jogando. */
public final class RoadTravelerService {
    private static final String TAG = "verden_traveler";
    private static final int NEARBY_LIMIT = 4, TOTAL_LIMIT = 24;
    private static final double MIN_SPAWN = 40, MAX_SPAWN = 90, DESPAWN = 160;
    private static final String[][] ROADS = {
            {"veroogh", "intersecao_rios"}, {"nagdaar", "intersecao_rios"}, {"jord", "intersecao_rios"},
            {"flerin", "intersecao_rios"}, {"veroogh", "montainezz"}, {"veroogh", "geerd"},
            {"nagdaar", "hejury"}, {"nagdaar", "hyjnottir"}, {"jord", "okse"}, {"flerin", "verfaeg"},
            {"verfaeg", "villaes"}, {"flerin", "rodi"}, {"rodi", "hjam"}, {"veroogh", "suttbahr"},
            {"suttbahr", "flerin"}};

    private static final List<Traveler> ACTIVE = new ArrayList<>();
    private static final Set<UUID> OWNED = new HashSet<>();
    private static List<List<VoyagePath.Point>> roads;

    private RoadTravelerService() { }

    private static final class Traveler {
        VerdenResidentEntity person;
        HorseEntity horse;
        Entity cart;
        List<VoyagePath.Point> road;
        int index, step;

        MobEntity mover() {
            return horse != null ? horse : person;
        }
    }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (!(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
            update(world, world.getPlayers().stream().filter(p -> !p.isSpectator()).map(Entity::getPos).toList());
        });
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity.getCommandTags().contains(TAG) && !OWNED.contains(entity.getUuid()))
                world.getServer().execute(entity::discard);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            ACTIVE.forEach(RoadTravelerService::remove);
            ACTIVE.clear();
            roads = null;
        });
    }

    /** Atualiza os viajantes em torno de pontos de referência (as posições dos jogadores). */
    public static void update(ServerWorld world, List<Vec3d> anchors) {
        if (world.getTime() % 20 != 0) return;
        ACTIVE.removeIf(traveler -> {
            if (traveler.person.getWorld() != world) return false;
            boolean gone = traveler.person.isRemoved() || traveler.mover().isRemoved()
                    || anchors.stream().noneMatch(a -> flat(a, traveler.mover().getPos()) < DESPAWN)
                    || !walk(world, traveler);
            if (gone) remove(traveler);
            return gone;
        });
        if (world.getTime() % 100 != 0) return;
        for (Vec3d anchor : anchors) {
            long nearby = ACTIVE.stream().filter(t -> flat(anchor, t.mover().getPos()) < DESPAWN).count();
            if (nearby < NEARBY_LIMIT && ACTIVE.size() < TOTAL_LIMIT) spawn(world, anchor);
        }
    }

    /** Viajantes ativos, para verificação. */
    public static List<Entity> travelers() {
        return ACTIVE.stream().<Entity>map(Traveler::mover).toList();
    }

    private static double flat(Vec3d a, Vec3d b) {
        return Math.hypot(a.x - b.x, a.z - b.z);
    }

    private static boolean loaded(ServerWorld world, double x, double z) {
        return world.getChunkManager().getWorldChunk((int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4, false) != null;
    }

    private static double ground(ServerWorld world, VoyagePath.Point p) {
        return world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                (int) Math.floor(p.x()), (int) Math.floor(p.z()));
    }

    private static boolean walk(ServerWorld world, Traveler traveler) {
        Vec3d at = traveler.mover().getPos();
        while (true) {
            VoyagePath.Point next = traveler.road.get(traveler.index);
            if (Math.hypot(next.x() - at.x, next.z() - at.z) > 8) break;
            int following = traveler.index + traveler.step;
            if (following < 0 || following >= traveler.road.size()) return false;
            traveler.index = following;
        }
        VoyagePath.Point target = traveler.road.get(traveler.index);
        if (loaded(world, target.x(), target.z()))
            traveler.mover().getNavigation().startMovingTo(target.x(), ground(world, target), target.z(),
                    traveler.horse != null ? 0.8 : 0.55);
        return true;
    }

    private static List<List<VoyagePath.Point>> roads() {
        if (roads == null) {
            roads = new ArrayList<>();
            for (String[] ends : ROADS) {
                List<VoyagePath.Point> path = RoadNetworkStructures.roadPath(VerdenWorldMod.terrain(), ends[0], ends[1]);
                if (path != null) roads.add(path);
            }
        }
        return roads;
    }

    private static void spawn(ServerWorld world, Vec3d anchor) {
        List<Traveler> spots = new ArrayList<>();
        for (List<VoyagePath.Point> road : roads()) {
            for (int i = 1; i < road.size() - 1; i++) {
                double d = Math.hypot(road.get(i).x() - anchor.x, road.get(i).z() - anchor.z);
                if (d < MIN_SPAWN || d > MAX_SPAWN || !loaded(world, road.get(i).x(), road.get(i).z())) continue;
                Traveler spot = new Traveler();
                spot.road = road;
                spot.index = i;
                spots.add(spot);
            }
        }
        if (spots.isEmpty()) return;
        var random = world.getRandom();
        Traveler traveler = spots.get(random.nextInt(spots.size()));
        traveler.step = random.nextBoolean() ? 1 : -1;
        VoyagePath.Point start = traveler.road.get(traveler.index);
        double y = ground(world, start);
        // Profissões sem veículo próprio, para o serviço de transporte não lhes dar outro.
        var entries = ResidentPopulationCatalog.entries().stream()
                .filter(e -> TransportCatalog.forOccupation(e.profile().occupation()) == null).toList();
        VerdenResidentEntity person = VerdenWorldMod.RESIDENT.create(world);
        if (person == null || entries.isEmpty()) return;
        person.assignProfile(ResidentProfile.byId(entries.get(random.nextInt(entries.size())).profile().id()));
        person.refreshPositionAndAngles(start.x(), y, start.z(), 0, 0);
        if (!add(world, person)) return;
        traveler.person = person;
        if (random.nextInt(3) == 0) {
            HorseEntity horse = EntityType.HORSE.create(world);
            Entity cart = VerdenWorldMod.CARGO_CART_ENTITY.create(world);
            if (horse != null && cart != null) {
                horse.refreshPositionAndAngles(start.x(), y, start.z(), 0, 0);
                horse.setTame(true);
                VoyagePath.Point behind = traveler.road.get(traveler.index - traveler.step);
                double dx = behind.x() - start.x(), dz = behind.z() - start.z(), d = Math.max(0.1, Math.hypot(dx, dz));
                cart.refreshPositionAndAngles(start.x() + dx / d * 2.6, y, start.z() + dz / d * 2.6, 0, 0);
                if (add(world, horse) && add(world, cart)) {
                    traveler.horse = horse;
                    traveler.cart = cart;
                    ((ChestBoatEntity) cart).attachLeash(horse, true);
                    person.startRiding(horse, true);
                }
            }
        }
        ACTIVE.add(traveler);
    }

    private static boolean add(ServerWorld world, Entity entity) {
        entity.addCommandTag(TAG);
        OWNED.add(entity.getUuid());
        return world.spawnEntity(entity);
    }

    private static void remove(Traveler traveler) {
        if (traveler.cart instanceof ChestBoatEntity cart) cart.detachLeash(true, false);
        for (Entity entity : new Entity[]{traveler.person, traveler.horse, traveler.cart}) {
            if (entity == null) continue;
            OWNED.remove(entity.getUuid());
            entity.discard();
        }
    }
}
