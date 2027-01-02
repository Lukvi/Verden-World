package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.JourneyPolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.network.VerdenEventPayload;
import io.github.lukvi.verdenworld.network.VerdenJourneyPayload;
import io.github.lukvi.verdenworld.player.JourneyState;
import io.github.lukvi.verdenworld.player.ShopJobState;
import io.github.lukvi.verdenworld.world.CityStructures;
import io.github.lukvi.verdenworld.world.ShopSpots;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.Item;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

/** O começo de quem escolheu onde nascer: um objetivo de cada vez, com o caminho apontado. */
public final class JourneyService {
    private JourneyService() { }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 20 != 0) return;
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) tick(player);
        });
        // Para esconder o painel, ou começar os objetivos num mundo que já existia.
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> dispatcher.register(
                CommandManager.literal("verden_objetivos").executes(context -> {
                    toggle(context.getSource().getPlayerOrThrow());
                    return 1;
                })));
    }

    /** Leva o jogador à cidade escolhida, que passa a ser onde ele renasce. */
    static void begin(ServerPlayerEntity player, JourneyPolicy.Birthplace place) {
        ServerWorld world = player.getServerWorld();
        Location town = VerdenWorldMod.terrain().byId.get(place.id());
        BlockPos feet = FastTravelService.arrival(world, VerdenWorldMod.terrain(), town);
        player.teleport(world, feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5, player.getYaw(), 0.0F);
        player.setSpawnPoint(world.getRegistryKey(), feet, player.getYaw(), true, false);
        JourneyState.get(world).put(player.getUuid(), new JourneyState.Journey(0, false, false));
        banner(player, place.name().toUpperCase(java.util.Locale.ROOT), "Sua história começa aqui");
    }

    /** Chamado quando o jogador puxa conversa com um morador. */
    static void talked(ServerPlayerEntity player) {
        JourneyState state = JourneyState.get(player.getServerWorld());
        JourneyState.Journey journey = state.of(player.getUuid());
        if (journey != null && !journey.talked())
            state.put(player.getUuid(), new JourneyState.Journey(journey.step(), journey.hidden(), true));
    }

    private static void toggle(ServerPlayerEntity player) {
        JourneyState state = JourneyState.get(player.getServerWorld());
        JourneyState.Journey journey = state.of(player.getUuid());
        if (journey == null) journey = new JourneyState.Journey(0, false, false);
        else if (journey.step() < JourneyPolicy.STEPS.size())
            journey = new JourneyState.Journey(journey.step(), !journey.hidden(), journey.talked());
        state.put(player.getUuid(), journey);
        if (journey.step() >= JourneyPolicy.STEPS.size())
            player.sendMessage(Text.literal("Você já cumpriu os primeiros objetivos."), true);
        else if (journey.hidden()) ServerPlayNetworking.send(player, new VerdenJourneyPayload(new NbtCompound()));
        else tick(player);
    }

    private static void tick(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        if (!(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        JourneyState state = JourneyState.get(world);
        JourneyState.Journey journey = state.of(player.getUuid());
        if (journey == null || journey.step() >= JourneyPolicy.STEPS.size()) return;
        if (JourneyPolicy.done(journey.step(), facts(player, journey))) {
            JourneyPolicy.Step finished = JourneyPolicy.STEPS.get(journey.step());
            ShopTradeService.give(player, VerdenWorldMod.MONTER, finished.reward());
            journey = new JourneyState.Journey(journey.step() + 1, journey.hidden(), journey.talked());
            state.put(player.getUuid(), journey);
            boolean all = journey.step() >= JourneyPolicy.STEPS.size();
            banner(player, all ? "VOCÊ TEM UMA VIDA EM VERDEN" : "OBJETIVO CUMPRIDO",
                    finished.title() + "  ·  +" + finished.reward() + " Monters");
            if (all) {
                ChronicleService.note(world, player, "Chegou sem nada e fez o próprio nome.");
                ServerPlayNetworking.send(player, new VerdenJourneyPayload(new NbtCompound()));
                return;
            }
        }
        if (journey.hidden()) return;
        NbtCompound data = new NbtCompound();
        data.putInt("step", journey.step());
        BlockPos target = target(player, JourneyPolicy.STEPS.get(journey.step()).place());
        if (target != null) {
            data.putInt("x", target.getX());
            data.putInt("z", target.getZ());
        }
        ServerPlayNetworking.send(player, new VerdenJourneyPayload(data));
    }

    private static JourneyPolicy.Facts facts(ServerPlayerEntity player, JourneyState.Journey journey) {
        int jobs = ShopJobState.get(player.getServerWorld()).of(player.getUuid()).done.values().stream()
                .mapToInt(Integer::intValue).sum();
        String mine = player.getUuidAsString() + "|";
        boolean lodged = InnState.get(player.getServer()).rooms.keySet().stream().anyMatch(k -> k.startsWith(mine));
        boolean armed = false;
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.size() && !armed; slot++) {
            Item item = inventory.getStack(slot).getItem();
            armed = item instanceof SwordItem || item instanceof AxeItem || item instanceof BowItem
                    || item instanceof CrossbowItem || item instanceof TridentItem
                    || item instanceof ArmorItem armor && armor.getProtection() > 1;
        }
        return new JourneyPolicy.Facts(journey.talked(), jobs, lodged, armed,
                CareerService.hired(player));
    }

    /** O balcão mais perto, do tipo pedido, na cidade onde o jogador está. */
    private static BlockPos target(ServerPlayerEntity player, JourneyPolicy.Place wanted) {
        if (wanted == JourneyPolicy.Place.NOBODY) return null;
        Location town = null;
        double best = 1200.0 * 1200.0;
        for (Location location : VerdenWorldMod.terrain().locations) {
            if (!location.isSettlement()) continue;
            double dx = location.x - player.getX(), dz = location.z - player.getZ();
            if (dx * dx + dz * dz < best) {
                best = dx * dx + dz * dz;
                town = location;
            }
        }
        if (town == null) return null;
        BlockPos nearest = null, fallback = null;
        for (ShopSpots.Shop shop : ShopSpots.of(VerdenWorldMod.terrain(), town.id)) {
            BlockPos at = new BlockPos(shop.attendant().x(), shop.attendant().y(), shop.attendant().z());
            boolean fits = switch (wanted) {
                case LODGING -> shop.use() == CityStructures.Use.INN || shop.use() == CityStructures.Use.TAVERN;
                case SMITH -> shop.use() == CityStructures.Use.FORGE;
                // Toda taverna tem um quadro pregado lá dentro.
                case BOARD -> shop.use() == CityStructures.Use.TAVERN;
                case COUNTER -> !shop.sign().isEmpty();
                case NOBODY -> false;
            };
            if (fits && (nearest == null || at.getSquaredDistance(player.getPos())
                    < nearest.getSquaredDistance(player.getPos()))) nearest = at;
            if (fallback == null) fallback = at;
        }
        return nearest != null ? nearest : fallback;
    }

    private static void banner(ServerPlayerEntity player, String title, String sub) {
        NbtCompound data = new NbtCompound();
        data.putString("banner", title);
        data.putString("sub", sub);
        data.putInt("color", 0xFFF0C25C);
        data.putBoolean("good", true);
        ServerPlayNetworking.send(player, new VerdenEventPayload(data));
    }
}
