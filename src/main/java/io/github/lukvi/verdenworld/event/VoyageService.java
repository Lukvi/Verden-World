package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.BalloonFlight;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.TravelPassportPolicy;
import io.github.lukvi.verdenworld.core.VoyageEncounterPolicy;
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
    private static final double BALLOON_SPEED = 0.55, CARRIAGE_SPEED = 0.4, BOAT_SPEED = 0.3, HITCH = 3.0;
    private static final double SECTION = 2000, ARRIVAL_STRETCH = 80;

    private static final Map<UUID, Voyage> ACTIVE = new HashMap<>();
    private static final Set<UUID> OWNED = new HashSet<>();

    private VoyageService() { }

    private static final class Voyage {
        Entity rider;
        ServerWorld world;
        VoyagePath path;
        boolean boat, air;
        String destination;
        double distance;
        int boarding;
        boolean departed, approaching, camping, halfway;
        final List<VerdenResidentEntity> company = new ArrayList<>();
        VerdenResidentEntity fellow;
        net.minecraft.util.math.BlockPos fire;
        String lastPlace = "";
        int age;
        double startGround, endGround;
        VoyageEncounterPolicy.Encounter encounter;
        int waiting, nextEncounter = VoyageEncounterPolicy.FIRST, gallop;
        boolean fighting;
        final List<Entity> bandits = new ArrayList<>();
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
        if (keeper.getCommandTags().contains(TravelStationService.SKY)) {
            for (Location to : VerdenWorldMod.terrain().locations.stream().sorted(java.util.Comparator
                    .comparingDouble((Location l) -> Math.hypot(l.x - from.x, l.z - from.z))).toList()) {
                if (to == from || !to.isSettlement()) continue;
                var flight = flight(keeper, to.id);
                if (flight != null) lines.add(line("viagem_balao:" + to.id, to.name, flight.length(),
                        BALLOON_SPEED, skyPrice(flight, creative), false));
            }
            lines.add(0, line("viagem_balao:passeio", "Passeio panorâmico", flight(keeper, "passeio").length(),
                    BALLOON_SPEED, creative ? 0 : VoyageFarePolicy.SKY_FEE, false));
            NbtCompound data = screen(player, keeper, false);
            data.putString("title", "Balão de " + from.name);
            data.putString("message", message.isEmpty() ? "Para onde voamos? Carimbos: "
                    + TravelPassport.stamps(player) : message);
            stars(player, lines);
            data.put("lines", lines);
            ServerPlayNetworking.send(player, new VerdenJournalPayload(data));
            return;
        }
        for (Location to : VerdenWorldMod.terrain().locations.stream().sorted(java.util.Comparator.comparingDouble(
                (Location l) -> Math.hypot(l.x - from.x, l.z - from.z))).toList()) {
            if (to == from || !to.isSettlement()) continue;
            List<VoyagePath.Point> road = RoadNetworkStructures.roadPath(VerdenWorldMod.terrain(), from.id, to.id);
            if (road != null) lines.add(line("viagem_carro:" + to.id, to.name, new VoyagePath(road).length(),
                    CARRIAGE_SPEED, TravelPassportPolicy.price(VoyageFarePolicy.price(new VoyagePath(road).length(), creative),
                            TravelPassport.stamps(player)), false));
        }
        VoyagePath.Point harbor = WaterRouter.harbor(water(), keeper.getBlockX(), keeper.getBlockZ());
        if (harbor != null) {
            for (Location to : VerdenWorldMod.terrain().locations) {
                if (to == from || !to.isSettlement()) continue;
                List<VoyagePath.Point> sea = seaRoute(harbor, to);
                if (sea != null) lines.add(line("viagem_barco:" + to.id, to.name, new VoyagePath(sea).length(),
                        BOAT_SPEED, TravelPassportPolicy.price(VoyageFarePolicy.price(new VoyagePath(sea).length(), creative),
                                TravelPassport.stamps(player)), true));
            }
            List<VoyagePath.Point> tour = WaterRouter.tour(water(), harbor, 600);
            if (tour != null) lines.add(line("viagem_barco:passeio", "Passeio de ida e volta",
                    new VoyagePath(tour).length(), BOAT_SPEED, creative ? 0 : VoyageFarePolicy.TOUR, true));
        }
        NbtCompound data = screen(player, keeper, false);
        data.putString("title", "Viagens de " + from.name);
        data.putString("message", message.isEmpty() ? "Para onde vamos? " + TravelPassportPolicy.title(
                TravelPassport.stamps(player)) + " · carimbos: " + TravelPassport.stamps(player) : message);
        data.putBoolean("water", keeper instanceof SailingVesselEntity
                || keeper.getVehicle() instanceof SailingVesselEntity);
        stars(player, lines);
            data.put("lines", lines);
        ServerPlayNetworking.send(player, new VerdenJournalPayload(data));
    }

    /** Marca com uma estrela as cidades que o passageiro já carimbou. */
    private static void stars(ServerPlayerEntity player, NbtList lines) {
        for (int i = 0; i < lines.size(); i++) {
            NbtCompound e = lines.getCompound(i);
            String id = e.getString("id");
            if (TravelPassport.has(player, id.substring(id.indexOf(':') + 1)))
                e.putString("name", "★ " + e.getString("name"));
        }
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
        if (voyage.encounter != null) {
            ask(voyage);
            return;
        }
        NbtCompound data = screen(player, voyage.vehicle, true);
        data.putBoolean("camping", voyage.camping);
        NbtList people = new NbtList();
        for (VerdenResidentEntity person : people(voyage)) {
            NbtCompound e = new NbtCompound();
            e.putString("id", "viagem_falar:" + person.getUuid());
            e.putString("name", person.getDisplayName().getString());
            people.add(e);
        }
        data.put("lines", people);
        ServerPlayNetworking.send(player, new VerdenJournalPayload(data));
    }

    /** Atualiza a barra do rodapé do passageiro. */
    private static void progress(Voyage voyage) {
        double speed = voyage.air ? BALLOON_SPEED : voyage.boat ? BOAT_SPEED : CARRIAGE_SPEED;
        hud(voyage.rider, new VerdenVoyageHudPayload(voyage.destination,
                (float) (voyage.distance / Math.max(1, voyage.path.length())),
                (int) Math.round((voyage.path.length() - voyage.distance) / speed / 20), voyage.boat, voyage.air));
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
        if (operation.equals("viagem_evento")) {
            choose(player.getUuid(), argument);
            return;
        }
        if (operation.equals("viagem_falar")) {
            Voyage voyage = ACTIVE.get(player.getUuid());
            if (voyage == null) return;
            people(voyage).stream().filter(r -> r.getUuid().toString().equals(argument)).findFirst()
                    .ifPresent(r -> r.interactMob(player, net.minecraft.util.Hand.MAIN_HAND));
            return;
        }
        if (operation.equals("viagem_painel")) {
            switch (argument) {
                case "acampar" -> stop(player.getUuid());
                case "seguir" -> resume(player.getUuid());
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
        if (operation.equals("viagem_balao")) {
            if (keeper.getCommandTags().contains(TravelStationService.SKY)) soar(player, keeper, argument);
            return;
        }
        hire(player, keeper, operation.equals("viagem_barco"), argument);
    }

    private static void soar(ServerPlayerEntity player, Entity keeper, String destination) {
        VoyagePath path = flight(keeper, destination);
        if (path == null || origin(keeper) == null) return;
        boolean tour = destination.equals("passeio");
        int price = tour ? (player.isCreative() ? 0 : VoyageFarePolicy.SKY_FEE) : skyPrice(path, player.isCreative());
        if (FastTravelService.money(player) < price) {
            offer(player, keeper, "Faltam moedas: esse voo custa " + price + " Mønters.");
            return;
        }
        String name = tour ? "o passeio" : VerdenWorldMod.terrain().byId.get(destination).name;
        if (!fly(player.getServerWorld(), player, path, name)) {
            player.sendMessage(Text.literal("O balão não conseguiu subir. Nada foi cobrado."), false);
            return;
        }
        if (price > 0) FastTravelService.pay(player, price);
        if (player.addCommandTag("verden_luneta")) {
            player.getInventory().offerOrDrop(new ItemStack(net.minecraft.item.Items.SPYGLASS));
            say(player, Text.literal("Balonista: Primeira vez lá em cima? Leve a luneta, é sua."));
        }
    }

    private static int skyPrice(VoyagePath path, boolean creative) {
        return creative ? 0 : VoyageFarePolicy.price(path.length(), false) + VoyageFarePolicy.SKY_FEE;
    }

    /** Rota aérea: linha reta até a estação do destino, ou uma volta em torno do posto. */
    private static VoyagePath flight(Entity keeper, String destination) {
        VoyagePath.Point here = new VoyagePath.Point(keeper.getX(), keeper.getZ());
        if (destination.equals("passeio")) {
            List<VoyagePath.Point> loop = new ArrayList<>();
            for (int i = 0; i <= 32; i++) {
                double a = Math.PI * 2 * i / 32;
                loop.add(new VoyagePath.Point(here.x() + 220 * (1 - Math.cos(a)), here.z() + 220 * Math.sin(a)));
            }
            return new VoyagePath(loop);
        }
        Location to = VerdenWorldMod.terrain().byId.get(destination);
        if (to == null) return null;
        return io.github.lukvi.verdenworld.world.StationSpots.carriage(VerdenWorldMod.terrain(), to)
                .map(there -> new VoyagePath(List.of(here, there))).orElse(null);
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
                : TravelPassportPolicy.price(VoyageFarePolicy.price(path.length(), player.isCreative()),
                        TravelPassport.stamps(player));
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
        return start(world, rider, path, boat, false, destination);
    }

    /** Voo de balão: o mesmo serviço, com a altura dada pelo perfil de voo. */
    public static boolean fly(ServerWorld world, Entity rider, VoyagePath path, String destination) {
        return start(world, rider, path, false, true, destination);
    }

    private static boolean start(ServerWorld world, Entity rider, VoyagePath path, boolean boat, boolean air,
                                 String destination) {
        end(rider.getUuid(), null);
        // A party que está por perto viaja junto na carruagem (três lugares além do seu).
        List<VerdenResidentEntity> party = boat ? List.of() : world.getEntitiesByClass(VerdenResidentEntity.class,
                rider.getBoundingBox().expand(32), r -> rider.getUuid().equals(PartyService.leader(r)));
        rider.stopRiding();
        Voyage voyage = new Voyage();
        party.stream().limit(3).forEach(voyage.company::add);
        voyage.rider = rider;
        voyage.world = world;
        voyage.path = path;
        voyage.boat = boat;
        voyage.air = air;
        if (air) {
            voyage.startGround = groundAt(world, path.at(0));
            voyage.endGround = groundAt(world, path.at(path.length()));
        }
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
        double y = voyage.air ? BalloonFlight.height(voyage.distance, voyage.path.length(),
                voyage.startGround, voyage.endGround) : height(voyage, pose.x(), pose.z());
        voyage.rider.requestTeleport(pose.x(), y + 1.0, pose.z());
        voyage.vehicle = (voyage.air ? VerdenWorldMod.BALLOON_ENTITY : voyage.boat
                ? VerdenWorldMod.SAILING_BOAT_ENTITY : VerdenWorldMod.PASSENGER_CARRIAGE_ENTITY).create(world);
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
        if (!voyage.boat && !voyage.air) {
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
        if (voyage.driver != null) voyage.driver.startRiding(voyage.horse == null ? voyage.vehicle : voyage.horse, true);
        for (VerdenResidentEntity friend : voyage.company) {
            friend.stopRiding();
            friend.refreshPositionAndAngles(pose.x(), y + 1, pose.z(), pose.yaw(), 0);
        }
        if (!voyage.boat && !voyage.air && voyage.company.size() < 3) fellow(voyage, pose, y);
        // No ar, o instante antes de sentar não pode virar queda.
        if (voyage.air) slowFall(voyage.rider, 100);
        voyage.boarding = 10;
        return true;
    }

    private static boolean add(ServerWorld world, Entity entity) {
        entity.addCommandTag(TAG);
        entity.setInvulnerable(true);
        OWNED.add(entity.getUuid());
        return world.spawnEntity(entity);
    }

    private static double groundAt(ServerWorld world, VoyagePath.Pose pose) {
        int x = (int) Math.floor(pose.x()), z = (int) Math.floor(pose.z());
        world.getChunk(x >> 4, z >> 4);
        return world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    private static void slowFall(Entity entity, int ticks) {
        if (entity instanceof net.minecraft.entity.LivingEntity living)
            living.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(
                    net.minecraft.entity.effect.StatusEffects.SLOW_FALLING, ticks));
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
            if (voyage.camping) {
                camp(voyage);
                continue;
            }
            if (voyage.fighting) {
                fight(voyage);
                continue;
            }
            if (voyage.rider.getVehicle() != voyage.vehicle) {
                end(id, "Você desceu no caminho.");
                continue;
            }
            if (voyage.encounter != null) {
                // Sem resposta em um minuto, o cocheiro segue.
                if (++voyage.waiting > 1200) choose(id, "seguir");
                continue;
            }
            // Só há imprevisto longe da partida e da chegada.
            if (!voyage.boat && !voyage.air && voyage.age >= voyage.nextEncounter && voyage.path.length() - voyage.distance > 200) {
                trigger(id, VoyageEncounterPolicy.pick(world.getRandom().nextInt(10),
                        world.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL,
                        voyage.vehicle.getPassengerList().size() >= 4).kind());
                continue;
            }
            double speed = voyage.air ? BALLOON_SPEED : voyage.boat ? BOAT_SPEED : CARRIAGE_SPEED;
            if (voyage.gallop > 0) {
                voyage.gallop--;
                speed *= 2;
            }
            double next = Math.min(voyage.path.length(), voyage.distance + speed);
            VoyagePath.Pose pose = voyage.path.at(next);
            // Espera o terreno à frente carregar em vez de seguir no vazio.
            if (world.getChunkManager().getWorldChunk((int) Math.floor(pose.x()) >> 4,
                    (int) Math.floor(pose.z()) >> 4, false) == null) continue;
            voyage.distance = next;
            if (voyage.air) sky(voyage);
            else if (!voyage.boat) atmosphere(voyage);
            if (world.getTime() % 20 == 0) progress(voyage);
            move(voyage, voyage.vehicle, pose);
            if (voyage.horse != null) move(voyage, voyage.horse, voyage.path.at(next + HITCH));
            // A chegada é filmada antes do fim, para ver o veículo se aproximando.
            if (!voyage.approaching && voyage.path.length() - next <= 48) {
                voyage.approaching = true;
                scene(voyage, true);
            }
            if (next >= voyage.path.length()) {
                TravelPassport.arrived(voyage.rider, voyage.destination);
                end(id, "Você chegou: " + voyage.destination + ".");
            }
        }
    }

    /** O veículo herda do barco o hábito de recolher quem encosta: o assento é do passageiro. */
    private static boolean board(Voyage voyage) {
        for (Entity other : new ArrayList<>(voyage.vehicle.getPassengerList()))
            if (other != voyage.rider && other != voyage.driver && other != voyage.fellow
                    && !voyage.company.contains(other)) other.stopRiding();
        boolean aboard = voyage.rider.getVehicle() == voyage.vehicle
                || voyage.rider.startRiding(voyage.vehicle, true);
        if (aboard) {
            voyage.company.forEach(friend -> friend.startRiding(voyage.vehicle, true));
            if (voyage.fellow != null) voyage.fellow.startRiding(voyage.vehicle, true);
        }
        return aboard;
    }

    private static void scene(Voyage voyage, boolean arrival) {
        if (voyage.rider instanceof ServerPlayerEntity player
                && ServerPlayNetworking.canSend(player, VerdenVoyagePayload.ID)) {
            ServerPlayNetworking.send(player, new VerdenVoyagePayload(voyage.destination, arrival,
                    voyage.path.at(voyage.distance).yaw(), -1));
        }
    }

    private static void move(Voyage voyage, Entity entity, VoyagePath.Pose pose) {
        double target = voyage.air ? BalloonFlight.height(voyage.distance, voyage.path.length(),
                voyage.startGround, voyage.endGround) : height(voyage, pose.x(), pose.z());
        double y = voyage.air ? target : Math.abs(target - entity.getY()) > 3 ? target : entity.getY() + (target - entity.getY()) * 0.35;
        entity.setVelocity(net.minecraft.util.math.Vec3d.ZERO);
        entity.setPosition(pose.x(), y, pose.z());
        entity.setYaw(pose.yaw());
        entity.setBodyYaw(pose.yaw());
        entity.setHeadYaw(pose.yaw());
    }

    private static List<VerdenResidentEntity> people(Voyage voyage) {
        List<VerdenResidentEntity> all = new ArrayList<>(voyage.company);
        if (voyage.fellow != null) all.add(voyage.fellow);
        if (voyage.driver instanceof VerdenResidentEntity driver) all.add(driver);
        return all;
    }

    /** Um companheiro de estrada: às vezes é o músico. */
    private static void fellow(Voyage voyage, VoyagePath.Pose pose, double y) {
        var pool = ResidentPopulationCatalog.entries().stream().filter(e -> io.github.lukvi.verdenworld.core
                .TransportCatalog.forOccupation(e.profile().occupation()) == null).toList();
        VerdenResidentEntity person = VerdenWorldMod.RESIDENT.create(voyage.world);
        if (person == null || pool.isEmpty()) return;
        person.assignProfile(ResidentProfile.byId(
                pool.get(voyage.world.getRandom().nextInt(pool.size())).profile().id()));
        person.refreshPositionAndAngles(pose.x(), y + 1, pose.z(), pose.yaw(), 0);
        if (add(voyage.world, person)) voyage.fellow = person;
    }

    private static final String[] CHATTER = {"Essa estrada parece não ter fim.", "Olha só aquela paisagem.",
            "Se eu cochilar, me acorde na chegada.", "Já viajou por estas bandas?",
            "O cocheiro conhece cada buraco do caminho.", "Deu até fome. Bem que podíamos parar."};
    /** Uma melodia curta, em alturas de bloco musical. */
    private static final float[] TUNE = {0.8F, 0.9F, 1.06F, 1.2F, 1.06F, 0.9F, 1.06F, 0.8F};

    /** Nuvens passando e os lugares lá embaixo. */
    private static void sky(Voyage voyage) {
        int age = ++voyage.age;
        var random = voyage.world.getRandom();
        if (age % 6 == 0) voyage.world.spawnParticles(net.minecraft.particle.ParticleTypes.CLOUD,
                voyage.vehicle.getX() + random.nextInt(25) - 12, voyage.vehicle.getY() - 3 - random.nextInt(8),
                voyage.vehicle.getZ() + random.nextInt(25) - 12, 6, 1.5, 0.3, 1.5, 0);
        if (age % 70 == 0) voyage.world.playSound(null, voyage.vehicle.getBlockPos(),
                net.minecraft.sound.SoundEvents.ITEM_FIRECHARGE_USE, net.minecraft.sound.SoundCategory.NEUTRAL,
                0.35F, 0.6F);
        if (age % 300 != 0) return;
        for (Location place : VerdenWorldMod.terrain().locations) {
            if (place.name.equals(voyage.destination) || place.name.equals(voyage.lastPlace)
                    || Math.hypot(place.x - voyage.vehicle.getX(), place.z - voyage.vehicle.getZ()) > 2500) continue;
            voyage.lastPlace = place.name;
            say(voyage.rider, Text.literal("Balonista: lá embaixo fica " + place.name + "."));
            break;
        }
    }

    /** Cascos, conversa, música e os lugares que passam: o que faz a viagem parecer viva. */
    private static void atmosphere(Voyage voyage) {
        int age = ++voyage.age;
        ServerWorld world = voyage.world;
        var at = voyage.vehicle.getBlockPos();
        var random = world.getRandom();
        if (age % 9 == 0) world.playSound(null, at, net.minecraft.sound.SoundEvents.ENTITY_HORSE_STEP_WOOD,
                net.minecraft.sound.SoundCategory.NEUTRAL, 0.35F, 0.9F + random.nextFloat() * 0.2F);
        if (age % 5 == 0) world.spawnParticles(net.minecraft.particle.ParticleTypes.CAMPFIRE_COSY_SMOKE,
                voyage.vehicle.getX(), voyage.vehicle.getY() + 0.1, voyage.vehicle.getZ(), 0, 0, 0.01, 0, 1);
        if (age % 1300 == 700 && voyage.fellow != null)
            say(voyage.rider, Text.literal(voyage.fellow.getDisplayName().getString() + ": "
                    + CHATTER[random.nextInt(CHATTER.length)]));
        int beat = age % 2400 - 400;
        if (voyage.fellow != null && beat >= 0 && beat < TUNE.length * 7 && beat % 7 == 0) {
            world.playSound(null, at, net.minecraft.sound.SoundEvents.BLOCK_NOTE_BLOCK_FLUTE.value(),
                    net.minecraft.sound.SoundCategory.RECORDS, 0.6F, TUNE[beat / 7]);
            world.spawnParticles(net.minecraft.particle.ParticleTypes.NOTE, voyage.fellow.getX(),
                    voyage.fellow.getY() + 2.2, voyage.fellow.getZ(), 1, 0.2, 0.1, 0.2, 1);
        }
        if (age % 200 != 0) return;
        if (!voyage.halfway && voyage.distance > voyage.path.length() / 2) {
            voyage.halfway = true;
            say(voyage.rider, Text.literal("Cocheiro: metade do caminho vencida!"));
        }
        for (Location place : VerdenWorldMod.terrain().locations) {
            if (place.name.equals(voyage.destination) || place.name.equals(voyage.lastPlace)) continue;
            double dx = place.x - voyage.vehicle.getX(), dz = place.z - voyage.vehicle.getZ();
            double d = Math.hypot(dx, dz);
            // Perto o bastante para comentar, longe o bastante para não ser a cidade de partida.
            if (d < 400 || d > 2500) continue;
            voyage.lastPlace = place.name;
            String side = Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? "leste" : "oeste") : (dz > 0 ? "sul" : "norte");
            say(voyage.rider, Text.literal("Cocheiro: para o " + side + " fica " + place.name + "."));
            break;
        }
    }

    static boolean traveling(UUID riderId) {
        return ACTIVE.containsKey(riderId) || ShipVoyageService.active(riderId);
    }

    /** A carruagem para e o passageiro decide o que fazer. */
    public static boolean trigger(UUID riderId, String kind) {
        Voyage voyage = ACTIVE.get(riderId);
        var encounter = VoyageEncounterPolicy.byKind(kind);
        if (voyage == null || encounter == null || voyage.boat || voyage.air || voyage.camping || voyage.fighting
                || voyage.boarding > 0) return false;
        voyage.encounter = encounter;
        voyage.waiting = 0;
        voyage.nextEncounter = voyage.age + VoyageEncounterPolicy.EVERY;
        voyage.world.playSound(null, voyage.vehicle.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_BELL_USE,
                net.minecraft.sound.SoundCategory.NEUTRAL, 1.0F, 0.8F);
        say(voyage.rider, Text.literal("Cocheiro: " + encounter.message()));
        ask(voyage);
        return true;
    }

    private static void ask(Voyage voyage) {
        if (!(voyage.rider instanceof ServerPlayerEntity player)) return;
        NbtCompound data = screen(player, voyage.vehicle, false);
        data.putBoolean("event", true);
        data.putString("title", voyage.encounter.title());
        data.putString("message", voyage.encounter.message());
        NbtList choices = new NbtList();
        for (var choice : voyage.encounter.choices()) {
            NbtCompound e = new NbtCompound();
            e.putString("id", "viagem_evento:" + choice.id());
            e.putString("name", choice.label());
            choices.add(e);
        }
        data.put("lines", choices);
        ServerPlayNetworking.send(player, new VerdenJournalPayload(data));
    }

    /** Paga com moedas do passageiro; passageiro sem inventário (verificação) não paga. */
    private static boolean charge(Entity rider, int price) {
        if (!(rider instanceof ServerPlayerEntity player) || player.isCreative()) return true;
        if (FastTravelService.money(player) < price) {
            say(rider, Text.literal("Faltam moedas."));
            return false;
        }
        FastTravelService.pay(player, price);
        return true;
    }

    private static void give(Entity rider, ItemStack stack) {
        if (rider instanceof ServerPlayerEntity player) player.getInventory().offerOrDrop(stack);
    }

    public static boolean choose(UUID riderId, String choice) {
        Voyage voyage = ACTIVE.get(riderId);
        if (voyage == null || voyage.encounter == null
                || voyage.encounter.choices().stream().noneMatch(c -> c.id().equals(choice)
                || choice.equals("seguir"))) return false;
        String kind = voyage.encounter.kind();
        switch (choice) {
            case "comprar" -> {
                if (!charge(voyage.rider, VoyageEncounterPolicy.BREAD)) return false;
                give(voyage.rider, new ItemStack(net.minecraft.item.Items.BREAD, 3));
                say(voyage.rider, Text.literal("Pão quentinho para a viagem."));
            }
            case "carona" -> {
                // Quem já pegou carona antes desce para dar o lugar.
                if (voyage.fellow != null) {
                    OWNED.remove(voyage.fellow.getUuid());
                    voyage.fellow.discard();
                    voyage.fellow = null;
                }
                VoyagePath.Pose pose = voyage.path.at(voyage.distance);
                fellow(voyage, pose, height(voyage, pose.x(), pose.z()));
                if (voyage.fellow != null) {
                    voyage.fellow.startRiding(voyage.vehicle, true);
                    give(voyage.rider, new ItemStack(VerdenWorldMod.MONTER, 2));
                    say(voyage.rider, Text.literal(voyage.fellow.getDisplayName().getString()
                            + ": Obrigado! Tome, pela gentileza. (2 Mønters)"));
                }
            }
            case "pagar" -> {
                if (!charge(voyage.rider, VoyageEncounterPolicy.TOLL)) return false;
                say(voyage.rider, Text.literal("Os salteadores pegam as moedas e abrem caminho."));
            }
            case "fugir" -> {
                voyage.gallop = 200;
                say(voyage.rider, Text.literal("Cocheiro: Segurem-se!"));
            }
            case "lutar" -> startFight(voyage);
            default -> {
                // Numa emboscada, ficar parado não é opção: o cocheiro foge.
                if (kind.equals("emboscada")) voyage.gallop = 200;
            }
        }
        voyage.encounter = null;
        return true;
    }

    private static void startFight(Voyage voyage) {
        voyage.fighting = true;
        VoyagePath.Pose pose = voyage.path.at(voyage.distance);
        double yaw = Math.toRadians(pose.yaw()), sx = Math.cos(yaw), sz = Math.sin(yaw);
        voyage.rider.stopRiding();
        var down = ground(voyage, pose.x() + sx * 3, pose.z() + sz * 3);
        voyage.rider.requestTeleport(down.getX() + 0.5, down.getY(), down.getZ() + 0.5);
        for (VerdenResidentEntity friend : voyage.company) {
            friend.stopRiding();
            friend.refreshPositionAndAngles(down.getX() + 1.5, down.getY(), down.getZ() + 0.5, 0, 0);
        }
        for (int i = 0; i < 3; i++) {
            var bandit = EntityType.PILLAGER.create(voyage.world);
            if (bandit == null) break;
            var spot = ground(voyage, pose.x() + sx * 11 + sz * (i - 1) * 3, pose.z() + sz * 11 - sx * (i - 1) * 3);
            bandit.refreshPositionAndAngles(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0, 0);
            bandit.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND,
                    new ItemStack(net.minecraft.item.Items.CROSSBOW));
            bandit.setCustomName(Text.literal("Salteador"));
            bandit.setPersistent();
            bandit.addCommandTag(TAG);
            OWNED.add(bandit.getUuid());
            if (voyage.world.spawnEntity(bandit)) voyage.bandits.add(bandit);
        }
        say(voyage.rider, Text.literal("Derrote os salteadores para seguir viagem."));
    }

    private static void fight(Voyage voyage) {
        if (voyage.rider.squaredDistanceTo(voyage.vehicle) > 48 * 48) {
            end(voyage.rider.getUuid(), "Você se afastou da luta e a carruagem fugiu.");
            return;
        }
        if (voyage.bandits.stream().anyMatch(b -> b.isAlive() && !b.isRemoved())) return;
        clearEncounter(voyage);
        give(voyage.rider, new ItemStack(VerdenWorldMod.MONTER, VoyageEncounterPolicy.REWARD));
        say(voyage.rider, Text.literal("Estrada livre! Você recolhe " + VoyageEncounterPolicy.REWARD
                + " Mønters dos salteadores."));
        voyage.boarding = 20;
    }

    private static void clearEncounter(Voyage voyage) {
        voyage.encounter = null;
        voyage.fighting = false;
        voyage.bandits.forEach(bandit -> {
            OWNED.remove(bandit.getUuid());
            if (bandit.isAlive()) bandit.discard();
        });
        voyage.bandits.clear();
    }

    /** Para na beira da estrada: todos descem em volta de uma fogueira e dá para conversar clicando. */
    public static boolean stop(UUID riderId) {
        Voyage voyage = ACTIVE.get(riderId);
        if (voyage == null || voyage.boat || voyage.air || voyage.camping || voyage.fighting || voyage.encounter != null
                || voyage.boarding > 0) return false;
        voyage.camping = true;
        VoyagePath.Pose pose = voyage.path.at(voyage.distance);
        double yaw = Math.toRadians(pose.yaw());
        double sx = Math.cos(yaw), sz = Math.sin(yaw);
        var spot = ground(voyage, pose.x() + sx * 5, pose.z() + sz * 5);
        if (voyage.world.getBlockState(spot).isReplaceable()
                && voyage.world.getBlockState(spot.down()).isSolidBlock(voyage.world, spot.down())) {
            voyage.world.setBlockState(spot, net.minecraft.block.Blocks.CAMPFIRE.getDefaultState());
            voyage.fire = spot;
        }
        voyage.rider.stopRiding();
        voyage.rider.requestTeleport(spot.getX() + 0.5 - sx * 2, spot.getY(), spot.getZ() + 0.5 - sz * 2);
        int place = 0;
        for (VerdenResidentEntity person : people(voyage)) {
            if (person == voyage.driver) continue;
            person.stopRiding();
            double angle = Math.PI * 2 * place++ / 4;
            var seat = ground(voyage, spot.getX() + 0.5 + Math.cos(angle) * 2, spot.getZ() + 0.5 + Math.sin(angle) * 2);
            person.refreshPositionAndAngles(seat.getX() + 0.5, seat.getY(), seat.getZ() + 0.5, 0, 0);
            person.setAiDisabled(true);
        }
        if (voyage.rider instanceof net.minecraft.entity.LivingEntity living) living.heal(8.0F);
        say(voyage.rider, Text.literal("Acampamento montado. Converse com quem quiser; tecla Y para seguir viagem."));
        return true;
    }

    private static net.minecraft.util.math.BlockPos ground(Voyage voyage, double x, double z) {
        int bx = (int) Math.floor(x), bz = (int) Math.floor(z);
        return new net.minecraft.util.math.BlockPos(bx,
                voyage.world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, bx, bz), bz);
    }

    public static boolean resume(UUID riderId) {
        Voyage voyage = ACTIVE.get(riderId);
        if (voyage == null || !voyage.camping) return false;
        breakCamp(voyage);
        voyage.boarding = 5;
        return true;
    }

    private static void breakCamp(Voyage voyage) {
        if (!voyage.camping) return;
        voyage.camping = false;
        if (voyage.fire != null && voyage.world.getBlockState(voyage.fire)
                .isOf(net.minecraft.block.Blocks.CAMPFIRE))
            voyage.world.removeBlock(voyage.fire, false);
        voyage.fire = null;
        people(voyage).forEach(person -> person.setAiDisabled(false));
    }

    private static void camp(Voyage voyage) {
        if (voyage.rider.squaredDistanceTo(voyage.vehicle) > 48 * 48)
            end(voyage.rider.getUuid(), "Você se afastou do acampamento e a carruagem partiu.");
    }

    /** Salta um trecho, ou direto para pouco antes do destino. */
    public static boolean advance(UUID riderId, boolean toArrival) {
        Voyage voyage = ACTIVE.get(riderId);
        if (voyage == null) return false;
        double end = Math.max(0, voyage.path.length() - ARRIVAL_STRETCH);
        double next = toArrival ? end : Math.min(end, voyage.distance + SECTION);
        if (next <= voyage.distance) return false;
        breakCamp(voyage);
        clearEncounter(voyage);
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
        breakCamp(voyage);
        clearEncounter(voyage);
        if (voyage.rider.getVehicle() == voyage.vehicle) voyage.rider.stopRiding();
        boolean airborne = voyage.air && voyage.rider.getY() - groundAt(voyage.world,
                voyage.path.at(voyage.distance)) > 4;
        if (airborne) {
            slowFall(voyage.rider, 1200);
            say(voyage.rider, Text.literal("Você salta do balão, planando devagar."));
        }
        discard(voyage);
        // Os companheiros descem junto, ao lado de quem os lidera.
        for (VerdenResidentEntity friend : voyage.company) {
            friend.stopRiding();
            double floor = airborne ? groundAt(voyage.world, voyage.path.at(voyage.distance)) : voyage.rider.getY();
            friend.refreshPositionAndAngles(voyage.rider.getX() + 1, floor, voyage.rider.getZ() + 1,
                    friend.getYaw(), 0);
        }
        hud(voyage.rider, new VerdenVoyageHudPayload("", -1, 0, false, false));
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
        for (Entity entity : new Entity[]{voyage.fellow, voyage.driver, voyage.horse, voyage.vehicle}) {
            if (entity == null) continue;
            OWNED.remove(entity.getUuid());
            entity.removeAllPassengers();
            if (entity instanceof ChestBoatEntity boat) boat.detachLeash(true, false);
            entity.discard();
        }
        voyage.driver = null;
        voyage.horse = null;
        voyage.fellow = null;
    }

    private static void say(Entity rider, Text text) {
        if (rider instanceof ServerPlayerEntity player) player.sendMessage(text, false);
    }
}
