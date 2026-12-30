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
import io.github.lukvi.verdenworld.network.VerdenVoyagePayload;
import io.github.lukvi.verdenworld.world.RoadNetworkStructures;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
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
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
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
        boolean departed;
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
                    || !(target.getCommandTags().contains("verden_npc_caravan_cart")
                    || target.getCommandTags().contains("verden_npc_watercraft"))) return ActionResult.PASS;
            menu(server);
            return ActionResult.SUCCESS;
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> dispatcher.register(
                CommandManager.literal("viagem")
                        .executes(context -> menu(context.getSource().getPlayerOrThrow()))
                        .then(CommandManager.literal("avancar")
                                .executes(context -> advance(context.getSource().getPlayerOrThrow().getUuid(), false) ? 1 : 0))
                        .then(CommandManager.literal("chegar")
                                .executes(context -> advance(context.getSource().getPlayerOrThrow().getUuid(), true) ? 1 : 0))
                        .then(CommandManager.literal("descer")
                                .executes(context -> end(context.getSource().getPlayerOrThrow().getUuid(),
                                        "Você desceu no caminho.") ? 1 : 0))
                        .then(CommandManager.literal("carruagem").then(CommandManager.argument("destino",
                                com.mojang.brigadier.arguments.StringArgumentType.word()).executes(context ->
                                choose(context.getSource().getPlayerOrThrow(), false,
                                        com.mojang.brigadier.arguments.StringArgumentType.getString(context, "destino")))))
                        .then(CommandManager.literal("barco").then(CommandManager.argument("destino",
                                com.mojang.brigadier.arguments.StringArgumentType.word()).executes(context ->
                                choose(context.getSource().getPlayerOrThrow(), true,
                                        com.mojang.brigadier.arguments.StringArgumentType.getString(context, "destino")))))));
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

    private static MutableText button(String label, String command) {
        return Text.literal("[" + label + "]").styled(style -> style.withColor(Formatting.GOLD)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command)));
    }

    private static int menu(ServerPlayerEntity player) {
        Location from = inVerden(player) ? origin(player) : null;
        if (from == null) {
            player.sendMessage(Text.literal("As viagens partem de perto de uma cidade de Verden."), false);
            return 0;
        }
        MutableText road = Text.literal("Carruagem: ");
        MutableText sea = Text.literal("Barco: ");
        boolean anyRoad = false, anyBoat = false;
        VoyagePath.Point harbor = WaterRouter.harbor(water(), player.getBlockX(), player.getBlockZ());
        for (Location to : VerdenWorldMod.terrain().locations) {
            if (to == from || !to.isSettlement()) continue;
            List<VoyagePath.Point> points = RoadNetworkStructures.roadPath(VerdenWorldMod.terrain(), from.id, to.id);
            if (points != null) {
                long minutes = Math.max(1, Math.round(new VoyagePath(points).length() / CARRIAGE_SPEED / 1200));
                road.append(button(to.name + " ~" + minutes + " min", "/viagem carruagem " + to.id)).append(" ");
                anyRoad = true;
            }
            if (harbor != null && seaRoute(harbor, to) != null) {
                sea.append(button(to.name, "/viagem barco " + to.id)).append(" ");
                anyBoat = true;
            }
        }
        if (harbor != null && WaterRouter.tour(water(), harbor, 600) != null) {
            sea.append(button("Passeio de ida e volta", "/viagem barco passeio"));
            anyBoat = true;
        }
        player.sendMessage(Text.literal("Viagens a partir de " + from.name + ":"), false);
        if (anyRoad) player.sendMessage(road, false);
        if (anyBoat) player.sendMessage(sea, false);
        if (!anyRoad && !anyBoat) player.sendMessage(Text.literal("Nenhuma linha sai daqui ainda."), false);
        return 1;
    }

    private static List<VoyagePath.Point> seaRoute(VoyagePath.Point harbor, Location to) {
        if (Math.hypot(to.x - harbor.x(), to.z - harbor.z()) > 4000) return null;
        VoyagePath.Point berth = WaterRouter.harbor(water(), to.x, to.z);
        if (berth == null) return null;
        List<VoyagePath.Point> route = WaterRouter.route(water(), harbor, berth);
        return route == null || route.size() < 8 ? null : route;
    }

    private static int choose(ServerPlayerEntity player, boolean boat, String destination) {
        Location from = inVerden(player) ? origin(player) : null;
        if (from == null) return menu(player);
        List<VoyagePath.Point> points = null;
        Location to = VerdenWorldMod.terrain().byId.get(destination);
        String name = to == null ? "o passeio" : to.name;
        if (boat) {
            VoyagePath.Point harbor = WaterRouter.harbor(water(), player.getBlockX(), player.getBlockZ());
            if (harbor != null) points = destination.equals("passeio") ? WaterRouter.tour(water(), harbor, 600)
                    : to == null ? null : seaRoute(harbor, to);
        } else if (to != null) {
            points = RoadNetworkStructures.roadPath(VerdenWorldMod.terrain(), from.id, to.id);
        }
        if (points == null || !start(player.getServerWorld(), player, new VoyagePath(points), boat, name)) {
            player.sendMessage(Text.literal("Essa viagem não está disponível daqui."), false);
            return 0;
        }
        return 1;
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
        say(rider, Text.literal("Partindo para " + destination + ". Agache para descer. ")
                .append(button("Avançar trecho", "/viagem avancar")).append(" ")
                .append(button("Ir até a chegada", "/viagem chegar")));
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
            move(voyage, voyage.vehicle, pose);
            if (voyage.horse != null) move(voyage, voyage.horse, voyage.path.at(next + HITCH));
            if (next >= voyage.path.length()) {
                scene(voyage, true);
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
                    voyage.path.at(voyage.distance).yaw()));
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
        say(voyage.rider, Text.literal("Faltam " + Math.round(voyage.path.length() - next) + " blocos."));
        return true;
    }

    public static boolean end(UUID riderId, String message) {
        Voyage voyage = ACTIVE.remove(riderId);
        if (voyage == null) return false;
        if (voyage.rider.getVehicle() == voyage.vehicle) voyage.rider.stopRiding();
        discard(voyage);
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
