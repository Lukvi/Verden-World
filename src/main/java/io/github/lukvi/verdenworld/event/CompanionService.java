package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CompanionPolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.SettlementLore;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.network.VerdenJournalPayload;
import io.github.lukvi.verdenworld.player.CompanionState;
import io.github.lukvi.verdenworld.world.RealEstate;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.WalkTarget;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** O companheiro de viagem: segue, espera, comenta os lugares e conversa. */
public final class CompanionService {
    /** Prefixo dos pedidos vindos da conversa com o companheiro. */
    public static final String PREFIX = "companhia:";
    private static final String TAG = "verden_companheiro:";
    private static final long IDLE_TICKS = 6000;

    private static final List<Entity> STALE = new ArrayList<>();
    private static final Map<UUID, Set<String>> SEEN = new HashMap<>();
    private static final Map<UUID, Long> NEXT_IDLE = new HashMap<>();

    private CompanionService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(CompanionService::tick);
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            UUID owner = owner(entity);
            if (owner == null) return;
            CompanionState.Bond bond = CompanionState.get(world).of(owner);
            // Sobra de quando o companheiro foi chamado de novo: some no próximo passo.
            if (bond == null || !bond.entity().equals(entity.getUuid())) STALE.add(entity);
        });
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (hand != Hand.MAIN_HAND || !(player instanceof ServerPlayerEntity server)) return ActionResult.PASS;
            UUID owner = owner(entity);
            if (owner == null) return ActionResult.PASS;
            if (owner.equals(server.getUuid())) open(server);
            else server.sendMessage(Text.literal("Essa pessoa já está acompanhando outro viajante."), true);
            return ActionResult.SUCCESS;
        });
    }

    private static UUID owner(Entity entity) {
        if (!(entity instanceof VerdenResidentEntity)) return null;
        for (String tag : entity.getCommandTags()) {
            if (!tag.startsWith(TAG)) continue;
            try {
                return UUID.fromString(tag.substring(TAG.length()));
            } catch (IllegalArgumentException invalid) {
                return null;
            }
        }
        return null;
    }

    static boolean isCompanion(Entity entity) {
        return owner(entity) != null;
    }

    static CompanionPolicy.Companion of(ServerPlayerEntity player) {
        CompanionState.Bond bond = CompanionState.get(player.getServerWorld()).of(player.getUuid());
        return bond == null ? null : CompanionPolicy.ALL.get(Math.floorMod(bond.who(), CompanionPolicy.ALL.size()));
    }

    static void hire(ServerPlayerEntity player, String index) {
        if (of(player) != null || index.length() != 1) return;
        int who = index.charAt(0) - '0';
        if (who < 0 || who >= CompanionPolicy.ALL.size()) return;
        int cost = player.isCreative() ? 0 : CompanionPolicy.HIRE_PRICE;
        if (FastTravelService.money(player) < cost) {
            player.sendMessage(Text.literal("Custa " + cost + " Mønters."), false);
            return;
        }
        if (!spawn(player, who)) {
            player.sendMessage(Text.literal("Não há espaço aqui. Tente num lugar mais aberto."), false);
            return;
        }
        if (cost > 0) FastTravelService.pay(player, cost);
        say(player, CompanionPolicy.ALL.get(who).greeting());
    }

    /** Traz o companheiro de volta para junto do jogador, se ele se perdeu. */
    static void call(ServerPlayerEntity player) {
        CompanionState state = CompanionState.get(player.getServerWorld());
        CompanionState.Bond bond = state.of(player.getUuid());
        if (bond == null) return;
        Entity old = player.getServerWorld().getEntity(bond.entity());
        if (spawn(player, bond.who())) {
            if (old != null) old.discard();
            say(player, of(player).follow());
        }
    }

    private static boolean spawn(ServerPlayerEntity player, int who) {
        ServerWorld world = player.getServerWorld();
        if (world.getRegistryKey() != World.OVERWORLD) return false;
        BlockPos spot = spotNear(world, player.getBlockPos());
        VerdenResidentEntity body = spot == null ? null : VerdenWorldMod.RESIDENT.create(world);
        if (body == null) return false;
        CompanionPolicy.Companion companion = CompanionPolicy.ALL.get(who);
        body.assignProfile(ResidentProfile.TRAVELER);
        body.setCustomName(Text.literal(companion.name() + ", " + companion.trade()));
        body.setCustomNameVisible(true);
        body.setInvulnerable(true);
        body.addCommandTag(TAG + player.getUuid());
        body.refreshPositionAndAngles(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, player.getYaw(), 0.0F);
        CompanionState state = CompanionState.get(world);
        CompanionState.Bond before = state.of(player.getUuid());
        // O vínculo vem antes do spawn para o corpo novo não ser tomado por sobra.
        state.set(player.getUuid(), new CompanionState.Bond(who, body.getUuid(), false));
        if (world.spawnEntity(body)) return true;
        state.set(player.getUuid(), before);
        return false;
    }

    /** Chão firme e dois blocos livres perto do jogador. */
    static BlockPos spotNear(ServerWorld world, BlockPos center) {
        for (int radius = 2; radius >= 1; radius--)
            for (int dx = -radius; dx <= radius; dx++)
                for (int dz = -radius; dz <= radius; dz++)
                    for (int dy = 0; dy >= -2; dy--) {
                        if (dx == 0 && dz == 0) continue;
                        BlockPos feet = center.add(dx, dy, dz);
                        if (world.getBlockState(feet).getCollisionShape(world, feet).isEmpty()
                                && world.getBlockState(feet.up()).getCollisionShape(world, feet.up()).isEmpty()
                                && world.getFluidState(feet).isEmpty()
                                && ResidentPopulationService.isSafeResidentGround(world, feet.down())) return feet;
                    }
        return null;
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 10L != 3L || world.getRegistryKey() != World.OVERWORLD) return;
        STALE.forEach(Entity::discard);
        STALE.clear();
        CompanionState state = CompanionState.get(world);
        for (ServerPlayerEntity player : world.getPlayers()) {
            CompanionState.Bond bond = state.of(player.getUuid());
            if (bond == null || player.isSpectator()) continue;
            Entity body = world.getEntity(bond.entity());
            if (body instanceof VerdenResidentEntity companion && companion.isAlive()) {
                follow(world, player, companion, bond.waiting());
                if (companion.squaredDistanceTo(player) < 400) comment(world, player);
            } else if (!bond.waiting() && world.getTime() % 100L == 3L && player.isOnGround()) {
                // Ficou para trás num trecho descarregado, por exemplo depois da diligência.
                spawn(player, bond.who());
            }
        }
    }

    private static void follow(ServerWorld world, ServerPlayerEntity player, VerdenResidentEntity companion,
                               boolean waiting) {
        if (companion.isSleeping() && !waiting) companion.wakeUp();
        if (waiting) {
            companion.getBrain().forget(MemoryModuleType.WALK_TARGET);
            companion.getNavigation().stop();
            return;
        }
        double distance = companion.squaredDistanceTo(player);
        if (distance > 24 * 24 && player.isOnGround()) {
            BlockPos spot = spotNear(world, player.getBlockPos());
            if (spot != null) companion.refreshPositionAndAngles(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5,
                    player.getYaw(), 0.0F);
        } else if (distance > 16) {
            companion.getBrain().remember(MemoryModuleType.WALK_TARGET, new WalkTarget(player, 0.8F, 2));
        }
    }

    private static Location placeAt(ServerWorld world, ServerPlayerEntity player) {
        if (!(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return null;
        for (Location location : VerdenWorldMod.terrain().locations) {
            if (location.pending || !(location.isSettlement() || "intersecao_rios".equals(location.id))) continue;
            if (Math.hypot(location.x - player.getX(), location.z - player.getZ()) <= RealEstate.radius(location))
                return location;
        }
        return null;
    }

    private static void comment(ServerWorld world, ServerPlayerEntity player) {
        CompanionPolicy.Companion companion = of(player);
        Location place = placeAt(world, player);
        if (place != null && SEEN.computeIfAbsent(player.getUuid(), id -> new HashSet<>()).add(place.id)) {
            say(player, companion.arrival() + " " + knowledge(companion, place, world.random.nextInt(8)));
            NEXT_IDLE.put(player.getUuid(), world.getTime() + IDLE_TICKS);
            return;
        }
        long next = NEXT_IDLE.computeIfAbsent(player.getUuid(), id -> world.getTime() + IDLE_TICKS);
        if (world.getTime() < next) return;
        say(player, CompanionPolicy.idle(companion, world.getTimeOfDay(), world.isRaining(), world.random.nextInt(8)));
        NEXT_IDLE.put(player.getUuid(), world.getTime() + IDLE_TICKS + world.random.nextInt(2400));
    }

    private static String knowledge(CompanionPolicy.Companion companion, Location place, int turn) {
        return SettlementLore.hasBookLore(place.id) ? SettlementLore.about(place.id, turn) : companion.unknown();
    }

    private static void open(ServerPlayerEntity player) {
        CompanionState.Bond bond = CompanionState.get(player.getServerWorld()).of(player.getUuid());
        if (bond == null) return;
        CompanionPolicy.Companion companion = of(player);
        NbtCompound data = new NbtCompound();
        data.putString("screen", "companhia");
        data.putString("title", companion.name() + ", " + companion.trade());
        data.putString("subtitle", bond.waiting() ? "Esperando por você" : "Acompanhando você");
        NbtList rows = new NbtList();
        rows.add(row(bond.waiting() ? "Venha comigo." : "Espere aqui.", bond.waiting() ? "seguir" : "esperar"));
        rows.add(row("O que você sabe deste lugar?", "lugar"));
        rows.add(row("Podemos nos despedir.", "dispensar"));
        data.put("rows", rows);
        ServerPlayNetworking.send(player, new VerdenJournalPayload(data));
    }

    private static NbtCompound row(String text, String action) {
        NbtCompound row = new NbtCompound();
        row.putString("text", text);
        row.putString("info", "");
        row.putString("detail", text);
        row.putString("request", PREFIX + action);
        row.putString("action", "Dizer");
        row.putInt("color", 0xFFF0EEE8);
        row.putBoolean("close", true);
        return row;
    }

    static void handle(ServerPlayerEntity player, String request) {
        ServerWorld world = player.getServerWorld();
        CompanionState state = CompanionState.get(world);
        CompanionState.Bond bond = state.of(player.getUuid());
        if (bond == null) return;
        Entity body = world.getEntity(bond.entity());
        if (body == null || player.squaredDistanceTo(body) > 64) return;
        command(player, request.substring(PREFIX.length()));
    }

    /** As mesmas ordens, dadas pela conversa ou pela tela do grupo. */
    static void command(ServerPlayerEntity player, String action) {
        ServerWorld world = player.getServerWorld();
        CompanionState state = CompanionState.get(world);
        CompanionState.Bond bond = state.of(player.getUuid());
        if (bond == null) return;
        Entity body = world.getEntity(bond.entity());
        CompanionPolicy.Companion companion = of(player);
        switch (action) {
            case "esperar" -> {
                state.set(player.getUuid(), new CompanionState.Bond(bond.who(), bond.entity(), true));
                say(player, companion.stay());
            }
            case "seguir" -> {
                state.set(player.getUuid(), new CompanionState.Bond(bond.who(), bond.entity(), false));
                say(player, companion.follow());
            }
            case "lugar" -> {
                Location place = placeAt(world, player);
                say(player, place == null ? "Aqui é só estrada e mato." : knowledge(companion, place, world.random.nextInt(8)));
            }
            case "dispensar" -> {
                say(player, companion.farewell());
                state.set(player.getUuid(), null);
                // Se o corpo estiver longe, a sobra some quando carregar.
                if (body != null) body.discard();
            }
            default -> { }
        }
    }

    private static void say(ServerPlayerEntity player, String line) {
        CompanionPolicy.Companion companion = of(player);
        if (companion == null) return;
        player.sendMessage(Text.literal(companion.name() + ": ").formatted(Formatting.GOLD)
                .append(Text.literal(line).formatted(Formatting.WHITE)), false);
    }
}
