package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.DailyRoutine;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.ShopCatalog;
import io.github.lukvi.verdenworld.core.ShopPolicy;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.TavernSeatEntity;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.world.ShopSpots;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** À noite as tavernas enchem: um bardo toca e a gente senta nas banquetas. */
final class TavernNightService {
    private static final String BARD = "verden_bardo:";
    private static final int STAY_TICKS = 2400;
    /** Uma toada própria, em semitons de bloco musical; -1 é pausa. */
    private static final int[] TUNE = {6, 10, 13, 10, 11, 13, 15, -1, 13, 11, 10, 8, 10, 6, 6, -1,
            6, 10, 13, 18, 15, 13, 11, -1, 13, 10, 11, 8, 6, -1, -1, -1};

    private static final class Table {
        final Map<UUID, BlockPos> patrons = new HashMap<>();
        final Map<UUID, Long> since = new HashMap<>();
        /** Banquetas do salão; as duas primeiras ficam para quem joga dados e quem pede ajuda. */
        List<BlockPos> stools;
    }

    private static final Map<BlockPos, Table> TABLES = new HashMap<>();

    private TavernNightService() { }

    static void clear() {
        TABLES.clear();
    }

    static boolean seated(UUID resident) {
        return TABLES.values().stream().anyMatch(table -> table.patrons.containsKey(resident));
    }

    /** Fregueses desta casa, sentados ou a caminho da banqueta. */
    static Set<UUID> patrons(BlockPos counter) {
        Table table = TABLES.get(counter);
        return table == null ? Set.of() : table.patrons.keySet();
    }

    static void forget(ServerWorld world, Set<BlockPos> seen) {
        TABLES.entrySet().removeIf(entry -> {
            if (seen.contains(entry.getKey())) return false;
            for (UUID id : List.copyOf(entry.getValue().patrons.keySet())) stand(world, id);
            return true;
        });
    }

    private static boolean night(int minute) {
        return minute >= 18 * 60 || minute < 2 * 60;
    }

    static void run(ServerWorld world, Location town, ShopSpots.Shop shop, BlockPos counter, int minute, long now) {
        boolean night = night(minute);
        bard(world, town, shop, counter, night, now);
        Table table = TABLES.computeIfAbsent(counter, key -> new Table());
        table.patrons.keySet().removeIf(id -> {
            if (world.getEntity(id) instanceof VerdenResidentEntity resident && resident.isAlive() && night
                    && !PartyService.inParty(resident) && now - table.since.getOrDefault(id, now) < STAY_TICKS)
                return false;
            stand(world, id);
            table.since.remove(id);
            return true;
        });
        if (table.stools == null && now % 40 == 0) table.stools = stools(world, counter);
        if (table.stools == null) return;
        regular(world, town, shop, counter, table.stools, 0, "dados", "joga dados", true, now);
        regular(world, town, shop, counter, table.stools, 1, "pedido", "precisa de ajuda", true, now);
        // O encapuzado fica com a banqueta do canto, nas noites em que aparece.
        boolean dealer = table.stools.size() > 3 && TavernLifeService.dealerHere(world, counter);
        regular(world, town, shop, counter, table.stools, table.stools.size() - 1, "contrabando", "sussurra",
                dealer, now);
        // Em dia de briga ninguém senta.
        if (!night || TavernLifeService.brawling(counter)) return;

        int wanted = Math.min(table.stools.size() - (dealer ? 3 : 2), 3 + Math.floorMod(counter.hashCode(), 4));
        if (table.patrons.size() < wanted && now % 60 == 0) invite(world, counter, table, dealer, now);

        table.patrons.forEach((id, stool) -> {
            if (!(world.getEntity(id) instanceof VerdenResidentEntity patron)) return;
            if (patron.getVehicle() instanceof TavernSeatEntity) {
                // De vez em quando um gole.
                if (world.getRandom().nextInt(16) == 0) patron.swingHand(Hand.MAIN_HAND);
                return;
            }
            if (patron.squaredDistanceTo(stool.toCenterPos()) > 4.0) {
                ShopLifeService.walk(patron, stool.getX(), stool.getY(), stool.getZ(), 0.6);
                return;
            }
            sit(world, patron, stool);
        });
    }

    static void sit(ServerWorld world, VerdenResidentEntity resident, BlockPos stool) {
        TavernSeatEntity seat = VerdenWorldMod.TAVERN_SEAT.create(world);
        if (seat == null) return;
        // O morador não tem o recuo de montaria do jogador: o assento fica mais baixo para não flutuar.
        seat.refreshPositionAndAngles(stool.getX() + 0.5, stool.getY() + 0.15, stool.getZ() + 0.5,
                resident.getYaw(), 0.0F);
        if (world.spawnEntity(seat) && !resident.startRiding(seat, true)) seat.discard();
    }

    /** Quem está sempre na mesma banqueta enquanto a casa está aberta. */
    private static void regular(ServerWorld world, Location town, ShopSpots.Shop shop, BlockPos counter,
                                List<BlockPos> stools, int index, String role, String does, boolean present,
                                long now) {
        String tag = ShopTradeService.ROLE + role;
        String house = ShopTradeService.HOUSE + counter.asLong();
        var people = world.getEntitiesByType(VerdenWorldMod.RESIDENT, new Box(counter).expand(12.0, 3.0, 12.0),
                r -> r.isAlive() && r.getCommandTags().contains(tag) && r.getCommandTags().contains(house));
        boolean open = present && ShopPolicy.open(shop.use().name(), DailyRoutine.minuteOfDay(world.getTimeOfDay()))
                && index < stools.size();
        for (int i = open ? 1 : 0; i < people.size(); i++) people.get(i).discard();
        if (!open) return;
        BlockPos stool = stools.get(index);
        if (!people.isEmpty()) {
            if (!(people.get(0).getVehicle() instanceof TavernSeatEntity)) sit(world, people.get(0), stool);
            return;
        }
        if (now % 100 != 0) return;
        VerdenResidentEntity person = VerdenWorldMod.RESIDENT.create(world);
        if (person == null) return;
        int seed = counter.hashCode() * 7 + index * 13;
        person.assignProfile(ResidentProfile.ambientLocal(town.id, Math.floorMod(seed, 1000)));
        person.assignIdentity(town.id);
        person.addCommandTag(tag);
        person.addCommandTag(house);
        person.addCommandTag(ShopTradeService.TOWN + town.id);
        person.addCommandTag(ShopTradeService.TRADE + ShopCatalog.trade(shop.use().name(), shop.trade(), shop.sign()));
        person.addCommandTag(ShopTradeService.SIGN + shop.sign().replace('|', ' '));
        if (role.equals("contrabando")) person.setInvulnerable(true);
        person.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        String name = ShopPolicy.keeper("SHOP", seed);
        person.setCustomName(Text.literal((role.equals("contrabando") ? "Encapuzado"
                : name.substring(0, name.indexOf(','))) + " · " + does));
        person.setCustomNameVisible(true);
        person.setAiDisabled(true);
        person.refreshPositionAndAngles(stool.getX() + 0.5, stool.getY() + 0.75, stool.getZ() + 0.5,
                shop.yaw(), 0.0F);
        if (!world.spawnEntity(person)) {
            person.discard();
            return;
        }
        sit(world, person, stool);
    }

    private static void stand(ServerWorld world, UUID id) {
        if (!(world.getEntity(id) instanceof VerdenResidentEntity resident)) return;
        if (resident.getVehicle() instanceof TavernSeatEntity) resident.stopRiding();
        ShopLifeService.release(resident);
    }

    /** As banquetas do salão: entre o balcão e a porta desta casa. */
    private static List<BlockPos> stools(ServerWorld world, BlockPos counter) {
        List<BlockPos> stools = new ArrayList<>();
        for (BlockPos pos : BlockPos.iterate(counter.add(-9, 0, -9), counter.add(9, 0, 9)))
            // Só as do salão: as mesas da calçada ficam fora, sem teto.
            if (world.getBlockState(pos).isOf(VerdenWorldMod.TAVERN_STOOL) && !world.isSkyVisible(pos.up()))
                stools.add(pos.toImmutable());
        return stools;
    }

    private static void invite(ServerWorld world, BlockPos counter, Table table, boolean dealer, long now) {
        List<BlockPos> empty = new ArrayList<>(table.stools);
        if (empty.size() <= 2) return;
        if (dealer) empty.remove(empty.size() - 1);
        empty.subList(0, 2).clear();
        empty.removeAll(table.patrons.values());
        empty.removeIf(stool -> !world.getOtherEntities(null, new Box(stool).expand(0.0, 0.5, 0.0),
                entity -> entity instanceof TavernSeatEntity && entity.hasPassengers()).isEmpty());
        if (empty.isEmpty()) return;
        world.getEntitiesByType(VerdenWorldMod.RESIDENT, new Box(counter).expand(32.0, 4.0, 32.0),
                        resident -> ShopLifeService.free(resident, now) && !resident.hasVehicle()).stream()
                .findAny().ifPresent(resident -> {
                    BlockPos stool = empty.get(world.getRandom().nextInt(empty.size()));
                    resident.addCommandTag(ShopLifeService.CUSTOMER);
                    table.patrons.put(resident.getUuid(), stool);
                    table.since.put(resident.getUuid(), now);
                });
    }

    private static void bard(ServerWorld world, Location town, ShopSpots.Shop shop, BlockPos counter,
                             boolean night, long now) {
        String tag = BARD + counter.asLong();
        var bards = world.getEntitiesByType(VerdenWorldMod.RESIDENT, new Box(counter).expand(10.0, 3.0, 10.0),
                r -> r.isAlive() && r.getCommandTags().contains(tag));
        for (int i = night ? 1 : 0; i < bards.size(); i++) bards.get(i).discard();
        if (!night) return;
        if (bards.isEmpty()) {
            if (now % 100 == 0) hire(world, town, shop, counter, tag);
            return;
        }
        VerdenResidentEntity bard = bards.get(0);
        int note = TUNE[(int) (now / 10 % TUNE.length)];
        if (note < 0) return;
        world.playSound(null, bard.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_GUITAR.value(), SoundCategory.RECORDS,
                0.7F, (float) Math.pow(2.0, (note - 12) / 12.0));
        bard.swingHand(Hand.MAIN_HAND);
        if (now % 30 == 0) world.spawnParticles(ParticleTypes.NOTE, bard.getX(), bard.getY() + 2.3, bard.getZ(),
                1, 0.3, 0.1, 0.3, 1.0);
    }

    private static void hire(ServerWorld world, Location town, ShopSpots.Shop shop, BlockPos counter, String tag) {
        if (shop.queue().isEmpty()) return;
        var middle = shop.queue().get(Math.min(2, shop.queue().size() - 1));
        boolean alongX = shop.yaw() == 0.0F || shop.yaw() == 180.0F;
        for (int side : new int[]{4, -4, 3, -3, 5, -5}) {
            BlockPos at = new BlockPos(middle.x() + (alongX ? side : 0), middle.y(), middle.z() + (alongX ? 0 : side));
            if (!ShopLifeService.standable(world, at)
                    || world.getBlockState(at.down()).isOf(VerdenWorldMod.TAVERN_STOOL)) continue;
            VerdenResidentEntity bard = VerdenWorldMod.RESIDENT.create(world);
            if (bard == null) return;
            bard.assignProfile(ResidentProfile.ambientLocal(town.id, Math.floorMod(counter.hashCode(), 1000)));
            bard.assignIdentity(town.id);
            bard.addCommandTag(tag);
            bard.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            String keeper = ShopPolicy.keeper("SHOP", counter.hashCode() * 31);
            bard.setCustomName(Text.literal(keeper.substring(0, keeper.indexOf(',')) + " · música"));
            bard.setCustomNameVisible(true);
            bard.setAiDisabled(true);
            bard.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, shop.yaw(), 0.0F);
            bard.setHeadYaw(shop.yaw());
            bard.setBodyYaw(shop.yaw());
            if (!world.spawnEntity(bard)) bard.discard();
            return;
        }
    }
}
