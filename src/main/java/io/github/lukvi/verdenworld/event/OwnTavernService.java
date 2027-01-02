package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.DailyRoutine;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.OwnTavernPolicy;
import io.github.lukvi.verdenworld.core.PropertyPolicy;
import io.github.lukvi.verdenworld.core.RegularPolicy;
import io.github.lukvi.verdenworld.core.RumorPolicy;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.player.OwnTavernState;
import io.github.lukvi.verdenworld.event.ParcelService.Goal;
import io.github.lukvi.verdenworld.player.PropertyState;
import io.github.lukvi.verdenworld.player.StampState;
import io.github.lukvi.verdenworld.world.RealEstate;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.WrittenBookContentComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.RawFilteredPair;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * A taverna do jogador. Com a tabuleta posta numa casa própria, fregueses entram de dia e de noite,
 * pedem um prato e pagam quando o dono os serve. É opcional: sem o dono por perto, nada acontece.
 */
public final class OwnTavernService {
    static final String GUEST = "verden_meu_fregues";
    /** A que distância do balcão o dono precisa estar para a casa receber gente. */
    private static final double NEAR = 24.0;
    private static final int WALK_LIMIT = 20 * 15, LEAVE = 20 * 6;

    private static final class Guest {
        VerdenResidentEntity body;
        OwnTavernPolicy.Dish dish;
        BlockPos seat;
        int age, waited, leaving, note;
        boolean seated, bard;
        RegularPolicy.Regular regular;
    }

    private static final class Room {
        final List<Guest> guests = new ArrayList<>();
        int next = 60;
    }

    private static final Map<UUID, Room> ROOMS = new HashMap<>();

    public static final Item SIGN = new Item(new Item.Settings().maxCount(1)) {
        @Override
        public ActionResult useOnBlock(ItemUsageContext context) {
            if (context.getWorld().isClient) return ActionResult.SUCCESS;
            if (!(context.getPlayer() instanceof ServerPlayerEntity player)) return ActionResult.PASS;
            if (context.getSide() != Direction.UP) {
                say(player, "Ponha a tabuleta no chão, onde ficará o balcão.", Formatting.GRAY);
                return ActionResult.FAIL;
            }
            place(player, context.getBlockPos().up());
            return ActionResult.SUCCESS;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, net.minecraft.entity.player.PlayerEntity user, Hand hand) {
            if (user instanceof ServerPlayerEntity player) report(player, hand);
            return TypedActionResult.success(user.getStackInHand(hand), world.isClient());
        }
    };

    private OwnTavernService() { }

    public static void register() {
        Registry.register(Registries.ITEM, VerdenWorldMod.id("tabuleta_taverna"), SIGN);
        ServerTickEvents.END_WORLD_TICK.register(OwnTavernService::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ROOMS.clear());
        // Freguês salvo com o chunk não está mais em sala nenhuma: vai embora.
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity.getCommandTags().contains(GUEST) && guest(entity) == null) entity.discard();
        });
        UseEntityCallback.EVENT.register((player, world, hand, target, hit) -> {
            if (!target.getCommandTags().contains(GUEST)) return ActionResult.PASS;
            if (!world.isClient && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity server)
                serve(server, target);
            return ActionResult.SUCCESS;
        });
    }

    private static Guest guest(net.minecraft.entity.Entity entity) {
        for (Room room : ROOMS.values())
            for (Guest guest : room.guests)
                if (guest.body == entity) return guest;
        return null;
    }

    static void place(ServerPlayerEntity player, BlockPos counter) {
        ServerWorld world = player.getServerWorld();
        PropertyState.Property home = PropertyState.get(world).at(counter);
        if (world.getRegistryKey() != World.OVERWORLD || home == null || !home.owner().equals(player.getUuid())) {
            say(player, "Só dá para abrir taverna dentro de uma casa ou lote seu. Veja as ofertas no diário.",
                    Formatting.GRAY);
            return;
        }
        if (!ShopLifeService.standable(world, counter)) {
            say(player, "Não há espaço para o balcão aí.", Formatting.GRAY);
            return;
        }
        OwnTavernState state = OwnTavernState.get(world);
        OwnTavernState.Tavern tavern = state.of(player.getUuid());
        boolean closing = tavern.open && player.isSneaking();
        close(player.getUuid());
        tavern.open = !closing;
        tavern.property = home.id();
        tavern.counter = counter.toImmutable();
        state.markDirty();
        player.playSoundToPlayer(SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.PLAYERS, 1.0F, 0.8F);
        say(player, closing ? "Você recolheu a tabuleta. A taverna está fechada."
                : "Sua taverna está aberta, das 11h às 23h. Sirva o que cada freguês pedir, com o prato na mão.",
                Formatting.GOLD);
    }

    /** O livro da casa: as contas, o cardápio e o que os fregueses escreveram. */
    private static void report(ServerPlayerEntity player, Hand hand) {
        OwnTavernState.Tavern tavern = OwnTavernState.get(player.getServerWorld()).of(player.getUuid());
        if (!tavern.open && tavern.served == 0) {
            say(player, "Use a tabuleta no chão de uma casa sua para abrir a taverna.", Formatting.GRAY);
            return;
        }
        List<RawFilteredPair<Text>> pages = new ArrayList<>();
        pages.add(page(OwnTavernPolicy.title(tavern.served) + "\n\n" + (tavern.open ? "Aberta, das 11h às 23h."
                : "Fechada.") + "\n\nFregueses servidos: " + tavern.served + "\nMønters ganhos: " + tavern.earned
                + "\n\nAgache e use a tabuleta no chão da casa para fechar."));
        List<OwnTavernPolicy.Dish> dishes = OwnTavernPolicy.menu(stamped(player));
        for (int from = 0; from < dishes.size(); from += 10) {
            StringBuilder menu = new StringBuilder("Cardápio\n");
            for (OwnTavernPolicy.Dish dish : dishes.subList(from, Math.min(from + 10, dishes.size())))
                menu.append('\n').append(dish.name().substring(dish.name().indexOf(' ') + 1)).append(": ")
                        .append(dish.price());
            pages.add(page(menu.toString()));
        }
        List<String> missing = OwnTavernPolicy.RECIPES.stream().filter(r -> !stamped(player).contains(r.town()))
                .map(r -> {
                    Location at = VerdenWorldMod.terrain().byId.get(r.town());
                    return at == null ? r.town() : at.name;
                }).toList();
        pages.add(page("Receitas da estrada\n\nAprendidas: " + (OwnTavernPolicy.RECIPES.size() - missing.size())
                + " de " + OwnTavernPolicy.RECIPES.size() + "\n\n" + (missing.isEmpty() ? "Você sabe todas."
                : "Carimbe a caderneta numa taverna para aprender a dela.")));
        for (int from = 0; from < missing.size(); from += 10)
            pages.add(page("Falta visitar\n\n"
                    + String.join("\n", missing.subList(from, Math.min(from + 10, missing.size())))));
        for (RegularPolicy.Regular who : RegularPolicy.ALL) {
            int told = tavern.chapters.getOrDefault(who.id(), 0);
            if (told == 0) continue;
            pages.add(page(who.title() + "\n" + "●".repeat(told) + "○".repeat(RegularPolicy.CHAPTERS - told)
                    + "\n\n“" + who.story().get(told - 1) + "”"));
        }
        // Os recados mais novos primeiro.
        for (int i = tavern.book.size() - 1; i >= 0; i -= 2)
            pages.add(page(tavern.book.get(i) + (i > 0 ? "\n\n" + tavern.book.get(i - 1) : "")));
        ItemStack sign = player.getStackInHand(hand);
        sign.set(DataComponentTypes.WRITTEN_BOOK_CONTENT, new WrittenBookContentComponent(
                RawFilteredPair.of("Livro da casa"), player.getGameProfile().getName(), 0, pages, true));
        BookPages.open(player, sign);
    }

    private static java.util.Set<String> stamped(ServerPlayerEntity player) {
        return StampState.get(player.getServerWorld()).of(player.getUuid()).keySet();
    }

    private static RawFilteredPair<Text> page(String text) {
        return RawFilteredPair.of(Text.literal(text));
    }

    private static void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD) return;
        if (world.getTime() % 4 == 0) ROOMS.values().forEach(room -> play(world, room));
        if (world.getTime() % 10 != 3) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            OwnTavernState state = OwnTavernState.get(world);
            OwnTavernState.Tavern tavern = state.of(player.getUuid());
            follow(player, state, tavern);
            if (!tavern.open) continue;
            PropertyState.Property home = PropertyState.get(world).byId(tavern.property);
            if (home == null || !home.owner().equals(player.getUuid()) || player.isSpectator()
                    || !tavern.counter.isWithinDistance(player.getPos(), NEAR)
                    || !world.isChunkLoaded(tavern.counter)) {
                close(player.getUuid());
                continue;
            }
            run(world, player, home, state, tavern);
        }
        ROOMS.entrySet().removeIf(entry -> {
            if (world.getServer().getPlayerManager().getPlayer(entry.getKey()) != null) return false;
            entry.getValue().guests.forEach(g -> g.body.discard());
            return true;
        });
    }

    private static void close(UUID owner) {
        Room room = ROOMS.remove(owner);
        if (room != null) room.guests.forEach(g -> g.body.discard());
    }

    private static void run(ServerWorld world, ServerPlayerEntity player, PropertyState.Property home,
                            OwnTavernState state, OwnTavernState.Tavern tavern) {
        Room room = ROOMS.computeIfAbsent(player.getUuid(), id -> new Room());
        long day = world.getTimeOfDay() / 24000L;
        if (tavern.day != day) {
            tavern.day = day;
            tavern.today = 0;
            state.markDirty();
        }
        boolean open = OwnTavernPolicy.open(DailyRoutine.minuteOfDay(world.getTimeOfDay()));
        room.guests.removeIf(guest -> !step(world, player, home, guest, open));
        door(world, home, room);
        cat(world, player, home, state, tavern);
        if (open) bard(world, player, home, state, tavern, room);
        if (!open || (room.next -= 10) > 0) return;
        room.next = OwnTavernPolicy.gap(player.getRandom().nextInt(1 << 20));
        if (room.guests.stream().filter(g -> !g.bard).count() >= OwnTavernPolicy.seats(tavern.served)
                || tavern.today >= OwnTavernPolicy.perDay(tavern.served)) return;
        BlockPos seat = seat(world, home, tavern.counter, room);
        if (seat == null) return;
        Guest guest = arrive(world, player, home, seat, room);
        if (guest == null) return;
        tavern.today++;
        // O primeiro do dia pode ser um rosto conhecido.
        long today = world.getTimeOfDay() / 24000L;
        RegularPolicy.Regular who = RegularPolicy.next(tavern.served, tavern.chapters);
        if (who != null && tavern.regularDay != today) {
            tavern.regularDay = today;
            guest.regular = who;
            guest.dish = OwnTavernPolicy.MENU.stream().filter(d -> d.item().equals(who.dish()))
                    .findFirst().orElse(guest.dish);
            guest.body.setCustomName(Text.literal(who.title()).formatted(Formatting.LIGHT_PURPLE));
        }
        state.markDirty();
    }

    /** Freguês não sabe abrir porta: ela abre quando alguém de pé a caminho chega perto, e fecha depois. */
    private static void door(ServerWorld world, PropertyState.Property home, Room room) {
        for (int dy = 0; dy <= 1; dy++) {
            BlockPos pos = new BlockPos(home.doorX(), home.doorY() + dy, home.doorZ());
            BlockState block = world.getBlockState(pos);
            if (!(block.getBlock() instanceof DoorBlock door)) continue;
            boolean wanted = room.guests.stream().anyMatch(g -> (!g.seated || g.leaving > 0)
                    && g.body.squaredDistanceTo(pos.toCenterPos()) < 9);
            if (block.get(DoorBlock.OPEN) != wanted) door.setOpen(null, world, block, pos, wanted);
            return;
        }
    }

    /** Depois de alguns fregueses, um gato resolve que a casa também é dele. Uma vez só. */
    private static void cat(ServerWorld world, ServerPlayerEntity player, PropertyState.Property home,
                            OwnTavernState state, OwnTavernState.Tavern tavern) {
        if (tavern.cat || tavern.served < OwnTavernPolicy.CAT_AFTER) return;
        BlockPos spot = seat(world, home, tavern.counter, ROOMS.get(player.getUuid()));
        if (spot == null) return;
        CatEntity cat = EntityType.CAT.create(world);
        if (cat == null) return;
        cat.refreshPositionAndAngles(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0, 0);
        cat.initialize(world, world.getLocalDifficulty(spot), SpawnReason.EVENT, null);
        cat.setOwner(player);
        cat.setSitting(true);
        cat.setInSittingPose(true);
        cat.setPersistent();
        cat.setCustomName(Text.literal("Gato da taverna"));
        if (!world.spawnEntity(cat)) return;
        tavern.cat = true;
        state.markDirty();
        say(player, "Um gato entrou, cheirou o balcão e se instalou. A casa agora é dele também.", Formatting.GOLD);
    }

    /** À noite, com a casa já conhecida, um músico vem tocar; uma vez por dia. */
    private static void bard(ServerWorld world, ServerPlayerEntity player, PropertyState.Property home,
                             OwnTavernState state, OwnTavernState.Tavern tavern, Room room) {
        long day = world.getTimeOfDay() / 24000L;
        if (tavern.bardDay == day
                || !OwnTavernPolicy.bardTime(DailyRoutine.minuteOfDay(world.getTimeOfDay()), tavern.served)) return;
        BlockPos seat = seat(world, home, tavern.counter, room);
        if (seat == null) return;
        Guest guest = arrive(world, player, home, seat, room);
        if (guest == null) return;
        guest.bard = true;
        guest.body.setCustomName(Text.literal("Músico").formatted(Formatting.AQUA));
        tavern.bardDay = day;
        state.markDirty();
        say(player, "Um músico pede licença para tocar na sua casa esta noite.", Formatting.AQUA);
    }

    private static boolean playing(Room room) {
        return room.guests.stream().anyMatch(g -> g.bard && g.seated && g.leaving == 0);
    }

    private static void play(ServerWorld world, Room room) {
        for (Guest guest : room.guests) {
            if (!guest.bard || !guest.seated || guest.leaving > 0) continue;
            int tone = OwnTavernPolicy.TUNE[guest.note++ % OwnTavernPolicy.TUNE.length];
            if (tone < 0) continue;
            float pitch = (float) Math.pow(2, (tone - 12) / 12.0);
            world.playSound(null, guest.body.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_GUITAR.value(),
                    SoundCategory.RECORDS, 0.9F, pitch);
            if (guest.note % 4 == 0) world.spawnParticles(ParticleTypes.NOTE, guest.body.getX(),
                    guest.body.getY() + 2.3, guest.body.getZ(), 0, tone / 24.0, 0, 0, 1);
        }
    }

    /** Um lugar de pé perto do balcão, dentro da casa e ainda vago. */
    private static BlockPos seat(ServerWorld world, PropertyState.Property home, BlockPos counter, Room room) {
        for (int radius = 1; radius <= 4; radius++)
            for (int dx = -radius; dx <= radius; dx++)
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
                    BlockPos feet = counter.add(dx, 0, dz);
                    if (home.contains(feet) && ShopLifeService.standable(world, feet)
                            && room.guests.stream().noneMatch(g -> g.seat.getSquaredDistance(feet) < 2)) return feet;
                }
        return null;
    }

    /** Do lado de fora da porta; se não houver chão livre ali, já entra no lugar dele. */
    private static BlockPos doorstep(ServerWorld world, PropertyState.Property home, BlockPos seat) {
        BlockPos door = new BlockPos(home.doorX(), home.doorY(), home.doorZ());
        for (int radius = 1; radius <= 4; radius++)
            for (int dx = -radius; dx <= radius; dx++)
                for (int dz = -radius; dz <= radius; dz++)
                    for (int dy = -1; dy <= 1; dy++) {
                        BlockPos feet = door.add(dx, dy, dz);
                        if (!home.contains(feet) && ShopLifeService.standable(world, feet)) return feet;
                    }
        return seat;
    }

    private static Guest arrive(ServerWorld world, ServerPlayerEntity player, PropertyState.Property home,
                                BlockPos seat, Room room) {
        VerdenResidentEntity body = VerdenWorldMod.RESIDENT.create(world);
        if (body == null) return null;
        BlockPos from = doorstep(world, home, seat);
        body.assignProfile(ResidentProfile.TRAVELER);
        body.assignIdentity(home.settlement());
        body.setCustomName(Text.literal("Freguês"));
        body.setCustomNameVisible(true);
        body.addCommandTag(GUEST);
        body.refreshPositionAndAngles(from.getX() + 0.5, from.getY(), from.getZ() + 0.5, 0, 0);
        Guest guest = new Guest();
        guest.body = body;
        guest.seat = seat;
        guest.dish = OwnTavernPolicy.order(player.getRandom().nextInt(1 << 20), stamped(player));
        // O freguês precisa estar na sala antes do spawn: o evento de carga confere.
        room.guests.add(guest);
        if (!world.spawnEntity(body)) {
            room.guests.remove(guest);
            return null;
        }
        world.playSound(null, from, SoundEvents.BLOCK_WOODEN_DOOR_OPEN, SoundCategory.NEUTRAL, 0.6F, 1.0F);
        return guest;
    }

    /** Anda um freguês; falso quando ele já foi embora. */
    private static boolean step(ServerWorld world, ServerPlayerEntity player, PropertyState.Property home,
                                Guest guest, boolean open) {
        VerdenResidentEntity body = guest.body;
        guest.age += 10;
        if (!body.isAlive()) return false;
        if (guest.leaving > 0) {
            if ((guest.leaving -= 10) <= 0) {
                body.discard();
                return false;
            }
            body.getNavigation().startMovingTo(home.doorX() + 0.5, home.doorY(), home.doorZ() + 0.5, 0.6);
            return true;
        }
        if (!guest.seated) {
            if (body.squaredDistanceTo(guest.seat.toCenterPos()) < 2.5 || guest.age >= WALK_LIMIT) {
                // Travou numa porta ou num móvel: ajeita-se no lugar.
                body.getNavigation().stop();
                body.refreshPositionAndAngles(guest.seat.getX() + 0.5, guest.seat.getY(), guest.seat.getZ() + 0.5,
                        body.getYaw(), 0);
                body.setAiDisabled(true);
                guest.seated = true;
                body.setCustomName(guest.bard ? Text.literal("Músico").formatted(Formatting.AQUA)
                        : Text.literal(speaker(guest) + ": quero " + guest.dish.name()).formatted(
                                guest.regular != null ? Formatting.LIGHT_PURPLE : Formatting.YELLOW));
            } else {
                body.getNavigation().startMovingTo(guest.seat.getX() + 0.5, guest.seat.getY(),
                        guest.seat.getZ() + 0.5, 0.6);
            }
            return true;
        }
        guest.waited += 10;
        if (guest.bard) {
            if (guest.waited >= OwnTavernPolicy.SET_TICKS || !open) {
                say(player, "Músico: Por hoje é só. Boa noite!", Formatting.AQUA);
                leave(guest);
            }
            return true;
        }
        if (guest.waited >= OwnTavernPolicy.PATIENCE || !open) {
            say(player, open ? "Freguês: Fica para outro dia." : "Freguês: Já vai fechar? Volto amanhã.",
                    Formatting.GRAY);
            leave(guest);
        }
        return true;
    }

    private static void leave(Guest guest) {
        guest.leaving = LEAVE;
        guest.body.setAiDisabled(false);
        guest.body.setCustomName(Text.literal(guest.bard ? "Músico" : speaker(guest)));
    }

    static void serve(ServerPlayerEntity player, net.minecraft.entity.Entity target) {
        Room room = ROOMS.get(player.getUuid());
        Guest guest = guest(target);
        if (guest == null || room == null || !room.guests.contains(guest)) {
            say(player, "Freguês: Estou esperando o dono da casa.", Formatting.GRAY);
            return;
        }
        if (guest.bard) {
            say(player, "Músico: Deixe-me tocar. A gorjeta da noite melhora com música.", Formatting.AQUA);
            return;
        }
        if (!guest.seated || guest.leaving > 0) return;
        Item wanted = Registries.ITEM.get(Identifier.of(guest.dish.item()));
        ItemStack hand = player.getMainHandStack();
        if (!hand.isOf(wanted)) {
            say(player, speaker(guest) + ": Pedi " + guest.dish.name() + ".", Formatting.YELLOW);
            return;
        }
        // A tigela e a garrafa ficam com a casa.
        String served = guest.dish.item();
        ItemStack container = served.endsWith("_stew") || served.endsWith("_porridge") || served.endsWith("_soup")
                ? new ItemStack(Items.BOWL) : served.endsWith("honey_bottle") ? new ItemStack(Items.GLASS_BOTTLE)
                : ItemStack.EMPTY;
        hand.decrement(1);
        if (!container.isEmpty() && !player.getInventory().insertStack(container)) player.dropItem(container, false);
        OwnTavernState state = OwnTavernState.get(player.getServerWorld());
        OwnTavernState.Tavern tavern = state.of(player.getUuid());
        int before = OwnTavernPolicy.rank(tavern.served);
        int pay = OwnTavernPolicy.pay(guest.dish, guest.waited, tavern.served) + (playing(room) ? 1 : 0)
                + (guest.regular != null ? RegularPolicy.EXTRA : 0);
        if (player.getRandom().nextInt(3) == 0) {
            tavern.book.add(OwnTavernPolicy.note(guest.dish, player.getServerWorld().getTimeOfDay() / 24000L,
                    player.getRandom().nextInt(1 << 20)));
            while (tavern.book.size() > OwnTavernPolicy.BOOK_LINES) tavern.book.remove(0);
        }
        tavern.served++;
        tavern.earned += pay;
        state.markDirty();
        ItemStack coins = new ItemStack(VerdenWorldMod.MONTER, pay);
        if (!player.getInventory().insertStack(coins)) player.dropItem(coins, false);
        player.playSoundToPlayer(SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.NEUTRAL, 0.8F, 1.0F);
        say(player, speaker(guest) + ": Obrigado! (+" + pay + " Mønters)", Formatting.GREEN);
        if (guest.regular != null) story(player, state, tavern, guest.regular);
        if (player.getRandom().nextInt(3) == 0) gossip(player, target.getBlockPos());
        if (OwnTavernPolicy.rank(tavern.served) > before)
            say(player, "Sua casa agora é conhecida como: " + OwnTavernPolicy.title(tavern.served) + ".",
                    Formatting.GOLD);
        follow(player, state, tavern);
        leave(guest);
    }

    private static List<PropertyState.Property> homes(ServerPlayerEntity player) {
        return PropertyState.get(player.getServerWorld()).ownedBy(player.getUuid());
    }

    private static OwnTavernPolicy.Step step(ServerPlayerEntity player, OwnTavernState.Tavern tavern) {
        return OwnTavernPolicy.step(tavern.quest, !homes(player).isEmpty(), tavern.open);
    }

    /** Avisa a cada passo novo e paga a missão quando ela termina. */
    private static void follow(ServerPlayerEntity player, OwnTavernState state, OwnTavernState.Tavern tavern) {
        if (tavern.quest != OwnTavernPolicy.ACCEPTED) return;
        if (tavern.served >= OwnTavernPolicy.GOAL) {
            tavern.quest = OwnTavernPolicy.FINISHED;
            state.markDirty();
            ItemStack coins = new ItemStack(VerdenWorldMod.MONTER, OwnTavernPolicy.REWARD);
            ItemStack bread = new ItemStack(Items.BREAD, 8);
            if (!player.getInventory().insertStack(coins)) player.dropItem(coins, false);
            if (!player.getInventory().insertStack(bread)) player.dropItem(bread, false);
            player.playSoundToPlayer(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.8F, 1.0F);
            say(player, "Missão cumprida: Abra uma taverna. +" + OwnTavernPolicy.REWARD
                    + " Mønters e uma fornada de pão para a casa.", Formatting.GOLD);
            return;
        }
        OwnTavernPolicy.Step now = step(player, tavern);
        if (tavern.told == now.ordinal()) return;
        tavern.told = now.ordinal();
        state.markDirty();
        say(player, "Missão · Abra uma taverna: " + OwnTavernPolicy.instruction(now, tavern.served), Formatting.AQUA);
    }

    /** Se ainda vale convidar o jogador a abrir a dele. */
    static boolean inviting(ServerPlayerEntity player) {
        OwnTavernState.Tavern tavern = OwnTavernState.get(player.getServerWorld()).of(player.getUuid());
        return tavern.quest == OwnTavernPolicy.NOT_ASKED && !tavern.open;
    }

    /** A aba “Taverna” do balcão de qualquer taverna. */
    static void describe(ServerPlayerEntity player, List<String> text, List<String[]> actions) {
        OwnTavernState.Tavern tavern = OwnTavernState.get(player.getServerWorld()).of(player.getUuid());
        OwnTavernPolicy.Step now = step(player, tavern);
        text.add(OwnTavernPolicy.instruction(now, tavern.served));
        if (now == OwnTavernPolicy.Step.OFFER) {
            actions.add(new String[] {"abrir@propria:0", "Quero abrir"});
            return;
        }
        if (tavern.served > 0) text.add(OwnTavernPolicy.title(tavern.served) + ": " + tavern.served
                + " fregueses servidos, " + tavern.earned + " Mønters ganhos.");
        if (!tavern.open && !player.getInventory().contains(new ItemStack(SIGN)))
            actions.add(new String[] {"tabuleta@propria:0", "Pedir tabuleta"});
    }

    /** Aceita a missão na taverna desta cidade; devolve a fala do taverneiro. */
    static String accept(ServerPlayerEntity player, String town) {
        OwnTavernState state = OwnTavernState.get(player.getServerWorld());
        OwnTavernState.Tavern tavern = state.of(player.getUuid());
        if (tavern.quest != OwnTavernPolicy.NOT_ASKED) return "Já lhe contei o caminho.";
        tavern.quest = OwnTavernPolicy.ACCEPTED;
        tavern.town = town;
        tavern.told = 0;
        state.markDirty();
        lend(player);
        follow(player, state, tavern);
        return "Tome a tabuleta. O caminho está marcado no seu mapa.";
    }

    static String lend(ServerPlayerEntity player) {
        if (player.getInventory().contains(new ItemStack(SIGN))) return "Você já está com uma tabuleta.";
        ItemStack sign = new ItemStack(SIGN);
        if (!player.getInventory().insertStack(sign)) player.dropItem(sign, false);
        return "Aqui está outra.";
    }

    /** Para onde a missão manda o jogador agora, para o mapa; null quando não há missão em andamento. */
    static Goal goal(ServerPlayerEntity player) {
        OwnTavernState.Tavern tavern = OwnTavernState.get(player.getServerWorld()).of(player.getUuid());
        if (tavern.quest != OwnTavernPolicy.ACCEPTED) return null;
        List<PropertyState.Property> homes = homes(player);
        OwnTavernPolicy.Step now = step(player, tavern);
        if (now == OwnTavernPolicy.Step.HOME) {
            Location town = VerdenWorldMod.terrain().byId.get(tavern.town);
            if (town == null) return null;
            PropertyState state = PropertyState.get(player.getServerWorld());
            return RealEstate.offers(VerdenWorldMod.terrain(), town).stream()
                    .filter(o -> o.kind() != PropertyPolicy.Kind.LOT && state.byId(o.id()) == null)
                    .min(java.util.Comparator.comparingInt((RealEstate.Offer o) -> o.kind().basePrice)
                            .thenComparingDouble(o -> Math.hypot(o.doorX() - town.x, o.doorZ() - town.z)))
                    .map(o -> new Goal("Abra uma taverna: casa à venda", o.doorX(), o.doorZ())).orElse(null);
        }
        PropertyState.Property home = homes.stream().filter(p -> p.id().equals(tavern.property)).findFirst()
                .orElse(homes.isEmpty() ? null : homes.get(0));
        if (home == null) return null;
        return new Goal(now == OwnTavernPolicy.Step.SIGN ? "Abra uma taverna: ponha a tabuleta"
                : "Abra uma taverna: sirva " + Math.min(tavern.served, OwnTavernPolicy.GOAL) + "/"
                        + OwnTavernPolicy.GOAL, home.doorX(), home.doorZ());
    }

    private static String speaker(Guest guest) {
        return guest.regular == null ? "Freguês" : guest.regular.title();
    }

    /** O próximo pedaço da história; no último, a carta fica a caminho. */
    private static void story(ServerPlayerEntity player, OwnTavernState state, OwnTavernState.Tavern tavern,
                              RegularPolicy.Regular who) {
        int told = tavern.chapters.getOrDefault(who.id(), 0);
        if (told >= RegularPolicy.CHAPTERS) return;
        say(player, who.title() + ": " + who.story().get(told), Formatting.LIGHT_PURPLE);
        tavern.chapters.put(who.id(), told + 1);
        state.markDirty();
        if (told + 1 == RegularPolicy.CHAPTERS)
            MailService.post(player, who.title(), who.letter(), who.gift(), who.count());
    }

    /** Quem come bem conta o que ouviu na estrada. */
    private static void gossip(ServerPlayerEntity player, BlockPos at) {
        // Só os vizinhos: boato de estrada não atravessa o mundo inteiro.
        List<Location> far = VerdenWorldMod.terrain().locations.stream()
                .filter(l -> !l.pending && l.isSettlement()
                        && Math.hypot(l.x - at.getX(), l.z - at.getZ()) > 600)
                .sorted(java.util.Comparator.comparingDouble(l -> Math.hypot(l.x - at.getX(), l.z - at.getZ())))
                .limit(5).toList();
        if (far.isEmpty()) return;
        Location place = far.get(player.getRandom().nextInt(far.size()));
        say(player, "Freguês: " + RumorPolicy.rumor(place.name, place.x - at.getX(), place.z - at.getZ(),
                player.getRandom().nextInt(1 << 20)), Formatting.GRAY);
    }

    private static void say(ServerPlayerEntity player, String message, Formatting color) {
        player.sendMessage(Text.literal(message).formatted(color), false);
    }
}
