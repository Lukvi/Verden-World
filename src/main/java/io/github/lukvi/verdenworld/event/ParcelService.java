package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.JobPolicy;
import io.github.lukvi.verdenworld.core.DailyRoutine;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.QuestPolicy;
import io.github.lukvi.verdenworld.core.ShopPolicy;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.player.ErrandState;
import io.github.lukvi.verdenworld.player.ShopJobState;
import io.github.lukvi.verdenworld.world.MapData;
import io.github.lukvi.verdenworld.world.ShopSpots;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.List;

/**
 * A encomenda que se carrega de verdade e o lugar para onde cada trabalho manda o jogador.
 * Vale para os trabalhos do balcão e das tavernas, para os quadros e para os pedidos de moradores.
 */
public final class ParcelService {
    public static final Item PARCEL = Registry.register(Registries.ITEM, VerdenWorldMod.id("encomenda"),
            new Item(new Item.Settings().maxCount(1)));
    private static final String KEY = "verden_envio";

    private ParcelService() { }

    /** Um objetivo no mapa. */
    public record Goal(String name, int x, int z) { }

    public static void register() {
        // Quem tinha entrega sem pacote (mundo antigo, ou perdeu) o recebe ao entrar.
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> restore(handler.player)));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 20 != 0) return;
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) highlight(player);
        });
    }

    // ------------------------------------------------------------------ pacote

    static String shopKey(long origin) { return "loja:" + origin; }

    static String errandKey(ErrandState.Active errand) { return "encargo:" + errand.giver(); }

    static boolean has(ServerPlayerEntity player, String key) {
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.size(); slot++)
            if (matches(inventory.getStack(slot), key)) return true;
        return matches(player.currentScreenHandler.getCursorStack(), key);
    }

    /** Entrega o pacote, se o jogador ainda não o tem; devolve se entregou agora. */
    static boolean give(ServerPlayerEntity player, String key, String to, String from) {
        if (has(player, key)) return false;
        ItemStack stack = new ItemStack(PARCEL);
        NbtCompound data = new NbtCompound();
        data.putString(KEY, key);
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(data));
        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Encomenda para " + to).formatted(Formatting.GOLD));
        stack.set(DataComponentTypes.LORE, new LoreComponent(List.of(
                Text.literal("Enviada por " + from).formatted(Formatting.GRAY),
                Text.literal("O destino está marcado no mapa (M).").formatted(Formatting.GRAY))));
        player.getInventory().offerOrDrop(stack);
        return true;
    }

    static void take(ServerPlayerEntity player, String key) {
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.size(); slot++)
            if (matches(inventory.getStack(slot), key)) inventory.setStack(slot, ItemStack.EMPTY);
        if (matches(player.currentScreenHandler.getCursorStack(), key))
            player.currentScreenHandler.setCursorStack(ItemStack.EMPTY);
        inventory.markDirty();
    }

    private static boolean matches(ItemStack stack, String key) {
        NbtComponent data = stack.isOf(PARCEL) ? stack.get(DataComponentTypes.CUSTOM_DATA) : null;
        return data != null && key.equals(data.copyNbt().getString(KEY));
    }

    private static void restore(ServerPlayerEntity player) {
        ShopJobState.Worker worker = ShopJobState.get(player.getServerWorld()).of(player.getUuid());
        if (worker.job != null && worker.job.delivery())
            give(player, shopKey(worker.origin), worker.job.destinationName(), worker.originName);
        for (ErrandState.Active errand : ErrandState.get(player.getServerWorld()).active(player.getUuid()))
            if (QuestPolicy.DELIVERY.equals(errand.kind()))
                give(player, errandKey(errand), name(errand.target()), name(errand.settlement()));
    }

    static String name(String id) {
        Location at = id == null ? null : VerdenWorldMod.terrain().byId.get(id);
        return at == null ? "um povoado" : at.name;
    }

    // ------------------------------------------------------------------ destinos

    /** Onde cada trabalho em andamento se resolve. */
    static List<Goal> goals(ServerPlayerEntity player) {
        List<Goal> goals = new ArrayList<>();
        ShopJobState.Worker worker = ShopJobState.get(player.getServerWorld()).of(player.getUuid());
        JobPolicy.Job job = worker.job;
        if (job != null) {
            if (job.delivery()) {
                long left = ShopTradeService.expressLeft(player, worker);
                goals.add(door(player, job.destination(), "Entrega: " + job.destinationName() + (left > 0
                        ? " (gorjeta " + left / 1200 + ":" + String.format("%02d", left / 20 % 60) + ")" : "")));
            } else {
                Item item = Registries.ITEM.get(Identifier.of(job.item()));
                int held = Math.min(job.count(), player.getInventory().count(item));
                goals.add(door(player, worker.origin, "Pedido de " + worker.originName + " (" + held + "/" + job.count()
                        + " " + JobPolicy.itemName(job.item()) + ")"));
            }
        }
        for (ErrandState.Active errand : ErrandState.get(player.getServerWorld()).active(player.getUuid())) {
            Location at = VerdenWorldMod.terrain().byId.get(errand.destination());
            if (at == null) continue;
            if (QuestPolicy.DELIVERY.equals(errand.kind())) {
                goals.add(recipient(at));
                continue;
            }
            if (QuestPolicy.HUNT.equals(errand.kind()) && errand.progress() < errand.amount()) {
                BlockPos ground = HuntService.ground(at, errand.giver());
                goals.add(new Goal("Caçada " + errand.progress() + "/" + errand.amount() + ": "
                        + QuestPolicy.preyName(errand.target()), ground.getX(), ground.getZ()));
                continue;
            }
            String what = QuestPolicy.HUNT.equals(errand.kind()) ? "Caçada cumprida" : "Pedido";
            // Quem pediu, se estiver por perto; senão o povoado dele.
            var giver = player.getServerWorld().getEntity(errand.giver());
            goals.add(giver != null ? new Goal(what + ": voltar a quem pediu", giver.getBlockX(), giver.getBlockZ())
                    : new Goal(what + ": voltar a " + at.name, at.x, at.z));
        }
        return goals;
    }

    /** A calçada diante do balcão {@code counter}; o próprio balcão se ele não for achado. */
    private static Goal door(ServerPlayerEntity player, long counter, String label) {
        BlockPos pos = BlockPos.fromLong(counter);
        var terrain = VerdenWorldMod.terrain();
        int minute = DailyRoutine.minuteOfDay(player.getServerWorld().getTimeOfDay());
        for (String town : MapData.towns(terrain)) {
            Location at = terrain.byId.get(town);
            if (at == null || Math.abs(at.x - pos.getX()) > 700 || Math.abs(at.z - pos.getZ()) > 700) continue;
            for (ShopSpots.Shop shop : ShopSpots.of(terrain, town))
                if (shop.attendant().x() == pos.getX() && shop.attendant().z() == pos.getZ() && !shop.queue().isEmpty()) {
                    var street = shop.queue().get(shop.queue().size() - 1);
                    return new Goal(ShopPolicy.open(shop.use().name(), minute) ? label : label + " (fechado agora)",
                            street.x(), street.z());
                }
        }
        return new Goal(label, pos.getX(), pos.getZ());
    }

    /** Numa entrega entre povoados, o mapa aponta uma taverna ou loja do destino; qualquer balcão serve. */
    private static Goal recipient(Location town) {
        var shops = ShopSpots.of(VerdenWorldMod.terrain(), town.id);
        var shop = shops.stream().filter(s -> !s.queue().isEmpty()
                        && (s.use().name().equals("TAVERN") || s.use().name().equals("INN"))).findFirst()
                .orElse(shops.stream().filter(s -> !s.queue().isEmpty()).findFirst().orElse(null));
        if (shop == null) return new Goal("Entrega em " + town.name, town.x, town.z);
        var street = shop.queue().get(shop.queue().size() - 1);
        String sign = shop.sign().isEmpty() ? "taverna" : shop.sign().replace('|', ' ');
        return new Goal("Entrega: " + sign + ", " + town.name, street.x(), street.z());
    }

    /** Faíscas verdes sobre quem espera a encomenda da loja. */
    private static void highlight(ServerPlayerEntity player) {
        ShopJobState.Worker worker = ShopJobState.get(player.getServerWorld()).of(player.getUuid());
        if (worker.job == null || !worker.job.delivery()) return;
        ServerWorld world = player.getServerWorld();
        BlockPos counter = BlockPos.fromLong(worker.job.destination());
        if (!counter.isWithinDistance(player.getPos(), 40)) return;
        String tag = ShopLifeService.KEEPER + ":" + counter.asLong();
        for (VerdenResidentEntity keeper : world.getEntitiesByType(VerdenWorldMod.RESIDENT, new Box(counter).expand(3),
                r -> r.isAlive() && r.getCommandTags().contains(tag)))
            world.spawnParticles(player, ParticleTypes.HAPPY_VILLAGER, true, keeper.getX(), keeper.getY() + 2.3,
                    keeper.getZ(), 6, 0.2, 0.15, 0.2, 0);
    }
}
