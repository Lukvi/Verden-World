package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.MarketAccessPolicy;
import io.github.lukvi.verdenworld.core.MarketQuote;
import io.github.lukvi.verdenworld.core.MarketStockPolicy;
import io.github.lukvi.verdenworld.core.MarketVendorCatalog;
import io.github.lukvi.verdenworld.core.RegionalMarket;
import io.github.lukvi.verdenworld.core.RegionalReputationPolicy;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.network.MarketTradePayload;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.world.VerdenCommands;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/** Executa transações unitárias com validação integral no servidor e estoque persistente por região/dia. */
public final class RegionalMarketTradeService {
    private static final String MARKET_PURCHASE_PRICE = "verden_market_purchase_price";
    private record Good(String id, Item item) { }
    private record SaleItem(boolean removed, int acquisitionPrice) { }
    private static final List<Good> GOODS = List.of(
            new Good("minecraft:wheat", Items.WHEAT),
            new Good("minecraft:bread", Items.BREAD),
            new Good("minecraft:oak_log", Items.OAK_LOG),
            new Good("minecraft:cod", Items.COD),
            new Good("verden_world:travel_stew", VerdenWorldMod.TRAVEL_STEW),
            new Good("minecraft:carrot", Items.CARROT),
            new Good("minecraft:cooked_chicken", Items.COOKED_CHICKEN),
            new Good("minecraft:leather", Items.LEATHER),
            new Good("verden_world:wooden_crate", VerdenWorldMod.WOODEN_CRATE_ITEM),
            new Good("verden_world:tavern_stool", VerdenWorldMod.TAVERN_STOOL_ITEM),
            new Good("verden_world:tavern_table", VerdenWorldMod.TAVERN_TABLE_ITEM),
            new Good("minecraft:bone_meal", Items.BONE_MEAL),
            new Good("minecraft:oak_planks", Items.OAK_PLANKS),
            new Good("minecraft:baked_potato", Items.BAKED_POTATO),
            new Good("minecraft:torch", Items.TORCH)
    );

    private RegionalMarketTradeService() { }

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(MarketTradePayload.ID, (payload, context) ->
                context.server().execute(() -> trade(context.player(), payload)));
    }

    private static void trade(ServerPlayerEntity player, MarketTradePayload payload) {
        if (payload == null || payload.itemId() == null || payload.itemId().length() > 48) return;
        Good good = GOODS.stream().filter(candidate -> candidate.id().equals(payload.itemId()))
                .findFirst().orElse(null);
        if (good == null || (!"buy".equals(payload.action()) && !"sell".equals(payload.action()))) return;

        // A validação precisa existir também no receptor do pacote: o cliente pode
        // enviar MarketTradePayload sem interagir com o comerciante físico.
        // As bancas são estruturas do Overworld; coordenadas iguais em outras
        // dimensões não concedem acesso ao mercado.
        String dimensionId = player.getServerWorld().getRegistryKey().getValue().toString();
        if (!MarketAccessPolicy.isMarketDimension(dimensionId)) {
            player.sendMessage(Text.translatable("message.verden_world.market_overworld_only"), true);
            VerdenCommands.sendPanel(player, 2);
            return;
        }
        int minuteOfDay = MarketVendorCatalog.minuteOfDay(player.getServerWorld().getTimeOfDay());
        if (!MarketVendorCatalog.isOpenAt(minuteOfDay)) {
            player.sendMessage(Text.translatable("message.verden_world.market_closed"), true);
            VerdenCommands.sendPanel(player, 2);
            return;
        }

        Location region = VerdenWorldMod.terrain().nearestLocation(player.getBlockX(), player.getBlockZ());
        if (region == null || !MarketAccessPolicy.isWithinStall(region.id,
                player.getBlockX(), player.getBlockZ(), region.x, region.z,
                MarketVendorCatalog.stalls(), 12)) {
            player.sendMessage(Text.literal(
                    "Aproxime-se de uma banca do mercado para negociar."), true);
            VerdenCommands.sendPanel(player, 2);
            return;
        }
        long day = VerdenCalendar.atWorldTicks(player.getServerWorld().getTime()).dayOfWorld();
        // A transação nunca pode remover dinheiro/itens se a chave regional não
        // puder ser persistida no estoque. Consignação já aplica a mesma guarda.
        if (!MarketStockPolicy.isValidMarketKey(region.region, good.id(), day)) {
            player.sendMessage(Text.literal(
                    "O mercado desta localidade está temporariamente indisponível."), true);
            VerdenCommands.sendPanel(player, 2);
            return;
        }
        PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
        List<MarketQuote> quotes = RegionalMarket.snapshot(region.region, day,
                state.worldEvents().activeOn(day, region.region.toLowerCase(java.util.Locale.ROOT)));
        MarketQuote quote = quotes.stream().filter(candidate -> candidate.itemId().equals(good.id()))
                .findFirst().orElse(null);
        if (quote == null) return;

        int stock = state.marketStock(region.region, good.id(), day, quote.stock());
        int listedPrice = RegionalMarket.withStock(quote, stock).priceMonters();
        int reputation = state.regionalReputation(player.getUuid(), region.region);
        int unitPrice = RegionalReputationPolicy.purchasePrice(listedPrice, reputation);
        if ("buy".equals(payload.action())) {
            if (stock <= 0) {
                player.sendMessage(Text.literal("O mercado está sem estoque desse produto hoje."), true);
                VerdenCommands.sendPanel(player);
                return;
            }
            if (!removeItems(player, VerdenWorldMod.MONTER, unitPrice)) {
                player.sendMessage(Text.literal("Você não tem Mønters suficientes."), true);
                return;
            }
            ItemStack purchased = new ItemStack(good.item(), 1);
            NbtCompound purchaseData = new NbtCompound();
            purchaseData.putInt(MARKET_PURCHASE_PRICE, unitPrice);
            purchased.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(purchaseData));
            player.getInventory().offerOrDrop(purchased);
            state.adjustMarketStock(region.region, good.id(), day, quote.stock(), -1);
            player.sendMessage(Text.literal("Compra realizada: 1 " + good.item().getName().getString()
                    + " por " + unitPrice + " Mønters.").formatted(Formatting.GREEN), true);
        } else {
            // Não pagar por uma mercadoria que o estoque regional não pode receber.
            if (!MarketStockPolicy.canAcceptSale(stock)) {
                player.sendMessage(Text.translatable("message.verden_world.market_full"), true);
                VerdenCommands.sendPanel(player, 2);
                return;
            }
            SaleItem sold = removeOneForSale(player, good.item());
            if (!sold.removed()) {
                player.sendMessage(Text.literal("Você não possui esse item para vender."), true);
                return;
            }
            int payout = RegionalReputationPolicy.salePrice(listedPrice, reputation, sold.acquisitionPrice());
            player.getInventory().offerOrDrop(new ItemStack(VerdenWorldMod.MONTER, payout));
            state.adjustMarketStock(region.region, good.id(), day, quote.stock(), 1);
            player.sendMessage(Text.literal("Venda realizada: 1 " + good.item().getName().getString()
                    + " por " + payout + " Mønters.").formatted(Formatting.GREEN), true);
        }
        VerdenCommands.sendPanel(player);
    }

    /**
     * Remove uma unidade e recupera o custo de compra gravado no próprio item.
     * O componente mantém lotes comprados separados de itens obtidos por crafting,
     * exploração ou outras fontes.
     */
    private static SaleItem removeOneForSale(ServerPlayerEntity player, Item item) {
        for (int slot = 0; slot < player.getInventory().size(); slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (!stack.isOf(item) || stack.isEmpty()) continue;

            int acquisitionPrice = -1;
            NbtComponent component = stack.get(DataComponentTypes.CUSTOM_DATA);
            if (component != null) {
                NbtCompound data = component.copyNbt();
                if (data.contains(MARKET_PURCHASE_PRICE)) {
                    int savedPrice = data.getInt(MARKET_PURCHASE_PRICE);
                    if (savedPrice > 0) acquisitionPrice = savedPrice;
                }
            }

            stack.decrement(1);
            if (stack.isEmpty()) player.getInventory().setStack(slot, ItemStack.EMPTY);
            player.getInventory().markDirty();
            return new SaleItem(true, acquisitionPrice);
        }
        return new SaleItem(false, -1);
    }

    private static boolean removeItems(ServerPlayerEntity player, Item item, int amount) {
        int available = 0;
        for (int slot = 0; slot < player.getInventory().size(); slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (stack.isOf(item)) available += stack.getCount();
        }
        if (available < amount) return false;
        int remaining = amount;
        for (int slot = 0; slot < player.getInventory().size() && remaining > 0; slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (!stack.isOf(item)) continue;
            int removed = Math.min(remaining, stack.getCount());
            stack.decrement(removed);
            if (stack.isEmpty()) player.getInventory().setStack(slot, ItemStack.EMPTY);
            remaining -= removed;
        }
        if (remaining == 0) player.getInventory().markDirty();
        return remaining == 0;
    }
}
