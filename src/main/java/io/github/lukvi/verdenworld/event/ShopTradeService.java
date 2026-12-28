package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.ShopCatalog;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.network.VerdenJournalPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.UUID;

/** Compra e venda no balcão. Tudo é conferido no servidor. */
public final class ShopTradeService {
    /** Prefixo dos pedidos vindos da tela da loja. */
    public static final String PREFIX = "loja:";
    static final String TRADE = "verden_oficio:";
    static final String SIGN = "verden_placa:";
    private static final String SOLD = "verden_vendas:";

    private ShopTradeService() { }

    static void open(ServerPlayerEntity player, VerdenResidentEntity keeper, String message) {
        String trade = tag(keeper, TRADE, "GROCER");
        NbtList goods = new NbtList();
        for (ShopCatalog.Good good : ShopCatalog.goods(trade)) {
            Item item = item(good);
            if (item == null) continue;
            NbtCompound e = new NbtCompound();
            e.putString("id", good.item());
            e.putInt("count", good.count());
            e.putInt("price", good.price());
            e.putInt("buyback", good.buyback());
            e.putInt("owned", count(player, item));
            goods.add(e);
        }
        NbtCompound data = new NbtCompound();
        data.putString("screen", "comercio");
        data.putUuid("keeper", keeper.getUuid());
        data.putString("title", tag(keeper, SIGN, "Loja"));
        data.putString("name", keeper.getName().getString());
        data.putString("message", message);
        data.putInt("money", count(player, VerdenWorldMod.MONTER));
        data.put("goods", goods);
        ServerPlayNetworking.send(player, new VerdenJournalPayload(data));
    }

    static void handle(ServerPlayerEntity player, String request) {
        String[] parts = request.substring(PREFIX.length()).split(":");
        if (parts.length != 3) return;
        try {
            if (!(player.getServerWorld().getEntity(UUID.fromString(parts[1])) instanceof VerdenResidentEntity keeper)
                    || !keeper.isAlive() || tag(keeper, TRADE, "").isEmpty()
                    || keeper.squaredDistanceTo(player) > 8 * 8) return;
            // O índice é o da lista mostrada, que pula itens desconhecidos.
            List<ShopCatalog.Good> goods = ShopCatalog.goods(tag(keeper, TRADE, "GROCER")).stream()
                    .filter(good -> item(good) != null).toList();
            int index = Integer.parseInt(parts[2]);
            if (index < 0 || index >= goods.size()) return;
            String message = parts[0].equals("comprar") ? buy(player, goods.get(index))
                    : parts[0].equals("vender") ? sell(player, goods.get(index)) : "";
            keeper.swingHand(Hand.MAIN_HAND);
            open(player, keeper, message);
        } catch (IllegalArgumentException invalid) {
            // Pedido malformado: ignora.
        }
    }

    private static String buy(ServerPlayerEntity player, ShopCatalog.Good good) {
        boolean free = player.getAbilities().creativeMode;
        if (!free && count(player, VerdenWorldMod.MONTER) < good.price()) return "Faltam Monters.";
        if (!free) remove(player, VerdenWorldMod.MONTER, good.price());
        give(player, item(good), good.count());
        sound(player);
        return "Feito! Volte sempre.";
    }

    private static String sell(ServerPlayerEntity player, ShopCatalog.Good good) {
        Item item = item(good);
        if (good.buyback() <= 0) return "Isso eu não compro.";
        if (count(player, item) < good.count()) return "Traga pelo menos " + good.count() + ".";
        long day = player.getServerWorld().getServer().getOverworld().getTimeOfDay() / 24000L;
        int sold = 0;
        String[] last = tag(player.getCommandTags(), SOLD, "").split("_");
        if (last.length == 2 && last[0].equals(Long.toString(day))) sold = Integer.parseInt(last[1]);
        if (sold + good.buyback() > ShopCatalog.DAILY_SALES) return "Por hoje já compramos demais de você.";
        remove(player, item, good.count());
        give(player, VerdenWorldMod.MONTER, good.buyback());
        player.getCommandTags().removeIf(old -> old.startsWith(SOLD));
        player.addCommandTag(SOLD + day + "_" + (sold + good.buyback()));
        sound(player);
        return "Negócio fechado: " + good.buyback() + " Monters.";
    }

    private static void sound(ServerPlayerEntity player) {
        player.playSoundToPlayer(SoundEvents.ENTITY_VILLAGER_TRADE, SoundCategory.NEUTRAL, 0.5F, 1.1F);
    }

    private static String tag(VerdenResidentEntity keeper, String prefix, String fallback) {
        return tag(keeper.getCommandTags(), prefix, fallback);
    }

    private static String tag(java.util.Set<String> tags, String prefix, String fallback) {
        for (String tag : tags) if (tag.startsWith(prefix)) return tag.substring(prefix.length());
        return fallback;
    }

    private static Item item(ShopCatalog.Good good) {
        return Registries.ITEM.getOrEmpty(Identifier.of(good.item())).orElse(null);
    }

    /** Peças gastas ou encantadas não entram na conta: ninguém as vende sem querer. */
    private static boolean plain(ItemStack stack, Item item) {
        return stack.isOf(item) && !stack.isDamaged() && !stack.hasEnchantments();
    }

    private static int count(ServerPlayerEntity player, Item item) {
        int count = 0;
        for (int slot = 0; slot < player.getInventory().size(); slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (plain(stack, item)) count += stack.getCount();
        }
        return count;
    }

    private static void remove(ServerPlayerEntity player, Item item, int amount) {
        for (int slot = 0; slot < player.getInventory().size() && amount > 0; slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (!plain(stack, item)) continue;
            int taken = Math.min(amount, stack.getCount());
            stack.decrement(taken);
            amount -= taken;
        }
        player.getInventory().markDirty();
    }

    private static void give(ServerPlayerEntity player, Item item, int amount) {
        while (amount > 0) {
            ItemStack stack = new ItemStack(item);
            stack.setCount(Math.min(amount, stack.getMaxCount()));
            amount -= stack.getCount();
            player.getInventory().offerOrDrop(stack);
        }
    }
}
