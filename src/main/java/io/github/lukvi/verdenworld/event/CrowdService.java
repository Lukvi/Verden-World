package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CrowdPolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.PopulationPolicy;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.world.ShopSpots;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Multidão com rotina: perto do jogador, gente vai à feira, ao trabalho, à praça e à taverna
 * conforme a hora. Quem fizer amizade com o jogador deixa de ser figurante e fica no mundo.
 */
public final class CrowdService {
    public static final String CROWD = "verden_multidao";
    private static final int STEP = 20, TOTAL = 40, PER_CYCLE = 3;
    private static final double SEEN = 64.0, HOP = 12.0;
    private static final String[] REMARKS = {"Com licença, com licença.", "Fresquinho hoje!",
            "Se demorar, acaba.", "Depois eu passo na taverna.", "Que movimento!"};

    private static final class Member {
        String town;
        CrowdPolicy.Errand errand;
        BlockPos goal;
        long rest, until;
        UUID leader;
    }

    private static final Map<UUID, Member> MEMBERS = new HashMap<>();
    private static final Map<String, List<ShopSpots.Shop>> SHOPS = new HashMap<>();

    private CrowdService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(CrowdService::tick);
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            // Figurante salvo de outra sessão: o registro é feito antes de ele entrar no mundo.
            if (entity.getCommandTags().contains(CROWD) && !MEMBERS.containsKey(entity.getUuid()))
                world.getServer().execute(entity::discard);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            MEMBERS.clear();
            SHOPS.clear();
        });
    }

    private static void tick(ServerWorld world) {
        long now = world.getTime();
        if (now % STEP != 0 || world.getServer().getOverworld() != world
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        walkAll(world, now);
        if (now % 60 != 0) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator()) continue;
            Location town = town(player.getBlockPos());
            if (town != null) fill(world, player, town, now);
        }
    }

    private static Location town(BlockPos pos) {
        for (Location place : VerdenWorldMod.terrain().locations) {
            if (place.pending || !place.isSettlement()) continue;
            int extent = PopulationPolicy.extent(place.isCapital(), place.kind);
            if (Math.abs(place.x - pos.getX()) <= extent && Math.abs(place.z - pos.getZ()) <= extent) return place;
        }
        return null;
    }

    private static void fill(ServerWorld world, ServerPlayerEntity player, Location town, long now) {
        long near = MEMBERS.keySet().stream().map(world::getEntity)
                .filter(e -> e != null && e.squaredDistanceTo(player) < SEEN * SEEN).count();
        int wanted = CrowdPolicy.size(world.getTimeOfDay(), world.isRaining());
        for (int i = 0; i < PER_CYCLE && near + i < wanted && MEMBERS.size() < TOTAL; i++)
            spawn(world, player, town, now, null);
    }

    /** Surge longe o bastante, de preferência fora do campo de visão. */
    private static void spawn(ServerWorld world, ServerPlayerEntity player, Location town, long now, UUID leader) {
        Vec3d look = player.getRotationVec(1.0F);
        for (int attempt = 0; attempt < 12; attempt++) {
            double angle = world.getRandom().nextDouble() * Math.PI * 2.0;
            double radius = 18.0 + world.getRandom().nextInt(26);
            double dx = Math.cos(angle) * radius, dz = Math.sin(angle) * radius;
            if (radius < 32.0 && dx * look.x + dz * look.z > 0.0) continue;
            BlockPos feet = ground(world, (int) Math.floor(player.getX() + dx), (int) Math.floor(player.getZ() + dz));
            if (feet == null) continue;
            VerdenResidentEntity person = VerdenWorldMod.RESIDENT.create(world);
            if (person == null) return;
            person.assignProfile(ResidentProfile.ambientLocal(town.id, person.getUuid().hashCode() & 0x7fffffff));
            person.assignIdentity(town.id);
            person.addCommandTag(CROWD);
            person.refreshPositionAndAngles(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5,
                    world.getRandom().nextFloat() * 360.0F, 0.0F);
            Member member = new Member();
            member.town = town.id;
            member.leader = leader;
            plan(world, person, member, town, now);
            MEMBERS.put(person.getUuid(), member);
            if (!world.spawnEntity(person)) {
                MEMBERS.remove(person.getUuid());
                return;
            }
            // Alguns andam acompanhados.
            if (leader == null && world.getRandom().nextInt(4) == 0)
                spawn(world, player, town, now, person.getUuid());
            return;
        }
    }

    private static BlockPos ground(ServerWorld world, int x, int z) {
        BlockPos feet = ResidentPopulationService.findSafeStandPosition(world, x, z);
        return feet != null && world.isSkyVisible(feet.up()) ? feet : null;
    }

    /** Escolhe o que a pessoa foi fazer e para onde. */
    private static void plan(ServerWorld world, VerdenResidentEntity person, Member member, Location town,
                             long now) {
        var random = world.getRandom();
        member.errand = CrowdPolicy.errand(world.getTimeOfDay(), random.nextInt(1000));
        member.rest = 0;
        member.until = now + 2400;
        member.goal = null;
        String use = member.errand == CrowdPolicy.Errand.TAVERN ? "TAVERN" : null;
        if (member.errand == CrowdPolicy.Errand.MARKET || use != null) {
            List<ShopSpots.Shop> shops = SHOPS.computeIfAbsent(town.id,
                    id -> ShopSpots.of(VerdenWorldMod.terrain(), id));
            double best = 80.0 * 80.0;
            for (ShopSpots.Shop shop : shops) {
                if (use != null != "TAVERN".equals(shop.use().name()) || shop.queue().isEmpty()) continue;
                var door = shop.queue().get(shop.queue().size() - 1);
                // Entre as próximas, qualquer uma serve: nem todos vão à mesma porta.
                double distance = person.squaredDistanceTo(door.x(), door.y(), door.z()) * (0.5 + random.nextDouble());
                if (distance < best) {
                    best = distance;
                    member.goal = new BlockPos(door.x() + random.nextInt(3) - 1, door.y(), door.z() + random.nextInt(3) - 1);
                }
            }
        }
        if (member.goal == null && member.errand == CrowdPolicy.Errand.SQUARE
                && Math.hypot(town.x - person.getX(), town.z - person.getZ()) < 90.0)
            member.goal = new BlockPos(town.x + random.nextInt(25) - 12, person.getBlockY(),
                    town.z + random.nextInt(25) - 12);
        if (member.goal == null)
            member.goal = person.getBlockPos().add(random.nextInt(49) - 24, 0, random.nextInt(49) - 24);
        ItemStack carried = switch (member.errand) {
            case WORK -> new ItemStack(pick(random.nextInt(4), Items.IRON_SHOVEL, Items.IRON_HOE, Items.IRON_AXE,
                    Items.BUCKET));
            case HOME -> random.nextBoolean() ? new ItemStack(Items.BREAD) : ItemStack.EMPTY;
            default -> ItemStack.EMPTY;
        };
        person.equipStack(EquipmentSlot.MAINHAND, carried);
    }

    private static Item pick(int index, Item... items) {
        return items[index];
    }

    private static void walkAll(ServerWorld world, long now) {
        var each = MEMBERS.entrySet().iterator();
        while (each.hasNext()) {
            var entry = each.next();
            Member member = entry.getValue();
            if (!(world.getEntity(entry.getKey()) instanceof VerdenResidentEntity person) || !person.isAlive()) {
                each.remove();
                continue;
            }
            double nearest = world.getPlayers().stream().mapToDouble(p -> p.squaredDistanceTo(person)).min()
                    .orElse(Double.MAX_VALUE);
            if (befriended(world, person)) {
                person.getCommandTags().remove(CROWD);
                each.remove();
                continue;
            }
            // Some quando não há ninguém olhando, ou quando já fez o que foi fazer em casa.
            boolean home = member.errand == CrowdPolicy.Errand.HOME && member.rest > 0;
            if (nearest > 80.0 * 80.0 || home && nearest > 24.0 * 24.0) {
                each.remove();
                person.discard();
                continue;
            }
            // Numa cena, na fila de uma loja ou conversando: deixa a pessoa em paz.
            if (person.getCommandTags().contains(StreetSceneService.BUSY)
                    || person.getCommandTags().contains(ShopLifeService.CUSTOMER)
                    || world.getPlayers().stream().anyMatch(p -> p.squaredDistanceTo(person) < 4.0)) continue;
            Location town = VerdenWorldMod.terrain().byId.get(member.town);
            if (member.leader != null && world.getEntity(member.leader) instanceof VerdenResidentEntity leader) {
                if (person.squaredDistanceTo(leader) > 6.0)
                    ShopLifeService.walk(person, leader.getBlockX(), leader.getBlockY(), leader.getBlockZ(), 0.6);
                continue;
            }
            double left = Math.hypot(member.goal.getX() + 0.5 - person.getX(), member.goal.getZ() + 0.5 - person.getZ());
            if (member.rest > 0) {
                if (now >= member.rest) plan(world, person, member, town, now);
                else if (member.errand == CrowdPolicy.Errand.WORK && now % 40 == 0) person.swingHand(Hand.MAIN_HAND);
                continue;
            }
            if (left < 3.0 || now > member.until) {
                member.rest = now + 100 + world.getRandom().nextInt(200);
                person.getNavigation().stop();
                if (member.errand == CrowdPolicy.Errand.MARKET) {
                    person.swingHand(Hand.MAIN_HAND);
                    person.equipStack(EquipmentSlot.MAINHAND, new ItemStack(pick(world.getRandom().nextInt(4),
                            Items.BREAD, Items.APPLE, Items.CARROT, Items.COD)));
                }
                if (world.getRandom().nextInt(6) == 0)
                    person.say(REMARKS[world.getRandom().nextInt(REMARKS.length)], 50);
                continue;
            }
            double hop = Math.min(HOP, left) / left;
            int x = (int) Math.floor(person.getX() + (member.goal.getX() + 0.5 - person.getX()) * hop);
            int z = (int) Math.floor(person.getZ() + (member.goal.getZ() + 0.5 - person.getZ()) * hop);
            BlockPos step = ResidentPopulationService.findSafeStandPosition(world, x, z);
            if (step != null) ShopLifeService.walk(person, x, step.getY(), z, 0.55);
            else member.until = Math.min(member.until, now + 100);
        }
    }

    private static boolean befriended(ServerWorld world, VerdenResidentEntity person) {
        PlayerProgressState state = PlayerProgressState.get(world);
        for (ServerPlayerEntity player : world.getPlayers())
            if (state.villagerBond(player.getUuid(), person.getUuid()) != null) return true;
        return false;
    }
}
