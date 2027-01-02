package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.DailyRoutine;
import io.github.lukvi.verdenworld.core.MailPolicy;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.player.MailState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.WrittenBookContentComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.RawFilteredPair;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Correio: um ou mais dias depois de um trabalho, um mensageiro vem andando até o jogador com a carta
 * de agradecimento e um agrado. Uma carta por dia, de dia e a céu aberto.
 */
public final class MailService {
    static final String COURIER = "verden_carteiro";
    private static final int PATIENCE = 20 * 45, GOODBYE = 20 * 8;

    public static final Item LETTER = new Item(new Item.Settings().maxCount(1)) {
        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (user instanceof ServerPlayerEntity player) BookPages.open(player, stack);
            return TypedActionResult.success(stack, world.isClient());
        }
    };

    private static final class Visit {
        VerdenResidentEntity courier;
        MailState.Letter letter;
        int age;
        int leaving;
    }

    /** Mensageiros a caminho; a carta só sai da caixa quando é entregue. */
    private static final Map<UUID, Visit> VISITS = new HashMap<>();

    private MailService() { }

    public static void register() {
        Registry.register(Registries.ITEM, VerdenWorldMod.id("carta"), LETTER);
        ServerTickEvents.END_WORLD_TICK.register(MailService::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> VISITS.clear());
        // Mensageiro salvo com o chunk não tem mais visita: vai embora.
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity.getCommandTags().contains(COURIER)
                    && VISITS.values().stream().noneMatch(v -> v.courier == entity)) entity.discard();
        });
        UseEntityCallback.EVENT.register((player, world, hand, target, hit) -> {
            if (!target.getCommandTags().contains(COURIER)) return ActionResult.PASS;
            if (!world.isClient && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity server) {
                Visit visit = VISITS.get(server.getUuid());
                if (visit != null && visit.courier == target && visit.leaving == 0) hand(server, visit);
            }
            return ActionResult.SUCCESS;
        });
    }

    /** Põe uma carta de agradecimento a caminho; chega a partir do dia seguinte. */
    static void send(ServerPlayerEntity player, MailPolicy.Kind kind, String from, String place, String detail) {
        MailState state = MailState.get(player.getServerWorld());
        MailState.Box box = state.of(player.getUuid());
        if (box.waiting.stream().anyMatch(l -> l.from().equals(from))) return;
        int seed = player.getRandom().nextInt(1 << 20);
        MailPolicy.Gift gift = MailPolicy.gift(kind, seed);
        box.waiting.add(new MailState.Letter(day(player.getServerWorld()) + 1, from,
                MailPolicy.body(kind, from, place, detail, player.getGameProfile().getName(), seed),
                gift.item(), gift.count()));
        // Só as cartas de agradecimento cedem lugar: as de post() ("modid:item") não se repetem.
        for (int i = 0; box.waiting.size() > MailPolicy.QUEUE && i < box.waiting.size(); )
            if (box.waiting.get(i).gift().contains(":")) i++;
            else box.waiting.remove(i);
        state.markDirty();
    }

    private static long day(ServerWorld world) {
        return world.getServer().getOverworld().getTimeOfDay() / 24000L;
    }

    private static void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        VISITS.entrySet().removeIf(entry -> !walk(world, entry.getKey(), entry.getValue()));
        if (world.getTime() % 100L != 35L
                || !MailPolicy.onDuty(DailyRoutine.minuteOfDay(world.getTimeOfDay()))) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (VISITS.containsKey(player.getUuid()) || !reachable(world, player)) continue;
            MailState.Box box = MailState.get(world).of(player.getUuid());
            long today = day(world);
            if (box.lastDay == today) continue;
            box.waiting.stream().filter(l -> l.due() <= today).findFirst()
                    .ifPresent(letter -> dispatch(world, player, letter));
        }
    }

    /** De pé, a céu aberto e sem ter levado golpe agora há pouco. */
    private static boolean reachable(ServerWorld world, ServerPlayerEntity player) {
        return player.isAlive() && !player.isSpectator() && !player.hasVehicle() && player.isOnGround()
                && player.age - player.getLastAttackedTime() > 200 && world.isSkyVisible(player.getBlockPos().up());
    }

    private static void dispatch(ServerWorld world, ServerPlayerEntity player, MailState.Letter letter) {
        BlockPos from = null;
        for (int i = 0; i < 16 && from == null; i++) {
            double angle = player.getRandom().nextDouble() * Math.PI * 2;
            int x = player.getBlockX() + (int) (Math.cos(angle) * 14), z = player.getBlockZ() + (int) (Math.sin(angle) * 14);
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;
            BlockPos feet = new BlockPos(x, world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (Math.abs(feet.getY() - player.getBlockY()) <= 4 && world.getFluidState(feet.down()).isEmpty()
                    && world.getFluidState(feet).isEmpty()
                    && world.getBlockState(feet).getCollisionShape(world, feet).isEmpty()
                    && world.getBlockState(feet.up()).getCollisionShape(world, feet.up()).isEmpty()) from = feet;
        }
        if (from == null) return;
        VerdenResidentEntity courier = VerdenWorldMod.RESIDENT.create(world);
        if (courier == null) return;
        courier.assignProfile(ResidentProfile.TRAVELER);
        courier.setCustomName(Text.literal("Mensageiro"));
        courier.setCustomNameVisible(true);
        courier.addCommandTag(COURIER);
        courier.refreshPositionAndAngles(from.getX() + 0.5, from.getY(), from.getZ() + 0.5, 0, 0);
        Visit visit = new Visit();
        visit.courier = courier;
        visit.letter = letter;
        // A visita precisa existir antes do spawn: o evento de carga confere.
        VISITS.put(player.getUuid(), visit);
        if (!world.spawnEntity(courier)) VISITS.remove(player.getUuid());
    }

    private static boolean walk(ServerWorld world, UUID id, Visit visit) {
        ServerPlayerEntity player = world.getServer().getPlayerManager().getPlayer(id);
        VerdenResidentEntity courier = visit.courier;
        visit.age++;
        if (player == null || !courier.isAlive() || player.getServerWorld() != world
                || (visit.leaving > 0 && --visit.leaving == 0)
                || (visit.leaving == 0 && visit.age > PATIENCE)) {
            courier.discard();
            return false;
        }
        if (visit.age % 10 != 0) return true;
        if (visit.leaving > 0) {
            courier.getNavigation().startMovingTo(courier.getX() * 2 - player.getX(), courier.getY(),
                    courier.getZ() * 2 - player.getZ(), 0.6);
            return true;
        }
        courier.getLookControl().lookAt(player);
        double distance = courier.squaredDistanceTo(player);
        // Perto o bastante, ou travado num degrau mas ao alcance da voz.
        if (distance < 9 || (visit.age > PATIENCE - 100 && distance < 400)) hand(player, visit);
        else courier.getNavigation().startMovingTo(player, 0.65);
        return true;
    }

    /** Uma carta escrita por outro serviço, com o presente dela (item com "modid:nome"); chega no dia seguinte. */
    static void post(ServerPlayerEntity player, String from, String body, String gift, int count) {
        MailState state = MailState.get(player.getServerWorld());
        MailState.Box box = state.of(player.getUuid());
        box.waiting.add(new MailState.Letter(day(player.getServerWorld()) + 1, from, body, gift, count));
        state.markDirty();
    }

    private static void hand(ServerPlayerEntity player, Visit visit) {
        MailState.Letter letter = visit.letter;
        MailState state = MailState.get(player.getServerWorld());
        MailState.Box box = state.of(player.getUuid());
        box.waiting.remove(letter);
        box.lastDay = day(player.getServerWorld());
        state.markDirty();
        give(player, stack(letter));
        Item gift = Registries.ITEM.get(letter.gift().contains(":")
                ? net.minecraft.util.Identifier.of(letter.gift()) : VerdenWorldMod.id(letter.gift()));
        give(player, new ItemStack(gift, letter.count()));
        player.sendMessage(Text.literal("Mensageiro: Carta para você, de " + letter.from() + ". Veio com um agrado.")
                .formatted(Formatting.GOLD), false);
        player.playSoundToPlayer(SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.NEUTRAL, 1.0F, 1.0F);
        visit.leaving = GOODBYE;
    }

    static ItemStack stack(MailState.Letter letter) {
        ItemStack stack = new ItemStack(LETTER);
        stack.set(DataComponentTypes.WRITTEN_BOOK_CONTENT, new WrittenBookContentComponent(
                RawFilteredPair.of("Carta"), letter.from(), 0,
                List.of(RawFilteredPair.of(Text.literal(letter.body()))), true));
        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Carta de " + letter.from())
                .styled(style -> style.withItalic(false)));
        return stack;
    }

    private static void give(ServerPlayerEntity player, ItemStack stack) {
        if (!player.getInventory().insertStack(stack)) player.dropItem(stack, false);
    }
}
