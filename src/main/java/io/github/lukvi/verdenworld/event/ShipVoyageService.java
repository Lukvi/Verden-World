package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.VoyageShipPlan;
import io.github.lukvi.verdenworld.core.VoyageScenery;
import io.github.lukvi.verdenworld.core.VoyagePath;
import io.github.lukvi.verdenworld.core.VoyageShipPlan.Pos;
import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.network.VerdenVoyageHudPayload;
import io.github.lukvi.verdenworld.network.VerdenVoyagePayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.command.argument.BlockArgumentParser;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BucketItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Travessia de navio: o passageiro anda por um navio de verdade num mar à parte, conversa, ajuda a
 * tripulação e desembarca no destino. O mar é uma dimensão própria; a paisagem não é o mapa.
 */
public final class ShipVoyageService {
    public static final RegistryKey<World> SEA = RegistryKey.of(RegistryKeys.WORLD, VerdenWorldMod.id("alto_mar"));
    private static final String TAG = "verden_ship", RETURN = "verden_mar_volta:";
    private static final int DECK = 63, SPACING = 1024, TASK_EVERY = 700, TASKS = 3, TOUCHES = 3, PAID_TASKS = 2;

    private static final Map<UUID, Crossing> ACTIVE = new HashMap<>();
    private static final Set<UUID> OWNED = new HashSet<>();

    private record Task(Pos spot, String alert, String done) { }

    private static final Task[] WORK = {
            new Task(VoyageShipPlan.SAIL_WINCH, "A vela grande afrouxou! Aperte o sarilho junto ao mastro",
                    "Vela esticada. O navio ganha velocidade."),
            new Task(VoyageShipPlan.PUMP, "Está entrando água no porão! Trabalhe na bomba",
                    "Porão seco."),
            new Task(VoyageShipPlan.CARGO, "A carga se soltou no porão! Amarre os barris",
                    "Carga firme outra vez.")};

    private ShipVoyageService() { }

    private static final class Crossing {
        Entity rider;
        ServerWorld home;
        Vec3d origin, arrival;
        String destination;
        int slot, age, length, task = -1, touches, done;
        boolean soup, rest, helm;
        int storm, saved;
        boolean stormed;
        VoyagePath.Pose destinationBerth;
        final List<Entity> origin_port = new ArrayList<>(), target_port = new ArrayList<>();
        final List<Entity> islandA = new ArrayList<>(), islandB = new ArrayList<>();
        final List<UUID> crew = new ArrayList<>();
        final List<UUID> party = new ArrayList<>();

        BlockPos at(Pos p) {
            return new BlockPos(slot * SPACING + p.x(), DECK + p.y(), p.z());
        }
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(ShipVoyageService::tick);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> recover(handler.getPlayer()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            Crossing c = ACTIVE.remove(handler.getPlayer().getUuid());
            if (c != null) close(server, c);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            ACTIVE.values().forEach(c -> close(server, c));
            ACTIVE.clear();
            SHOTS.clear();
        });
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity.getCommandTags().contains(TAG) && !OWNED.contains(entity.getUuid()))
                world.getServer().execute(entity::discard);
        });
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, entity) ->
                !world.getRegistryKey().equals(SEA) || player.isCreative());
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (!world.getRegistryKey().equals(SEA)) return ActionResult.PASS;
            ItemStack held = player.getStackInHand(hand);
            if (world.isClient) return ActionResult.PASS;
            Crossing c = ACTIVE.get(player.getUuid());
            if (c != null && player instanceof ServerPlayerEntity server && touch(c, server, hit.getBlockPos()))
                return ActionResult.SUCCESS;
            if (!player.isCreative() && (held.getItem() instanceof BlockItem || held.getItem() instanceof BucketItem))
                return ActionResult.FAIL;
            return ActionResult.PASS;
        });
    }

    /** Navio filmado no mapa real, saindo de um porto ou chegando nele. */
    private static final class Shot {
        ServerWorld world;
        Entity ship, rider;
        Vec3d from, to;
        float yaw;
        int age;
        boolean arrival;
        Runnable then;
        String destination;
    }

    private static final List<Shot> SHOTS = new ArrayList<>();
    private static final int SHOT_TICKS = 125;

    /** Filma a saída do porto e só então leva o passageiro ao convés. */
    public static boolean sail(ServerPlayerEntity player, VoyagePath.Pose berth, VoyagePath.Pose destinationBerth,
                               Vec3d arrival, String destination, int lengthTicks) {
        if (active(player.getUuid()) || player.getServer().getWorld(SEA) == null) return false;
        Vec3d start = new Vec3d(berth.x(), player.getY(), berth.z());
        Vec3d out = start.subtract(player.getPos()).multiply(1, 0, 1);
        out = out.lengthSquared() < 1 ? new Vec3d(0, 0, 1) : out.normalize();
        Runnable board = () -> {
            if (player.isRemoved() || player.isDisconnected() || !depart(player, arrival, destination, lengthTicks))
                return;
            ACTIVE.get(player.getUuid()).destinationBerth = destinationBerth;
        };
        shot(player.getServerWorld(), player, start, seaward(start, out), false, destination, board);
        return true;
    }

    private static Vec3d seaward(Vec3d from, Vec3d preferred) {
        double[] end = io.github.lukvi.verdenworld.core.WaterRouter.openWater(
                (x, z) -> VerdenWorldMod.terrain().sample(x, z).hasWater(),
                from.x, from.z, preferred.x, preferred.z, 42);
        return new Vec3d(end[0], from.y, end[1]);
    }

    private static void shot(ServerWorld world, Entity rider, Vec3d from, Vec3d to, boolean arrival,
                             String destination, Runnable then) {
        Shot s = new Shot();
        s.world = world;
        s.rider = rider;
        s.from = from;
        s.to = to;
        s.arrival = arrival;
        s.destination = destination;
        s.then = then;
        s.yaw = (float) Math.toDegrees(Math.atan2(-(to.x - from.x), to.z - from.z));
        world.getChunk((int) Math.floor(from.x) >> 4, (int) Math.floor(from.z) >> 4);
        s.ship = VerdenWorldMod.MERCHANT_SHIP_ENTITY.create(world);
        if (s.ship != null) {
            ((io.github.lukvi.verdenworld.entity.SailingVesselEntity) s.ship).setOnVoyage();
            s.ship.refreshPositionAndAngles(from.x, waterline(world, from.x, from.z), from.z, s.yaw, 0);
            s.ship.addCommandTag(TAG);
            s.ship.setInvulnerable(true);
            OWNED.add(s.ship.getUuid());
            world.spawnEntity(s.ship);
        }
        SHOTS.add(s);
    }

    private static double waterline(ServerWorld world, double x, double z) {
        return world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING,
                (int) Math.floor(x), (int) Math.floor(z)) - 0.75;
    }

    private static void shots() {
        for (Shot s : new ArrayList<>(SHOTS)) {
            s.age++;
            if (s.ship != null && !s.ship.isRemoved()) {
                double t = Math.min(1, s.age / (double) SHOT_TICKS);
                double eased = s.arrival ? 1 - (1 - t) * (1 - t) : t * t;
                Vec3d at = s.from.lerp(s.to, eased);
                s.ship.setVelocity(Vec3d.ZERO);
                s.ship.setPosition(at.x, waterline(s.world, at.x, at.z), at.z);
                s.ship.setYaw(s.yaw);
                s.world.spawnParticles(ParticleTypes.SPLASH, at.x, s.ship.getY() + 0.8, at.z, 10, 1.5, 0.1, 1.5, 0.1);
                // A cena começa depois que o cliente já recebeu o navio.
                if (s.age == 5 && s.rider instanceof ServerPlayerEntity player
                        && ServerPlayNetworking.canSend(player, VerdenVoyagePayload.ID))
                    ServerPlayNetworking.send(player,
                            new VerdenVoyagePayload(s.destination, s.arrival, s.yaw, s.ship.getId()));
            }
            if (s.age < SHOT_TICKS) continue;
            SHOTS.remove(s);
            if (s.ship != null) {
                OWNED.remove(s.ship.getUuid());
                s.ship.discard();
            }
            if (s.then != null) s.then.run();
        }
    }

    /** Põe o cenário do convés no lugar: porto que fica, ilhas e porto que chega. */
    private static void backdrop(ServerWorld sea, Crossing c) {
        if (c.age % 5 != 0) return;
        slide(sea, c, c.origin_port, VoyageScenery.port(), VoyageScenery.departure(c.age));
        slide(sea, c, c.target_port, VoyageScenery.port(), VoyageScenery.arrival(c.length - c.age));
        boolean open = c.age > VoyageScenery.HARBOR_TICKS / 2 && c.length - c.age > VoyageScenery.HARBOR_TICKS / 2;
        slide(sea, c, c.islandA, VoyageScenery.island(0), open ? VoyageScenery.island(c.age, 0) : null);
        slide(sea, c, c.islandB, VoyageScenery.island(1), open ? VoyageScenery.island(c.age, 1) : null);
    }

    private static void slide(ServerWorld sea, Crossing c, List<Entity> parts, List<VoyageScenery.Box> boxes,
                              double[] at) {
        // Some quando não há posição, ou quando o ciclo da ilha recomeça lá na frente.
        boolean jumped = at != null && !parts.isEmpty()
                && Math.abs(parts.get(0).getZ() - (at[2] + boxes.get(0).z())) > 20;
        if (at == null || jumped) {
            parts.forEach(part -> {
                OWNED.remove(part.getUuid());
                part.discard();
            });
            parts.clear();
        }
        if (at == null) return;
        boolean fresh = parts.isEmpty();
        for (int i = 0; i < boxes.size(); i++) {
            VoyageScenery.Box box = boxes.get(i);
            double x = c.slot * SPACING + at[0] + box.x(), y = DECK - 1 + at[1] + box.y(), z = at[2] + box.z();
            if (!fresh) {
                if (i < parts.size()) parts.get(i).setPosition(x, y, z);
                continue;
            }
            Entity part = display(sea, box);
            if (part == null) continue;
            part.refreshPositionAndAngles(x, y, z, 0, 0);
            part.addCommandTag(TAG);
            OWNED.add(part.getUuid());
            if (sea.spawnEntity(part)) parts.add(part);
        }
    }

    /** Um bloco esticado (block display), configurado pelos mesmos dados do comando /summon. */
    private static Entity display(ServerWorld sea, VoyageScenery.Box box) {
        Entity entity = EntityType.BLOCK_DISPLAY.create(sea);
        if (entity == null) return null;
        NbtCompound state = new NbtCompound();
        state.putString("Name", box.block());
        NbtCompound transform = new NbtCompound();
        transform.put("translation", floats(0, 0, 0));
        transform.put("scale", floats(box.w(), box.h(), box.d()));
        transform.put("left_rotation", floats(0, 0, 0, 1));
        transform.put("right_rotation", floats(0, 0, 0, 1));
        NbtCompound data = new NbtCompound();
        data.put("block_state", state);
        data.put("transformation", transform);
        data.putInt("teleport_duration", 5);
        data.putFloat("view_range", 4.0F);
        entity.readNbt(data);
        return entity;
    }

    private static NbtList floats(float... values) {
        NbtList list = new NbtList();
        for (float value : values) list.add(NbtFloat.of(value));
        return list;
    }

    private static void clearBackdrop(Crossing c) {
        for (List<Entity> parts : List.of(c.origin_port, c.target_port, c.islandA, c.islandB)) {
            parts.forEach(part -> {
                OWNED.remove(part.getUuid());
                part.discard();
            });
            parts.clear();
        }
    }

    public static boolean active(UUID rider) {
        if (SHOTS.stream().anyMatch(s -> !s.arrival && s.rider.getUuid().equals(rider))) return true;
        return ACTIVE.containsKey(rider);
    }

    /** Embarca no navio. {@code arrival} é onde o passageiro desce, no mundo de partida. */
    public static boolean depart(Entity rider, Vec3d arrival, String destination, int lengthTicks) {
        if (!(rider.getWorld() instanceof ServerWorld home) || ACTIVE.containsKey(rider.getUuid())) return false;
        ServerWorld sea = home.getServer().getWorld(SEA);
        if (sea == null) return false;
        Crossing c = new Crossing();
        c.rider = rider;
        c.home = home;
        c.origin = rider.getPos();
        c.arrival = arrival;
        c.destination = destination;
        c.length = lengthTicks;
        Set<Integer> used = new HashSet<>();
        ACTIVE.values().forEach(other -> used.add(other.slot));
        while (used.contains(c.slot)) c.slot++;
        chunks(sea, c, true);
        build(sea, c);

        // A party que está por perto embarca junto.
        List<VerdenResidentEntity> companions = home.getEntitiesByClass(VerdenResidentEntity.class,
                rider.getBoundingBox().expand(32), r -> rider.getUuid().equals(PartyService.leader(r)));
        rider.stopRiding();
        rider.addCommandTag(RETURN + (int) c.origin.x + ":" + (int) Math.ceil(c.origin.y) + ":" + (int) c.origin.z);
        move(rider, sea, c, VoyageShipPlan.SPAWN, 180);
        // Só o jogador mantém o mesmo objeto ao trocar de dimensão.
        if (rider.isRemoved() && sea.getEntity(rider.getUuid()) != null) c.rider = sea.getEntity(rider.getUuid());
        ACTIVE.put(rider.getUuid(), c);
        int place = 0;
        for (VerdenResidentEntity companion : companions) {
            companion.stopRiding();
            c.party.add(companion.getUuid());
            move(companion, sea, c, new Pos(-2 + place++ % 5, 1, 2), 180);
        }
        crew(sea, c, "Capitão mercante", new Pos(1, 5, 14));
        crew(sea, c, "Marinheiro", new Pos(-2, 1, -8));
        crew(sea, c, "Marinheiro", new Pos(2, -3, -8));
        crew(sea, c, null, new Pos(-3, 1, 0));
        crew(sea, c, null, new Pos(-1, -3, 7));
        say(rider, "Todos a bordo! Destino: " + destination
                + ". Explore o convés, o porão, a cabine e o cesto da gávea.");
        hud(c);
        return true;
    }

    private static void build(ServerWorld sea, Crossing c) {
        var blocks = Registries.BLOCK.getReadOnlyWrapper();
        VoyageShipPlan.blocks().forEach((pos, text) -> {
            try {
                sea.setBlockState(c.at(pos), BlockArgumentParser.block(blocks, text, false).blockState(), 2 | 16);
            } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
                throw new IllegalStateException("Bloco inválido no navio: " + text, e);
            }
        });
    }

    private static void chunks(ServerWorld sea, Crossing c, boolean forced) {
        int cx = (c.slot * SPACING) >> 4;
        for (int x = -4; x <= 4; x++) for (int z = -10; z <= 9; z++) sea.setChunkForced(cx + x, z, forced);
    }

    private static void move(Entity entity, ServerWorld world, Crossing c, Pos p, float yaw) {
        BlockPos at = c.at(p);
        entity.teleport(world, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, Set.of(), yaw, 0);
    }

    private static void crew(ServerWorld sea, Crossing c, String occupation, Pos p) {
        var pool = ResidentPopulationCatalog.entries().stream().filter(e -> occupation != null
                ? e.profile().occupation().equals(occupation)
                : io.github.lukvi.verdenworld.core.TransportCatalog.forOccupation(e.profile().occupation()) == null)
                .toList();
        VerdenResidentEntity person = VerdenWorldMod.RESIDENT.create(sea);
        if (person == null || pool.isEmpty()) return;
        person.assignProfile(ResidentProfile.byId(pool.get(sea.getRandom().nextInt(pool.size())).profile().id()));
        BlockPos at = c.at(p);
        person.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180, 0);
        person.addCommandTag(TAG);
        person.setInvulnerable(true);
        // Tripulante no posto não sai andando para fora do navio.
        if (occupation != null) person.setAiDisabled(true);
        OWNED.add(person.getUuid());
        if (sea.spawnEntity(person)) c.crew.add(person.getUuid());
    }

    private static void tick(MinecraftServer server) {
        ServerWorld sea = server.getWorld(SEA);
        if (sea == null) return;
        shots();
        for (Crossing c : new ArrayList<>(ACTIVE.values())) {
            // Morreu ou saiu do mar por outro meio: a travessia acaba sem mover ninguém.
            if (c.rider.isRemoved() || c.age > 20 && c.rider.getWorld() != sea) {
                ACTIVE.remove(c.rider.getUuid());
                close(server, c);
                continue;
            }
            c.age++;
            overboard(sea, c);
            if (c.age % 4 == 0) scenery(sea, c);
            backdrop(sea, c);
            if (!c.stormed && c.age >= c.length / 2) startStorm(c.rider.getUuid());
            if (c.storm > 0) storm(sea, c);
            if (c.storm == 0 && c.task < 0 && c.done < TASKS && c.age % TASK_EVERY == TASK_EVERY / 2) begin(c, sea);
            if (c.task >= 0) {
                BlockPos spot = c.at(WORK[c.task].spot());
                if (c.age % 10 == 0) sea.spawnParticles(ParticleTypes.HAPPY_VILLAGER,
                        spot.getX() + 0.5, spot.getY() + 1.3, spot.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0);
                if (c.age % 40 == 0) warn(c.rider, WORK[c.task].alert() + " (" + c.touches + "/" + TOUCHES + ")");
            }
            if (c.age % 20 == 0) hud(c);
            if (c.age >= c.length) arrive(c.rider.getUuid());
        }
    }

    private static final int STORM_TICKS = 600;

    /** Temporal no meio da travessia: raios, chuva e duas avarias seguidas para consertar. */
    public static boolean startStorm(UUID rider) {
        Crossing c = ACTIVE.get(rider);
        if (c == null || c.stormed) return false;
        c.stormed = true;
        c.storm = STORM_TICKS;
        c.saved = 0;
        c.task = -1;
        // O temporal não pode terminar a viagem no meio.
        c.length = Math.max(c.length, c.age + STORM_TICKS + 400);
        say(c.rider, "Capitão: TEMPESTADE! Todos ao convés! Salvem a vela e a bomba!");
        return true;
    }

    private static void storm(ServerWorld sea, Crossing c) {
        c.storm--;
        var random = sea.getRandom();
        double cx = c.slot * SPACING + 0.5;
        if (c.task < 0 && c.saved < 2 && c.storm > 100) {
            c.task = c.saved % 2;
            c.touches = 0;
            sound(sea, c.at(WORK[c.task].spot()), SoundEvents.BLOCK_BELL_USE, 1.6F, 0.7F);
        }
        if (c.storm % 3 == 0) {
            sea.spawnParticles(ParticleTypes.RAIN, cx, DECK + 7, 0, 160, 8, 3, 18, 0);
            sea.spawnParticles(ParticleTypes.SPLASH, cx + (random.nextBoolean() ? 5 : -5), DECK + 1,
                    random.nextInt(30) - 15, 30, 0.6, 0.4, 1.5, 0.3);
        }
        if (c.storm % 90 == 45) {
            var bolt = EntityType.LIGHTNING_BOLT.create(sea);
            if (bolt != null) {
                // Só enfeite: não queima nem fere.
                bolt.setCosmetic(true);
                bolt.refreshPositionAndAngles(cx + (random.nextBoolean() ? 1 : -1) * (22 + random.nextInt(20)),
                        DECK - 1, random.nextInt(60) - 30, 0, 0);
                sea.spawnEntity(bolt);
            }
        }
        if (c.storm % 50 == 0) sound(sea, c.at(new Pos(0, 3, 0)), SoundEvents.ENTITY_PLAYER_SPLASH_HIGH_SPEED, 1.2F, 0.5F);
        if (c.storm > 0) return;
        c.task = -1;
        if (c.saved >= 2) {
            give(c.rider, new ItemStack(Items.NAUTILUS_SHELL));
            say(c.rider, "O céu abre. O capitão lhe entrega uma concha: \"Você salvou meu navio.\"");
        } else {
            c.length += 600;
            say(c.rider, "O temporal passa, mas o navio ficou avariado. A viagem vai atrasar.");
        }
    }

    private static void give(Entity rider, ItemStack stack) {
        if (rider instanceof ServerPlayerEntity player) player.getInventory().offerOrDrop(stack);
    }

    private static void begin(Crossing c, ServerWorld sea) {
        c.task = c.done % WORK.length;
        c.touches = 0;
        sound(sea, c.at(WORK[c.task].spot()), SoundEvents.BLOCK_BELL_USE, 1.6F, 1);
        say(c.rider, "Capitão: " + WORK[c.task].alert() + "!");
    }

    private static void overboard(ServerWorld sea, Crossing c) {
        List<UUID> everyone = new ArrayList<>(c.crew);
        everyone.addAll(c.party);
        List<Entity> people = new ArrayList<>(everyone.stream().map(sea::getEntity)
                .filter(java.util.Objects::nonNull).toList());
        people.add(c.rider);
        BlockPos mid = c.at(new Pos(0, 0, 0));
        for (Entity person : people) {
            boolean outside = Math.abs(person.getX() - mid.getX()) > 7 || Math.abs(person.getZ()) > 24;
            if (person.getWorld() == sea && person.isTouchingWater() && (outside || person.getY() < DECK - 4)) {
                move(person, sea, c, VoyageShipPlan.SPAWN, 180);
                person.extinguish();
                if (person == c.rider) say(person, "Um marinheiro puxa você de volta a bordo.");
            }
        }
    }

    /** Espuma, vento, rangidos e golfinhos: é o que dá a sensação de movimento. */
    private static void scenery(ServerWorld sea, Crossing c) {
        double cx = c.slot * SPACING + 0.5;
        var random = sea.getRandom();
        for (int side = -1; side <= 1; side += 2) {
            double z = -17 + random.nextDouble() * 6;
            sea.spawnParticles(ParticleTypes.SPLASH, cx + side * 6, DECK - 0.6, z, 14, 0.4, 0.1, 1.2, 0.2);
            sea.spawnParticles(ParticleTypes.BUBBLE_POP, cx + side * 6.5, DECK - 0.9,
                    -12 + random.nextDouble() * 34, 3, 0.3, 0.05, 1.0, 0);
        }
        sea.spawnParticles(ParticleTypes.SPLASH, cx, DECK - 0.6, 22, 24, 2.0, 0.1, 3.0, 0.1);
        // Com count 0 o deslocamento vira velocidade: o vento passa da proa para a popa.
        for (int i = 0; i < 2; i++) sea.spawnParticles(ParticleTypes.CLOUD, cx - 12 + random.nextDouble() * 24,
                DECK + 2 + random.nextDouble() * 9, -26, 0, 0, 0, 1, 0.7);
        if (c.age % 60 == 0) sound(sea, c.at(new Pos(0, 0, -16)), SoundEvents.ENTITY_BOAT_PADDLE_WATER, 1.4F, 0.6F);
        if (c.age % 140 == 0) sound(sea, c.at(new Pos(0, 2, 0)), SoundEvents.BLOCK_WOOD_PLACE, 0.5F, 0.5F);
        if (c.age % 900 == 300) {
            for (int i = 0; i < 3; i++) {
                var dolphin = EntityType.DOLPHIN.create(sea);
                if (dolphin == null) break;
                dolphin.refreshPositionAndAngles(cx + (i - 1) * 2 + 11, DECK - 2, -12 + i * 3, 0, 0);
                dolphin.addCommandTag(TAG);
                OWNED.add(dolphin.getUuid());
                if (sea.spawnEntity(dolphin)) c.crew.add(dolphin.getUuid());
            }
            say(c.rider, "Vigia: golfinhos a boreste!");
        }
        if (c.age % 100 == 0) sea.getEntitiesByClass(HostileEntity.class,
                new Box(c.at(new Pos(0, 0, 0))).expand(40), e -> true).forEach(Entity::discard);
    }

    /** Toques nos lugares do navio. */
    private static boolean touch(Crossing c, ServerPlayerEntity player, BlockPos pos) {
        ServerWorld sea = player.getServerWorld();
        if (c.task >= 0 && pos.equals(c.at(WORK[c.task].spot()))) {
            sound(sea, pos, SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value(), 1, 0.8F + c.touches * 0.2F);
            if (++c.touches >= TOUCHES) {
                // Só as duas primeiras pagam: assim a travessia não dá lucro.
                boolean paid = c.done < PAID_TASKS;
                if (paid) player.getInventory().offerOrDrop(new ItemStack(VerdenWorldMod.MONTER, 1));
                say(player, WORK[c.task].done() + (paid ? " O capitão lhe paga 1 Mønter." : " O capitão agradece."));
                sound(sea, pos, SoundEvents.ENTITY_PLAYER_LEVELUP, 0.6F, 1.4F);
                c.task = -1;
                c.done++;
                if (c.storm > 0) c.saved++;
                c.age += c.length / 12;
                hud(c);
            }
            return true;
        }
        if (pos.equals(c.at(VoyageShipPlan.HELM))) {
            sound(sea, pos, SoundEvents.BLOCK_LADDER_STEP, 1, 0.7F);
            if (!c.helm) {
                c.helm = true;
                c.age += c.length / 20;
                say(player, "O capitão deixa você no leme. Você pega uma boa corrente.");
            } else warn(player, "O leme responde. Proa firme.");
            return true;
        }
        if (pos.equals(c.at(VoyageShipPlan.CHART))) {
            say(player, "Carta náutica: destino " + c.destination + ", cerca de "
                    + Math.max(1, (c.length - c.age) / 1200) + " min de travessia.");
            return true;
        }
        if (pos.equals(c.at(VoyageShipPlan.GALLEY))) {
            if (!c.soup) {
                c.soup = true;
                player.getInventory().offerOrDrop(new ItemStack(Items.MUSHROOM_STEW));
                say(player, "O cozinheiro separa uma tigela quente para você.");
            } else warn(player, "A panela já está raspada.");
            return true;
        }
        if (pos.equals(c.at(VoyageShipPlan.HAMMOCK))) {
            if (!c.rest) {
                c.rest = true;
                player.setHealth(player.getMaxHealth());
                say(player, "Você cochila com o balanço do mar e acorda refeito.");
            } else warn(player, "Você não está com sono.");
            return true;
        }
        if (pos.equals(c.at(VoyageShipPlan.BELL))) {
            int left = (c.length - c.age) * 100 / Math.max(1, c.length);
            say(player, left < 20 ? "Do cesto da gávea você avista o contorno de " + c.destination + "!"
                    : "Do cesto da gávea: só mar até o horizonte.");
            return false; // o sino ainda toca
        }
        return false;
    }

    private static void hud(Crossing c) {
        send(c.rider, new VerdenVoyageHudPayload(c.destination, (float) c.age / c.length,
                Math.max(0, (c.length - c.age) / 20), true, false));
    }

    private static void send(Entity rider, VerdenVoyageHudPayload payload) {
        if (rider instanceof ServerPlayerEntity player
                && ServerPlayNetworking.canSend(player, VerdenVoyageHudPayload.ID))
            ServerPlayNetworking.send(player, payload);
    }

    public static boolean advance(UUID rider, boolean toArrival) {
        Crossing c = ACTIVE.get(rider);
        if (c == null) return false;
        if (toArrival) return arrive(rider);
        c.age = Math.min(c.length - 100, c.age + c.length / 4);
        hud(c);
        say(c.rider, "Ventos favoráveis: o navio avança um bom trecho.");
        return true;
    }

    public static boolean arrive(UUID rider) {
        return finish(rider, true);
    }

    /** Volta ao porto de partida sem completar a travessia. */
    public static boolean turnBack(UUID rider) {
        return finish(rider, false);
    }

    private static boolean finish(UUID id, boolean arrived) {
        Crossing c = ACTIVE.remove(id);
        if (c == null) return false;
        Vec3d target = arrived ? c.arrival : c.origin;
        c.home.getChunk((int) Math.floor(target.x) >> 4, (int) Math.floor(target.z) >> 4);
        c.rider.getCommandTags().removeIf(tag -> tag.startsWith(RETURN));
        c.rider.teleport(c.home, target.x, target.y, target.z, Set.of(), c.rider.getYaw(), 0);
        ServerWorld sea = c.home.getServer().getWorld(SEA);
        for (UUID companion : c.party) {
            Entity member = sea == null ? null : sea.getEntity(companion);
            if (member != null && member != c.rider) member.teleport(c.home, target.x + 1, target.y, target.z, Set.of(), 0, 0);
        }
        c.party.clear();
        close(c.home.getServer(), c);
        send(c.rider, new VerdenVoyageHudPayload("", -1, 0, true, false));
        if (arrived) TravelPassport.arrived(c.rider, c.destination);
        say(c.rider, arrived ? "Terra firme! Você chegou: " + c.destination + "."
                : "O navio volta ao porto de partida.");
        VoyagePath.Pose berth = c.destinationBerth;
        if (arrived && berth != null && c.rider instanceof ServerPlayerEntity) {
            // O navio é visto entrando no porto de destino.
            Vec3d dock = new Vec3d(berth.x(), target.y, berth.z());
            Vec3d sea_side = dock.subtract(target).multiply(1, 0, 1);
            sea_side = sea_side.lengthSquared() < 1 ? new Vec3d(0, 0, 1) : sea_side.normalize();
            shot(c.home, c.rider, seaward(dock, sea_side), dock, true, c.destination, null);
        }
        return true;
    }

    /** Desfaz a tripulação; quem era da party e ainda está a bordo volta ao porto de partida. */
    private static void close(MinecraftServer server, Crossing c) {
        ServerWorld sea = server.getWorld(SEA);
        if (sea == null) return;
        clearBackdrop(c);
        for (UUID companion : c.party) {
            Entity member = sea.getEntity(companion);
            if (member != null) member.teleport(c.home, c.origin.x, c.origin.y, c.origin.z, Set.of(), 0, 0);
        }
        for (UUID id : c.crew) {
            Entity entity = sea.getEntity(id);
            if (entity != null) entity.discard();
            OWNED.remove(id);
        }
        chunks(sea, c, false);
    }

    /** Quem fechou o jogo no meio do mar acorda no porto de onde saiu. */
    private static void recover(ServerPlayerEntity player) {
        if (!player.getWorld().getRegistryKey().equals(SEA) || ACTIVE.containsKey(player.getUuid())) return;
        ServerWorld home = player.getServer().getOverworld();
        Vec3d back = Vec3d.ofBottomCenter(home.getSpawnPos());
        for (String tag : player.getCommandTags()) {
            if (!tag.startsWith(RETURN)) continue;
            String[] p = tag.substring(RETURN.length()).split(":");
            back = new Vec3d(Integer.parseInt(p[0]) + 0.5, Integer.parseInt(p[1]), Integer.parseInt(p[2]) + 0.5);
        }
        player.getCommandTags().removeIf(tag -> tag.startsWith(RETURN));
        home.getChunk((int) Math.floor(back.x) >> 4, (int) Math.floor(back.z) >> 4);
        player.teleport(home, back.x, back.y, back.z, Set.of(), player.getYaw(), 0);
    }

    private static void sound(ServerWorld world, BlockPos pos, SoundEvent sound, float volume, float pitch) {
        world.playSound(null, pos, sound, SoundCategory.AMBIENT, volume, pitch);
    }

    private static void warn(Entity rider, String message) {
        if (rider instanceof ServerPlayerEntity player) player.sendMessage(Text.literal(message), true);
    }

    private static void say(Entity rider, String message) {
        if (rider instanceof ServerPlayerEntity player) player.sendMessage(Text.literal(message), false);
    }
}
