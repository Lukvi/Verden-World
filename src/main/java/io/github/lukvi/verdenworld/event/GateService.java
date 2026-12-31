package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CutscenePath;
import io.github.lukvi.verdenworld.core.GatePolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VoyagePath;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.player.CrimeState;
import io.github.lukvi.verdenworld.world.RoadNetworkStructures;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Postos de entrada: onde as estradas chegam às capitais e a Montainezz há dois porteiros.
 * Eles registram quem entra e sai e reconhecem procurados; a primeira chegada é uma cena.
 */
public final class GateService {
    public static final String KEEPER = "verden_porteiro";
    /** Quem leva carga pelo portão; só existe enquanto há jogador por perto. */
    public static final String CARRIER = "verden_carregador";
    private static final int CARRIERS = 2;
    private static final double OUTSIDE = 30.0, INSIDE = 24.0, HOP = 10.0;
    private static final net.minecraft.item.Item[] LOADS = {Items.WHEAT, Items.BREAD, Items.OAK_LOG,
            Items.BARREL, Items.IRON_INGOT, Items.APPLE, Items.WHITE_WOOL};
    private static final String[] HAILS = {"Mais trigo? Passe, passe.", "Cuidado com a carga na calçada.",
            "Volte antes de escurecer.", "Pode entrar. Sem parar no meio do portão."};

    private static final class Carrier {
        String post;
        double toX, toZ;
        long until;
        boolean hailed;
    }

    private static final Map<UUID, Carrier> WALKING = new HashMap<>();
    private static final String[] GUARDED = {"jord", "nagdaar", "flerin", "veroogh", "montainezz"};
    private static final int STEP = 5;

    private record Post(String key, String city, String kingdom, double x, double z, double dirX, double dirZ) { }

    private static List<Post> posts;
    private static final Map<String, List<UUID>> KEEPERS = new HashMap<>();
    private static final Map<UUID, Vec3d> LAST = new HashMap<>();
    private static final Map<UUID, Long> SPOKEN = new HashMap<>();

    private GateService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(GateService::tick);
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            // Carregador salvo de outra sessão: o registro é feito antes de ele entrar no mundo.
            if (entity.getCommandTags().contains(CARRIER) && !WALKING.containsKey(entity.getUuid()))
                world.getServer().execute(entity::discard);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            posts = null;
            KEEPERS.clear();
            LAST.clear();
            SPOKEN.clear();
            WALKING.clear();
        });
    }

    /** A cidade de um porteiro; o posto fica longe demais do centro para as regras comuns. */
    static String cityOf(VerdenResidentEntity keeper) {
        Carrier carrier = WALKING.get(keeper.getUuid());
        if (carrier != null) return carrier.post.substring(0, carrier.post.indexOf(':'));
        for (var entry : KEEPERS.entrySet())
            if (entry.getValue().contains(keeper.getUuid()))
                return entry.getKey().substring(0, entry.getKey().indexOf(':'));
        return null;
    }

    private static List<Post> posts() {
        if (posts != null) return posts;
        posts = new ArrayList<>();
        var terrain = VerdenWorldMod.terrain();
        for (String city : GUARDED) {
            for (var road : RoadNetworkStructures.connections()) {
                String other = road.from().equals(city) ? road.to() : road.to().equals(city) ? road.from() : null;
                if (other == null) continue;
                List<VoyagePath.Point> path = RoadNetworkStructures.roadPath(terrain, city, other);
                if (path == null || path.size() < 3) continue;
                // O posto fica logo onde a estrada encontra a cidade, olhando para fora.
                VoyagePath.Point at = path.get(1), out = path.get(2);
                double dx = out.x() - at.x(), dz = out.z() - at.z(), length = Math.hypot(dx, dz);
                if (length < 0.1) continue;
                Location place = terrain.byId.get(city);
                String kingdom = "montainezz".equals(city) ? "veroogh" : place.id;
                posts.add(new Post(city + ":" + other, city, kingdom, at.x(), at.z(), dx / length, dz / length));
            }
        }
        return posts;
    }

    private static void tick(ServerWorld world) {
        long now = world.getTime();
        if (now % STEP != 0 || world.getServer().getOverworld() != world
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        if (now % 100 == 0) muster(world);
        if (now % 20 == 0) carry(world, now);
        if (now % 200 == 0) traffic(world, now);
        for (ServerPlayerEntity player : world.getPlayers()) {
            Vec3d here = player.getPos(), before = LAST.put(player.getUuid(), here);
            // Teleporte e viagem não são passagem pelo portão.
            if (before == null || before.squaredDistanceTo(here) > 100.0 || player.isSpectator()
                    || PrisonService.jailed(player) || CutsceneDirector.busy(player.getUuid())) continue;
            for (Post post : posts()) {
                Location city = VerdenWorldMod.terrain().byId.get(post.city());
                GatePolicy.Crossing crossing = GatePolicy.crossing(city.x, city.z, post.x(), post.z(),
                        before.x, before.z, here.x, here.z);
                if (crossing == GatePolicy.Crossing.NONE) continue;
                pass(world, player, post, city, crossing, now);
                break;
            }
        }
    }

    private static void pass(ServerWorld world, ServerPlayerEntity player, Post post, Location city,
                             GatePolicy.Crossing crossing, long now) {
        if (now - SPOKEN.getOrDefault(player.getUuid(), -1000L) < 200) return;
        VerdenResidentEntity keeper = keeper(world, post);
        if (keeper == null || player.isInvisible()) return;
        SPOKEN.put(player.getUuid(), now);
        if (crossing == GatePolicy.Crossing.OUT) {
            keeper.say("Boa viagem. A estrada não perdoa distraído.", 60);
            player.sendMessage(Text.literal("§7Portão de " + city.name + " · saída registrada"), true);
            return;
        }
        CrimeState state = CrimeState.get(world);
        CrimeState.Record record = state.record(player.getUuid());
        boolean wanted = PrisonService.fugitive(player) || record.points() > 0 && city.id.equals(record.town());
        if (wanted) {
            keeper.say(GatePolicy.greeting(city.name, true, world.getTimeOfDay(), 0), 80);
            player.sendMessage(Text.literal("§cO porteiro reconheceu você."), true);
            return;
        }
        int visits = state.visit(player.getUuid(), city.id);
        String greeting = GatePolicy.greeting(city.name, false, world.getTimeOfDay(), visits);
        keeper.say(greeting, 80);
        if (visits == 1 && !player.isCreative() && !player.hasVehicle()) arrival(player, city, greeting);
        else player.sendMessage(Text.literal("§7Portão de " + city.name + " · entrada registrada"), true);
    }

    private static void arrival(ServerPlayerEntity player, Location city, String greeting) {
        CutsceneDirector.play(player, List.of(
                new CutsceneDirector.Act(city.name.toUpperCase(java.util.Locale.ROOT),
                        List.of("Os porteiros medem você dos pés à cabeça.", "“" + greeting + "”"),
                        new CutscenePath.Shot(true, 0, 0, 0, 0, 100, 5.0F, 8.0F, 1.8F, 5.0F, 1.2F, 110),
                        () -> { })), () -> { });
    }

    private static VerdenResidentEntity keeper(ServerWorld world, Post post) {
        for (UUID id : KEEPERS.getOrDefault(post.key(), List.of()))
            if (world.getEntity(id) instanceof VerdenResidentEntity keeper && keeper.isAlive()) return keeper;
        return null;
    }

    /** Põe os dois porteiros nos postos que têm alguém por perto e recolhe os demais. */
    private static void muster(ServerWorld world) {
        for (Post post : posts()) {
            boolean near = world.getPlayers().stream()
                    .anyMatch(p -> Math.hypot(p.getX() - post.x(), p.getZ() - post.z()) < GatePolicy.POSTED);
            List<UUID> ids = KEEPERS.get(post.key());
            if (!near) {
                if (ids == null) continue;
                for (UUID id : ids) {
                    var entity = world.getEntity(id);
                    if (entity != null) entity.discard();
                }
                KEEPERS.remove(post.key());
                continue;
            }
            if (ids != null && keeper(world, post) != null) continue;
            List<UUID> posted = new ArrayList<>();
            for (int side = -1; side <= 1; side += 2) {
                // Um de cada lado do leito, virados para quem chega.
                int x = (int) Math.floor(post.x() - post.dirZ() * 4.5 * side);
                int z = (int) Math.floor(post.z() + post.dirX() * 4.5 * side);
                BlockPos feet = ResidentPopulationService.findSafeStandPosition(world, x, z);
                if (feet == null) continue;
                clear(world, feet);
                VerdenResidentEntity keeper = VerdenWorldMod.RESIDENT.create(world);
                if (keeper == null) continue;
                keeper.assignProfile(ResidentProfile.byId("guard_" + post.kingdom()));
                keeper.assignIdentity(post.city());
                keeper.equipStack(EquipmentSlot.MAINHAND, new ItemStack(VerdenWorldMod.GUARD_SPEAR));
                keeper.setInvulnerable(true);
                keeper.setAiDisabled(true);
                keeper.addCommandTag(KEEPER);
                float yaw = (float) Math.toDegrees(Math.atan2(-post.dirX(), post.dirZ()));
                keeper.refreshPositionAndAngles(x + 0.5, feet.getY(), z + 0.5, yaw, 0.0F);
                keeper.setHeadYaw(yaw);
                keeper.setBodyYaw(yaw);
                world.spawnEntity(keeper);
                posted.add(keeper.getUuid());
            }
            if (!posted.isEmpty()) KEEPERS.put(post.key(), posted);
        }
    }

    /** De dia, gente do campo entra e sai carregando coisas. */
    private static void traffic(ServerWorld world, long now) {
        if (Math.floorMod(world.getTimeOfDay(), 24000L) >= 12500L) return;
        for (Post post : posts()) {
            if (!KEEPERS.containsKey(post.key())
                    || WALKING.values().stream().filter(c -> c.post.equals(post.key())).count() >= CARRIERS) continue;
            boolean entering = world.getRandom().nextBoolean();
            double side = entering ? 1.5 : -1.5;
            double from = entering ? OUTSIDE : -INSIDE, to = entering ? -INSIDE : OUTSIDE;
            int x = (int) Math.floor(post.x() + post.dirX() * from - post.dirZ() * side);
            int z = (int) Math.floor(post.z() + post.dirZ() * from + post.dirX() * side);
            // Ninguém surge na frente do jogador.
            if (world.getPlayers().stream().anyMatch(p -> Math.hypot(p.getX() - x, p.getZ() - z) < 12.0)) continue;
            BlockPos feet = ResidentPopulationService.findSafeStandPosition(world, x, z);
            if (feet == null) continue;
            VerdenResidentEntity walker = VerdenWorldMod.RESIDENT.create(world);
            if (walker == null) return;
            walker.assignProfile(ResidentProfile.byId("traveler"));
            walker.assignIdentity(post.city());
            walker.equipStack(EquipmentSlot.MAINHAND,
                    new ItemStack(LOADS[world.getRandom().nextInt(LOADS.length)]));
            walker.addCommandTag(CARRIER);
            walker.addCommandTag(StreetSceneService.BUSY);
            walker.refreshPositionAndAngles(x + 0.5, feet.getY(), z + 0.5, 0.0F, 0.0F);
            Carrier carrier = new Carrier();
            carrier.post = post.key();
            carrier.toX = post.x() + post.dirX() * to - post.dirZ() * side;
            carrier.toZ = post.z() + post.dirZ() * to + post.dirX() * side;
            carrier.until = now + 1200;
            WALKING.put(walker.getUuid(), carrier);
            if (!world.spawnEntity(walker)) WALKING.remove(walker.getUuid());
        }
    }

    /** Leva cada carregador em passos curtos; quem chega, ou fica sem plateia, some. */
    private static void carry(ServerWorld world, long now) {
        var each = WALKING.entrySet().iterator();
        while (each.hasNext()) {
            var entry = each.next();
            Carrier carrier = entry.getValue();
            if (!(world.getEntity(entry.getKey()) instanceof VerdenResidentEntity walker) || !walker.isAlive()) {
                each.remove();
                continue;
            }
            double dx = carrier.toX - walker.getX(), dz = carrier.toZ - walker.getZ(), left = Math.hypot(dx, dz);
            if (left < 2.5 || now > carrier.until || !KEEPERS.containsKey(carrier.post)) {
                each.remove();
                walker.discard();
                continue;
            }
            double hop = Math.min(HOP, left) / left;
            int x = (int) Math.floor(walker.getX() + dx * hop), z = (int) Math.floor(walker.getZ() + dz * hop);
            BlockPos feet = ResidentPopulationService.findSafeStandPosition(world, x, z);
            if (feet != null) ShopLifeService.walk(walker, x, feet.getY(), z, 0.55);
            if (carrier.hailed) continue;
            for (UUID id : KEEPERS.get(carrier.post))
                if (world.getEntity(id) instanceof VerdenResidentEntity keeper
                        && keeper.squaredDistanceTo(walker) < 49.0) {
                    carrier.hailed = true;
                    if (world.getRandom().nextInt(3) == 0)
                        keeper.say(HAILS[world.getRandom().nextInt(HAILS.length)], 50);
                    break;
                }
        }
    }

    /** Porteiros que ficaram salvos no mundo de outra sessão. */
    private static void clear(ServerWorld world, BlockPos at) {
        world.getEntitiesByType(VerdenWorldMod.RESIDENT, new Box(at).expand(4.0),
                        r -> r.getCommandTags().contains(KEEPER))
                .forEach(VerdenResidentEntity::discard);
    }
}
