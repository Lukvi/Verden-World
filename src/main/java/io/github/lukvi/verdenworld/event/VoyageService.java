package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VoyageFarePolicy;
import io.github.lukvi.verdenworld.core.VoyagePath;
import io.github.lukvi.verdenworld.network.VerdenJournalPayload;
import io.github.lukvi.verdenworld.network.VerdenVoyageHudPayload;
import io.github.lukvi.verdenworld.core.VoyageUi;
import io.github.lukvi.verdenworld.core.WaterRouter;
import io.github.lukvi.verdenworld.entity.LandVehicleEntity;
import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.SailingVesselEntity;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.network.VerdenVoyagePayload;
import io.github.lukvi.verdenworld.world.RoadNetworkStructures;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.vehicle.ChestBoatEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.world.Heightmap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Viagens em que o passageiro vai dentro do veículo, vendo o caminho, e pode avançar quando quiser.
 * O veículo da viagem é temporário: some na chegada ou quando o passageiro desce.
 */
public final class VoyageService {
    private static final String TAG = "verden_trip";
    private static final double CARRIAGE_SPEED = 0.4, BOAT_SPEED = 0.3, HITCH = 3.0;
    private static final double SECTION = 2000, ARRIVAL_STRETCH = 80;

    private static final Map<UUID, Voyage> ACTIVE = new HashMap<>();
    private static final Set<UUID> OWNED = new HashSet<>();

    private VoyageService() { }

    private static final class Voyage {
        Entity rider;
        ServerWorld world;
        VoyagePath path;
        boolean boat;
        String destination;
        double distance;
        int boarding;
        boolean departed, approaching;
        Entity vehicle, horse, driver;
    }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(VoyageService::tick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> end(handler.getPlayer().getUuid(), null));
        ServerLifecycleEvents.SERVER_STOPPING.register(server ->
                new ArrayList<>(ACTIVE.keySet()).forEach(id -> end(id, null)));
        // Sobras de um mundo fechado no meio da viagem.
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity.getCommandTags().contains(TAG) && !OWNED.contains(entity.getUuid()))
                world.getServer().execute(entity::discard);
        });
        UseEntityCallback.EVENT.register((player, world, hand, target, hit) -> {
            if (world.isClient || player.isSneaking() || !(player instanceof ServerPlayerEntity server)
                    || !(target.getCommandTags().contains(TravelStationService.TAG)
                    || target.getCommandTags().contains("verden_npc_caravan_cart")
                    || target.getCommandTags().contains("verden_npc_watercraft"))) return ActionResult.PASS;
            // O condutor do posto não entra na conversa comum de morador, nem o barco é ocupado sem contratar.
            if (ACTIVE.containsKey(server.getUuid())) panel(server);
            else offer(server, target, "");
            return ActionResult.SUCCESS;
        });
    }

    private static WaterRouter.Water water() {
        return (x, z) -> VerdenWorldMod.terrain().sample(x, z).hasWater();
    }

    private static Location origin(Entity rider) {
        Location best = null;
        double bestDistance = 300 * 300;
        for (Location location : VerdenWorldMod.terrain().locations) {
            if (!location.isSettlement()) continue;
            double dx = location.x - rider.getX(), dz = location.z - rider.getZ();
            if (dx * dx + dz * dz < bestDistance) {
                best = location;
                bestDistance = dx * dx + dz * dz;
            }
        }
        return best;
    }

    private static boolean inVerden(Entity rider) {
        return rider.getWorld() instanceof ServerWorld world
                && world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator;
    }

    /** Balcão do condutor: destinos e preços. */
    private static void offer(ServerPlayerEntity player, Entity keeper, String message) {
        Location from = inVerden(player) ? origin(keeper) : null;
        if (from == null) {
            player.sendMessage(Text.literal("O condutor só faz viagens a partir das cidades."), true);
            return;
        }
        NbtList lines = new NbtList();
        boolean creative = player.isCreative();
        for (Location to : VerdenWorldMod.terrain().locations.stream().sorted(java.util.Comparator.comparingDouble(
                (Location l) -> Math.hypot(l.x - from.x, l.z - from.z))).toList()) {
            if (to == from || !to.isSettlement()) continue;
            List<VoyagePath.Point> road = RoadNetworkStructures.roadPath(VerdenWorldMod.terrain(), from.id, to.id);
            if (road != null) lines.add(line("viagem_carro:" + to.id, to.name, new VoyagePath(road).length(),
                    CARRIAGE_SPEED, VoyageFarePolicy.price(new VoyagePath(road).length(), creative), false));
        }
        VoyagePath.Point harbor = WaterRouter.harbor(water(), keeper.getBlockX(), keeper.getBlockZ());
        if (harbor != null) {
            for (Location to : VerdenWorldMod.terrain().locations) {
                if (to == from || !to.isSettlement()) continue;
                List<VoyagePath.Point> sea = seaRoute(harbor, to);
                if (sea != null) lines.add(line("viagem_barco:" + to.id, to.name, new VoyagePath(sea).length(),
                        BOAT_SPEED, VoyageFarePolicy.price(new VoyagePath(sea).length(), creative), true));
            }
            List<VoyagePath.Point> tour = WaterRouter.tour(water(), harbor, 600);
            if (tour != null) lines.add(line("viagem_barco:passeio", "Passeio de ida e volta",
                    new VoyagePath(tour).length(), BOAT_SPEED, creative ? 0 : VoyageFarePolicy.TOUR, true));
        }
        NbtCompound data = screen(player, keeper, false);
        data.putString("title", "Viagens de " + from.name);
        data.putString("message", message.isEmpty() ? "Para onde vamos?" : message);
        data.putBoolean("water", keeper instanceof SailingVesselEntity
                || keeper.getVehicle() instanceof SailingVesselEntity);
        data.put("lines", lines);
        ServerPlayNetworking.send(player, new VerdenJournalPayload(data));
    }

    private static NbtCompound line(String id, String name, double length, double speed, int price, boolean water) {
        NbtCompound e = new NbtCompound();
        e.putString("id", id);
        e.putString("name", name);
        e.putString("time", VoyageUi.duration(Math.round(length / speed / 20)));
        e.putInt("price", price);
        e.putBoolean("water", water);
        return e;
    }

    private static NbtCompound screen(ServerPlayerEntity player, Entity keeper, boolean trip) {
        NbtCompound data = new NbtCompound();
        data.putString("screen", "viagem");
        data.putUuid("keeper", keeper.getUuid());
        data.putBoolean("trip", trip);
        data.putInt("money", FastTravelService.money(player));
        return data;
    }

    /** Chão seco mais próximo do porto de destino, onde o passageiro desce. */
    private static net.minecraft.util.math.Vec3d landing(ServerWorld world, Location to) {
        VoyagePath.Point berth = WaterRouter.harbor(water(), to.x, to.z);
        int x = berth == null ? to.x : (int) berth.x(), z = berth == null ? to.z : (int) berth.z();
        search:
        for (int r = 4; r <= 160; r += 4)
            for (int k = 0; k < 16; k++) {
                int px = x + (int) Math.round(r * Math.cos(k * Math.PI / 8));
                int pz = z + (int) Math.round(r * Math.sin(k * Math.PI / 8));
                if (!water().at(px, pz)) {
                    x = px;
                    z = pz;
                    break search;
                }
            }
        world.getChunk(x >> 4, z >> 4);
        return new net.minecraft.util.math.Vec3d(x + 0.5,
                world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z + 0.5);
    }

    private static void panel(ServerPlayerEntity player) {
        if (ShipVoyageService.active(player.getUuid())) {
            ServerPlayNetworking.send(player, new VerdenJournalPayload(screen(player, player, true)));
            return;
        }
        Voyage voyage = ACTIVE.get(player.getUuid());
        if (voyage == null) {
            player.sendMessage(Text.literal("Procure um condutor na saída de uma cidade para viajar."), true);
            return;
        }
        progress(voyage);
        ServerPlayNetworking.send(player, new VerdenJournalPayload(screen(player, voyage.vehicle, true)));
    }

    /** Atualiza a barra do rodapé do passageiro. */
    private static void progress(Voyage voyage) {
        double speed = voyage.boat ? BOAT_SPEED : CARRIAGE_SPEED;
        hud(voyage.rider, new VerdenVoyageHudPayload(voyage.destination,
                (float) (voyage.distance / Math.max(1, voyage.path.length())),
                (int) Math.round((voyage.path.length() - voyage.distance) / speed / 20), voyage.boat));
    }

    private static void hud(Entity rider, VerdenVoyageHudPayload payload) {
        if (rider instanceof ServerPlayerEntity player
                && ServerPlayNetworking.canSend(player, VerdenVoyageHudPayload.ID))
            ServerPlayNetworking.send(player, payload);
    }

    /** Botões das telas de viagem: "loja:viagem_...:condutor:argumento". */
    static void handle(ServerPlayerEntity player, String request) {
        String[] parts = request.split(":", 4);
        if (parts.length < 4) return;
        String operation = parts[1], argument = parts[3];
        if (operation.equals("viagem_abrir")) {
            panel(player);
            return;
        }
        if (operation.equals("viagem_painel") && ShipVoyageService.active(player.getUuid())) {
            switch (argument) {
                case "avancar" -> ShipVoyageService.advance(player.getUuid(), false);
                case "chegar" -> ShipVoyageService.arrive(player.getUuid());
                case "descer" -> ShipVoyageService.turnBack(player.getUuid());
                default -> { }
            }
            return;
        }
        if (operation.equals("viagem_painel")) {
            switch (argument) {
                case "avancar" -> advance(player.getUuid(), false);
                case "chegar" -> advance(player.getUuid(), true);
                case "descer" -> end(player.getUuid(), "Você desceu no caminho.");
                default -> { }
            }
            return;
        }
        Entity keeper;
        try {
            keeper = player.getServerWorld().getEntity(UUID.fromString(parts[2]));
        } catch (IllegalArgumentException invalid) {
            return;
        }
        // O condutor precisa estar ao alcance: o pedido do cliente não basta.
        if (keeper == null || keeper.squaredDistanceTo(player) > 100 || !inVerden(player)) return;
        hire(player, keeper, operation.equals("viagem_barco"), argument);
    }

    private static void hire(ServerPlayerEntity player, Entity keeper, boolean boat, String destination) {
        Location from = origin(keeper);
        if (from == null) return;
        List<VoyagePath.Point> points = null;
        Location to = VerdenWorldMod.terrain().byId.get(destination);
        String name = to == null ? "o passeio" : to.name;
        if (boat) {
            VoyagePath.Point harbor = WaterRouter.harbor(water(), keeper.getBlockX(), keeper.getBlockZ());
            if (harbor != null) points = destination.equals("passeio") ? WaterRouter.tour(water(), harbor, 600)
                    : to == null ? null : seaRoute(harbor, to);
        } else if (to != null) {
            points = RoadNetworkStructures.roadPath(VerdenWorldMod.terrain(), from.id, to.id);
        }
        if (points == null) {
            offer(player, keeper, "Essa linha não sai daqui.");
            return;
        }
        VoyagePath path = new VoyagePath(points);
        int price = to == null ? (player.isCreative() ? 0 : VoyageFarePolicy.TOUR)
                : VoyageFarePolicy.price(path.length(), player.isCreative());
        if (FastTravelService.money(player) < price) {
            offer(player, keeper, "Faltam moedas: essa viagem custa " + price + " Mønters.");
            return;
        }
        // Viagem de porto a porto é feita a bordo do navio; o passeio segue no barco, pelo mapa.
        boolean aboard = boat && to != null
                ? ShipVoyageService.sail(player, path.at(0), path.at(path.length()),
                        landing(player.getServerWorld(), to), name,
                        (int) Math.max(2400, Math.min(6000, path.length() / BOAT_SPEED)))
                : start(player.getServerWorld(), player, path, boat, name);
        // Só cobra depois que a viagem começou.
        if (!aboard) {
            player.sendMessage(Text.literal("O condutor não conseguiu partir. Nada foi cobrado."), false);
            return;
        }
        if (price > 0) FastTravelService.pay(player, price);
    }

    private static List<VoyagePath.Point> seaRoute(VoyagePath.Point harbor, Location to) {
        if (Math.hypot(to.x - harbor.x(), to.z - harbor.z()) > 4000) return null;
        VoyagePath.Point berth = WaterRouter.harbor(water(), to.x, to.z);
        if (berth == null) return null;
        List<VoyagePath.Point> route = WaterRouter.route(water(), harbor, berth);
        return route == null || route.size() < 8 ? null : route;
    }

    /** Começa uma viagem com qualquer passageiro; o ponto de partida é o início do trajeto. */
    public static boolean start(ServerWorld world, Entity rider, VoyagePath path, boolean boat, String destination) {
        end(rider.getUuid(), null);
        rider.stopRiding();
        Voyage voyage = new Voyage();
        voyage.rider = rider;
        voyage.world = world;
        voyage.path = path;
        voyage.boat = boat;
        voyage.destination = destination;
        ACTIVE.put(rider.getUuid(), voyage);
        if (!spawn(voyage)) {
            end(rider.getUuid(), null);
            return false;
        }
        progress(voyage);
        return true;
    }

    private static boolean spawn(Voyage voyage) {
        ServerWorld world = voyage.world;
        VoyagePath.Pose pose = voyage.path.at(voyage.distance);
        world.getChunk((int) Math.floor(pose.x()) >> 4, (int) Math.floor(pose.z()) >> 4);
        double y = height(voyage, pose.x(), pose.z());
        voyage.rider.requestTeleport(pose.x(), y + 1.0, pose.z());
        voyage.vehicle = (voyage.boat ? VerdenWorldMod.SAILING_BOAT_ENTITY
                : VerdenWorldMod.PASSENGER_CARRIAGE_ENTITY).create(world);
        if (voyage.vehicle == null) return false;
        if (voyage.vehicle instanceof SailingVesselEntity vessel) vessel.setOnVoyage();
        if (voyage.vehicle instanceof LandVehicleEntity land) land.setOnVoyage();
        voyage.vehicle.refreshPositionAndAngles(pose.x(), y, pose.z(), pose.yaw(), 0);
        if (!add(world, voyage.vehicle)) return false;

        String occupation = voyage.boat ? "Marinheiro" : "Cocheiro";
        VerdenResidentEntity driver = VerdenWorldMod.RESIDENT.create(world);
        var entry = ResidentPopulationCatalog.entries().stream()
                .filter(e -> e.profile().occupation().equals(occupation)).findFirst().orElse(null);
        if (driver != null && entry != null) {
            driver.assignProfile(ResidentProfile.byId(entry.profile().id()));
            driver.refreshPositionAndAngles(pose.x(), y, pose.z(), pose.yaw(), 0);
            if (add(world, driver)) voyage.driver = driver;
        }
        if (!voyage.boat) {
            HorseEntity horse = EntityType.HORSE.create(world);
            if (horse == null) return false;
            VoyagePath.Pose ahead = voyage.path.at(voyage.distance + HITCH);
            horse.refreshPositionAndAngles(ahead.x(), y, ahead.z(), ahead.yaw(), 0);
            horse.setTame(true);
            horse.setAiDisabled(true);
            if (!add(world, horse)) return false;
            voyage.horse = horse;
            ((ChestBoatEntity) voyage.vehicle).attachLeash(horse, true);
        }
        if (voyage.driver != null) voyage.driver.startRiding(voyage.boat ? voyage.vehicle : voyage.horse, true);
        voyage.boarding = 10;
        return true;
    }

    private static boolean add(ServerWorld world, Entity entity) {
        entity.addCommandTag(TAG);
        entity.setInvulnerable(true);
        OWNED.add(entity.getUuid());
        return world.spawnEntity(entity);
    }

    private static double height(Voyage voyage, double x, double z) {
        int bx = (int) Math.floor(x), bz = (int) Math.floor(z);
        return voyage.boat ? voyage.world.getTopY(Heightmap.Type.MOTION_BLOCKING, bx, bz) - 0.75
                : voyage.world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, bx, bz);
    }

    private static void tick(ServerWorld world) {
        for (Voyage voyage : new ArrayList<>(ACTIVE.values())) {
            if (voyage.world != world) continue;
            UUID id = voyage.rider.getUuid();
            if (voyage.rider.isRemoved() || voyage.rider.getWorld() != world || voyage.vehicle.isRemoved()) {
                end(id, null);
                continue;
            }
            if (voyage.boarding > 0) {
                if (--voyage.boarding > 0) continue;
                if (!board(voyage)) end(id, "Não foi possível embarcar.");
                else if (!voyage.departed) {
                    voyage.departed = true;
                    scene(voyage, false);
                }
                continue;
            }
            if (voyage.rider.getVehicle() != voyage.vehicle) {
                end(id, "Você desceu no caminho.");
                continue;
            }
            double next = Math.min(voyage.path.length(),
                    voyage.distance + (voyage.boat ? BOAT_SPEED : CARRIAGE_SPEED));
            VoyagePath.Pose pose = voyage.path.at(next);
            // Espera o terreno à frente carregar em vez de seguir no vazio.
            if (world.getChunkManager().getWorldChunk((int) Math.floor(pose.x()) >> 4,
                    (int) Math.floor(pose.z()) >> 4, false) == null) continue;
            voyage.distance = next;
            if (world.getTime() % 20 == 0) progress(voyage);
            move(voyage, voyage.vehicle, pose);
            if (voyage.horse != null) move(voyage, voyage.horse, voyage.path.at(next + HITCH));
            // A chegada é filmada antes do fim, para ver o veículo se aproximando.
            if (!voyage.approaching && voyage.path.length() - next <= 48) {
                voyage.approaching = true;
                scene(voyage, true);
            }
            if (next >= voyage.path.length()) {
                end(id, "Você chegou: " + voyage.destination + ".");
            }
        }
    }

    /** O veículo herda do barco o hábito de recolher quem encosta: o assento é do passageiro. */
    private static boolean board(Voyage voyage) {
        for (Entity other : new ArrayList<>(voyage.vehicle.getPassengerList()))
            if (other != voyage.rider && other != voyage.driver) other.stopRiding();
        return voyage.rider.getVehicle() == voyage.vehicle || voyage.rider.startRiding(voyage.vehicle, true);
    }

    private static void scene(Voyage voyage, boolean arrival) {
        if (voyage.rider instanceof ServerPlayerEntity player
                && ServerPlayNetworking.canSend(player, VerdenVoyagePayload.ID)) {
            ServerPlayNetworking.send(player, new VerdenVoyagePayload(voyage.destination, arrival,
                    voyage.path.at(voyage.distance).yaw(), -1));
        }
    }

    private static void move(Voyage voyage, Entity entity, VoyagePath.Pose pose) {
        double target = height(voyage, pose.x(), pose.z());
        double y = Math.abs(target - entity.getY()) > 3 ? target : entity.getY() + (target - entity.getY()) * 0.35;
        entity.setVelocity(net.minecraft.util.math.Vec3d.ZERO);
        entity.setPosition(pose.x(), y, pose.z());
        entity.setYaw(pose.yaw());
        entity.setBodyYaw(pose.yaw());
        entity.setHeadYaw(pose.yaw());
    }

    /** Salta um trecho, ou direto para pouco antes do destino. */
    public static boolean advance(UUID riderId, boolean toArrival) {
        Voyage voyage = ACTIVE.get(riderId);
        if (voyage == null) return false;
        double end = Math.max(0, voyage.path.length() - ARRIVAL_STRETCH);
        double next = toArrival ? end : Math.min(end, voyage.distance + SECTION);
        if (next <= voyage.distance) return false;
        voyage.boarding = 10;
        voyage.rider.stopRiding();
        discard(voyage);
        voyage.distance = next;
        if (!spawn(voyage)) {
            end(riderId, "A viagem foi interrompida.");
            return false;
        }
        progress(voyage);
        say(voyage.rider, Text.literal("Faltam " + Math.round(voyage.path.length() - next) + " blocos."));
        return true;
    }

    public static boolean end(UUID riderId, String message) {
        Voyage voyage = ACTIVE.remove(riderId);
        if (voyage == null) return false;
        if (voyage.rider.getVehicle() == voyage.vehicle) voyage.rider.stopRiding();
        discard(voyage);
        hud(voyage.rider, new VerdenVoyageHudPayload("", -1, 0, false));
        if (message != null) say(voyage.rider, Text.literal(message));
        return true;
    }

    private static void discard(Voyage voyage) {
        // O que o passageiro guardou no bagageiro volta para ele.
        if (voyage.vehicle instanceof ChestBoatEntity chest) {
            for (int slot = 0; slot < chest.size(); slot++) {
                ItemStack stack = chest.removeStack(slot);
                if (!stack.isEmpty()) voyage.rider.dropStack(stack);
            }
        }
        for (Entity entity : new Entity[]{voyage.driver, voyage.horse, voyage.vehicle}) {
            if (entity == null) continue;
            OWNED.remove(entity.getUuid());
            entity.removeAllPassengers();
            if (entity instanceof ChestBoatEntity boat) boat.detachLeash(true, false);
            entity.discard();
        }
        voyage.driver = null;
        voyage.horse = null;
    }

    private static void say(Entity rider, Text text) {
        if (rider instanceof ServerPlayerEntity player) player.sendMessage(text, false);
    }
}
