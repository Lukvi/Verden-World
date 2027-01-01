package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.DailyRoutine;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.PopulationPolicy;
import io.github.lukvi.verdenworld.core.ShopPolicy;
import io.github.lukvi.verdenworld.core.ShopCatalog;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.TavernSeatEntity;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.world.ShopSpots;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Gente no comércio: quem atende atrás do balcão, clientes que fazem fila e compram,
 * e crianças que brincam nas ruas. Os lugares vêm da planta das cidades ({@link ShopSpots}).
 */
public final class ShopLifeService {
    public static final String KEEPER = "verden_loja";
    public static final String CUSTOMER = "verden_cliente";
    public static final String CHILD = "verden_crianca";
    private static final int REACH = 48;

    private static final class Line {
        final List<UUID> queue = new ArrayList<>();
        final Map<UUID, Long> joined = new HashMap<>();
        long servingSince = -1;
    }

    private static final Map<BlockPos, Line> LINES = new HashMap<>();
    /** Quem acabou de comprar não volta tão cedo. */
    private static final Map<UUID, Long> SERVED = new HashMap<>();

    /** Boatos já contados: jogador, freguês e dia. */
    private static final Set<String> HEARD = new HashSet<>();

    private ShopLifeService() { }

    public static void register() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            TavernNightService.clear();
            TavernLifeService.clear();
            LINES.clear();
            SERVED.clear();
            HEARD.clear();
        });
        ServerTickEvents.END_WORLD_TICK.register(ShopLifeService::tick);
        // Precisa ser registrado antes do mercado, que abre o painel para qualquer vendedor.
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!(entity instanceof VerdenResidentEntity resident)
                    || resident.getCommandTags().stream().noneMatch(tag -> tag.startsWith(KEEPER + ":"))) return ActionResult.PASS;
            if (world.isClient || !(player instanceof ServerPlayerEntity server) || hand != Hand.MAIN_HAND)
                return ActionResult.SUCCESS;
            // Agachado é para conversar, não para comprar: comerciante também faz amizade.
            if (server.isSneaking()) ResidentDialogueService.open(server, resident);
            else ShopTradeService.open(server, resident, "");
            return ActionResult.SUCCESS;
        });
        // Brigas e batedor de carteira.
        TavernLifeService.register();
        // Quem joga dados e quem pede ajuda; e o boato de quem está bebendo, na primeira conversa do dia.
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!(entity instanceof VerdenResidentEntity resident) || hand != Hand.MAIN_HAND) return ActionResult.PASS;
            if (resident.getCommandTags().stream().anyMatch(tag -> tag.startsWith(ShopTradeService.ROLE))) {
                if (player instanceof ServerPlayerEntity server) {
                    if (server.isSneaking()) ResidentDialogueService.open(server, resident);
                    else ShopTradeService.open(server, resident, "");
                }
                return ActionResult.SUCCESS;
            }
            if (!(player instanceof ServerPlayerEntity server) || !player.getMainHandStack().isEmpty()
                    || player.isSneaking() || !TavernNightService.seated(resident.getUuid())) return ActionResult.PASS;
            long day = server.getServerWorld().getServer().getOverworld().getTimeOfDay() / 24000L;
            if (!HEARD.add(server.getUuid() + ":" + resident.getUuid() + ":" + day)) return ActionResult.PASS;
            server.sendMessage(Text.literal(resident.getGivenName() + ": "
                    + ShopTradeService.rumor(server, resident.getBlockPos(), "", resident.getUuid().hashCode())), false);
            return ActionResult.SUCCESS;
        });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
                !entity.getCommandTags().contains(CHILD) || source.isOf(DamageTypes.OUT_OF_WORLD)
                        || source.isOf(DamageTypes.GENERIC_KILL));
    }

    private static void tick(ServerWorld world) {
        long now = world.getTime();
        if (now % 10 != 0 || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)
                || world.getServer().getOverworld() != world) return;
        int minute = DailyRoutine.minuteOfDay(world.getTimeOfDay());
        var terrain = VerdenWorldMod.terrain();
        Set<BlockPos> seen = new HashSet<>();
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator()) continue;
            for (Location town : terrain.locations) {
                if (town.pending || !town.isSettlement()) continue;
                double reach = PopulationPolicy.extent(town.isCapital(), town.kind) + ShopPolicy.SPREAD + REACH;
                if (Math.abs(player.getX() - town.x) > reach || Math.abs(player.getZ() - town.z) > reach) continue;
                for (ShopSpots.Shop shop : ShopSpots.of(terrain, town.id)) {
                    BlockPos counter = new BlockPos(shop.attendant().x(), shop.attendant().y(), shop.attendant().z());
                    if (!counter.isWithinDistance(player.getPos(), REACH) || !seen.add(counter)) continue;
                    if (!world.isChunkLoaded(counter)) continue;
                    run(world, town, shop, counter, minute, now);
                }
                if (now % 200 == 0) children(world, town, player, minute);
            }
        }
        // Lojas que ficaram longe desfazem a fila.
        LINES.entrySet().removeIf(entry -> {
            if (seen.contains(entry.getKey())) return false;
            for (UUID id : entry.getValue().queue)
                if (world.getEntity(id) != null) release(world.getEntity(id));
            return true;
        });
        TavernNightService.forget(world, seen);
        TavernLifeService.forget(seen);
        if (now % 1200 == 0) SERVED.values().removeIf(until -> until < now);
    }

    static void release(net.minecraft.entity.Entity entity) {
        entity.getCommandTags().removeIf(tag -> tag.startsWith(CUSTOMER));
    }

    static boolean standable(ServerWorld world, BlockPos feet) {
        return world.getBlockState(feet).getCollisionShape(world, feet).isEmpty()
                && world.getBlockState(feet.up()).getCollisionShape(world, feet.up()).isEmpty()
                && !world.getBlockState(feet.down()).getCollisionShape(world, feet.down()).isEmpty();
    }

    private static void run(ServerWorld world, Location town, ShopSpots.Shop shop, BlockPos counter,
                            int minute, long now) {
        String use = shop.use().name();
        String tag = KEEPER + ":" + counter.asLong();
        List<? extends VerdenResidentEntity> keepers = world.getEntitiesByType(VerdenWorldMod.RESIDENT,
                new Box(counter).expand(3.0), r -> r.isAlive() && r.getCommandTags().contains(tag));
        boolean open = ShopPolicy.open(use, minute);
        for (int i = open ? 1 : 0; i < keepers.size(); i++) keepers.get(i).discard();
        VerdenResidentEntity keeper = open && !keepers.isEmpty() ? keepers.get(0) : null;
        // Cidades geradas antes das lojas novas não têm balcão: ali não nasce ninguém.
        if (open && keeper == null && standable(world, counter)) keeper = hire(world, town, shop, counter, tag);

        if (keeper != null && keeper.getCommandTags().stream().noneMatch(t -> t.startsWith(ShopTradeService.TOWN))) {
            keeper.addCommandTag(ShopTradeService.TOWN + town.id);
            keeper.addCommandTag(ShopTradeService.TRADE + ShopCatalog.trade(use, shop.trade(), shop.sign()));
            keeper.addCommandTag(ShopTradeService.SIGN + (shop.sign().isEmpty()
                    ? use.equals("BAKERY") ? "Padaria" : "Loja" : shop.sign().replace('|', ' ')));
            if (use.equals("TAVERN") || use.equals("INN")) keeper.addCommandTag(ShopTradeService.TAVERN);
        }
        if (use.equals("TAVERN") || use.equals("INN")) {
            TavernNightService.run(world, town, shop, counter, minute, now);
            TavernLifeService.run(world, shop, counter, keeper, minute, now);
        }

        Line line = LINES.computeIfAbsent(counter, key -> new Line());
        // Quem sumiu, entrou num grupo ou cansou de esperar sai da fila.
        line.queue.removeIf(id -> {
            if (world.getEntity(id) instanceof VerdenResidentEntity resident && resident.isAlive()
                    && !PartyService.inParty(resident) && ShopPolicy.open(use, minute)
                    && now - line.joined.getOrDefault(id, now) < ShopPolicy.PATIENCE_TICKS) return false;
            if (world.getEntity(id) != null) release(world.getEntity(id));
            line.joined.remove(id);
            SERVED.put(id, now + ShopPolicy.RETURN_TICKS);
            return true;
        });
        if (TavernLifeService.brawling(counter)) {
            // A fila se desfaz: quem quiser que entre na briga.
            for (UUID id : line.queue)
                if (world.getEntity(id) != null) release(world.getEntity(id));
            line.queue.clear();
            line.joined.clear();
            return;
        }
        if (keeper == null || shop.queue().isEmpty()) return;

        int wanted = Math.min(shop.queue().size(),
                ShopPolicy.customers(use, minute, Long.hashCode(counter.asLong())));
        if (line.queue.size() < wanted && now % 40 == 0) recruit(world, shop, counter, line, now);

        for (int i = 0; i < line.queue.size(); i++) {
            if (!(world.getEntity(line.queue.get(i)) instanceof VerdenResidentEntity customer)) continue;
            var spot = shop.queue().get(i);
            double dx = customer.getX() - spot.x() - 0.5, dz = customer.getZ() - spot.z() - 0.5;
            // Só a distância no chão: a calçada pode ficar um degrau acima ou abaixo da soleira.
            if (dx * dx + dz * dz > 0.8 || Math.abs(customer.getY() - spot.y()) > 1.6) {
                walk(customer, spot.x(), spot.y(), spot.z(), 0.6);
                if (i == 0) line.servingSince = -1;
                continue;
            }
            customer.getNavigation().stop();
            customer.getBrain().forget(MemoryModuleType.WALK_TARGET);
            customer.getLookControl().lookAt(counter.getX() + 0.5, counter.getY() + 1.5, counter.getZ() + 0.5);
            if (i != 0) continue;
            keeper.getLookControl().lookAt(customer, 30.0F, 30.0F);
            if (line.servingSince < 0) line.servingSince = now;
            if (now - line.servingSince < ShopPolicy.SERVE_TICKS) continue;
            keeper.swingHand(Hand.MAIN_HAND);
            customer.swingHand(Hand.MAIN_HAND);
            world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, customer.getX(), customer.getY() + 2.0,
                    customer.getZ(), 6, 0.3, 0.2, 0.3, 0.0);
            world.playSound(null, counter, SoundEvents.ENTITY_VILLAGER_TRADE, SoundCategory.NEUTRAL, 0.5F, 1.0F);
            line.queue.remove(0);
            line.joined.remove(customer.getUuid());
            line.servingSince = -1;
            release(customer);
            SERVED.put(customer.getUuid(), now + ShopPolicy.RETURN_TICKS);
            var street = shop.queue().get(shop.queue().size() - 1);
            walk(customer, street.x(), street.y(), street.z(), 0.6);
            break;
        }
    }

    static void walk(VerdenResidentEntity resident, int x, int y, int z, double speed) {
        resident.getBrain().forget(MemoryModuleType.WALK_TARGET);
        resident.getNavigation().startMovingTo(x + 0.5, y, z + 0.5, speed);
    }

    private static void recruit(ServerWorld world, ShopSpots.Shop shop, BlockPos counter, Line line, long now) {
        var street = shop.queue().get(shop.queue().size() - 1);
        world.getEntitiesByType(VerdenWorldMod.RESIDENT,
                        new Box(new BlockPos(street.x(), street.y(), street.z())).expand(24.0, 4.0, 24.0),
                        r -> free(r, now)).stream()
                .min(java.util.Comparator.comparingDouble(r -> r.squaredDistanceTo(street.x(), street.y(), street.z())))
                .ifPresent(resident -> {
                    resident.addCommandTag(CUSTOMER);
                    line.queue.add(resident.getUuid());
                    line.joined.put(resident.getUuid(), now);
                });
    }

    static boolean free(VerdenResidentEntity resident, long now) {
        String profile = resident.getProfileId();
        if (!resident.isAlive() || resident.isBaby() || resident.isSleeping() || resident.isAiDisabled()
                || !(profile.startsWith("local") || profile.equals("traveler"))
                || resident.isIntroductionCrowd() || PartyService.inParty(resident)
                || resident.getCommandTags().contains(StreetSceneService.BUSY)
                || RelationshipService.isPartner(resident) || SERVED.getOrDefault(resident.getUuid(), 0L) > now)
            return false;
        // Uma etiqueta que sobrou de antes de reiniciar o servidor não prende ninguém.
        boolean queued = LINES.values().stream().anyMatch(line -> line.queue.contains(resident.getUuid()))
                || TavernNightService.seated(resident.getUuid()) || TavernLifeService.fighting(resident.getUuid());
        if (!queued) {
            release(resident);
            if (resident.getVehicle() instanceof TavernSeatEntity) resident.stopRiding();
        }
        return !queued;
    }

    private static VerdenResidentEntity hire(ServerWorld world, Location town, ShopSpots.Shop shop,
                                             BlockPos counter, String tag) {
        VerdenResidentEntity keeper = VerdenWorldMod.RESIDENT.create(world);
        if (keeper == null) return null;
        keeper.assignProfile(ResidentProfile.MARKET_VENDOR);
        keeper.assignIdentity(town.id);
        keeper.addCommandTag(tag);
        String use = shop.use().name();
        keeper.setCustomName(Text.literal(ShopPolicy.keeper(use, Long.hashCode(counter.asLong()))));
        keeper.setCustomNameVisible(true);
        keeper.setAiDisabled(true);
        keeper.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND, net.minecraft.item.ItemStack.EMPTY);
        keeper.refreshPositionAndAngles(counter.getX() + 0.5, counter.getY(), counter.getZ() + 0.5, shop.yaw(), 0.0F);
        keeper.setHeadYaw(shop.yaw());
        keeper.setBodyYaw(shop.yaw());
        if (world.spawnEntity(keeper)) return keeper;
        keeper.discard();
        return null;
    }

    /** De dia há crianças nas ruas; ao anoitecer elas vão para casa. */
    private static void children(ServerWorld world, Location town, ServerPlayerEntity player, int minute) {
        Box around = player.getBoundingBox().expand(40.0, 12.0, 40.0);
        List<? extends VerdenResidentEntity> near = world.getEntitiesByType(VerdenWorldMod.RESIDENT, around,
                VerdenResidentEntity::isAlive);
        List<VerdenResidentEntity> children = new ArrayList<>();
        List<VerdenResidentEntity> adults = new ArrayList<>();
        for (VerdenResidentEntity resident : near) {
            if (resident.getCommandTags().contains(CHILD)) children.add(resident);
            else if (resident.getProfileId().startsWith("local") && !resident.isAiDisabled()) adults.add(resident);
        }
        if (ShopPolicy.children(3, minute) == 0) {
            for (VerdenResidentEntity child : children)
                if (child.squaredDistanceTo(player) > 12 * 12) child.discard();
            return;
        }
        for (VerdenResidentEntity child : children) {
            child.setBreedingAge(-24000);
            // Pega-pega: corre atrás de outra criança.
            if (children.size() > 1 && child.getRandom().nextBoolean()) {
                VerdenResidentEntity other = children.get(child.getRandom().nextInt(children.size()));
                if (other != child) child.getNavigation().startMovingTo(other, 0.9);
            }
        }
        if (children.size() >= ShopPolicy.children(adults.size(), minute)) return;
        VerdenResidentEntity adult = adults.get(world.getRandom().nextInt(adults.size()));
        if (adult.squaredDistanceTo(player) < 10 * 10) return;
        VerdenResidentEntity child = VerdenWorldMod.RESIDENT.create(world);
        if (child == null) return;
        child.assignProfile(ResidentProfile.ambientLocal(town.id, child.getUuid().hashCode() & 0x7fffffff));
        child.assignIdentity(town.id);
        child.addCommandTag(CHILD);
        child.setBaby(true);
        child.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND, net.minecraft.item.ItemStack.EMPTY);
        child.equipStack(net.minecraft.entity.EquipmentSlot.OFFHAND, net.minecraft.item.ItemStack.EMPTY);
        child.setCustomName(Text.literal("Criança"));
        child.setCustomNameVisible(false);
        child.refreshPositionAndAngles(adult.getX(), adult.getY(), adult.getZ(), adult.getYaw(), 0.0F);
        if (!world.spawnEntity(child)) child.discard();
    }
}
