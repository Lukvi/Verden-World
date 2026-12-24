package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.MarketConsignmentPolicy;
import io.github.lukvi.verdenworld.core.MarketQuote;
import io.github.lukvi.verdenworld.core.MarketStockPolicy;
import io.github.lukvi.verdenworld.core.MarketVendorCatalog;
import io.github.lukvi.verdenworld.core.RegionalMarket;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Nameable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Consignação física de produtos fabricados: itens depositados em baús/barris
 * junto às bancas são removidos do inventário e convertidos em estoque regional.
 * É uma adaptação de gameplay, não uma afirmação de logística canônica.
 */
public final class MarketConsignmentService {
    private record Product(String itemId, Item item) { }
    private record StorageAt(BlockPos position, Inventory inventory) { }

    // Saídas correspondentes às oficinas de Amália, Tomás e Ivo.
    private static final List<Product> PRODUCTS = List.of(
            new Product("minecraft:bread", Items.BREAD),
            new Product("minecraft:bone_meal", Items.BONE_MEAL),
            new Product("minecraft:oak_planks", Items.OAK_PLANKS),
            new Product("minecraft:baked_potato", Items.BAKED_POTATO),
            new Product("verden_world:travel_stew", VerdenWorldMod.TRAVEL_STEW),
            new Product("verden_world:wooden_crate", VerdenWorldMod.WOODEN_CRATE_ITEM),
            new Product("verden_world:tavern_stool", VerdenWorldMod.TAVERN_STOOL_ITEM),
            new Product("verden_world:tavern_table", VerdenWorldMod.TAVERN_TABLE_ITEM)
    );

    private MarketConsignmentService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(MarketConsignmentService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD
                || Math.floorMod(world.getTime(), 200L) != 0L
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;

        long day = VerdenCalendar.atWorldTicks(world.getTime()).dayOfWorld();
        PlayerProgressState state = PlayerProgressState.get(world);
        Set<BlockPos> processedStorage = new HashSet<>();
        Map<String, Integer> transferredThisCycle = new HashMap<>();

        for (MarketVendorCatalog.Stall stall : MarketVendorCatalog.stalls()) {
            Location location = VerdenWorldMod.terrain().byId.get(stall.locationId());
            if (location == null || location.pending) continue;
            int x = location.x + stall.xOffset();
            int z = location.z + stall.zOffset();
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;

            BlockPos stallPosition = new BlockPos(x, world.getTopY(
                    net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            List<StorageAt> storages = findStorages(world, stallPosition).stream()
                    .filter(storage -> processedStorage.add(storage.position())).toList();
            if (storages.isEmpty()) continue;

            String region = MarketConsignmentPolicy.normalizeRegion(location.region);
            // Localidades incompletas não podem interromper a coleta das demais bancas.
            if (region == null) continue;
            List<MarketQuote> quotes = RegionalMarket.snapshot(region, day,
                    state.worldEvents().activeOn(day, region));
            for (Product product : PRODUCTS) {
                // Nunca retirar mercadoria física se a chave não puder ser persistida.
                if (!MarketStockPolicy.isValidMarketKey(region, product.itemId(), day)) continue;
                MarketQuote quote = quotes.stream()
                        .filter(candidate -> candidate.itemId().equals(product.itemId()))
                        .findFirst().orElse(null);
                if (quote == null) continue;

                String cycleKey = region.trim().toLowerCase(java.util.Locale.ROOT)
                        + "|" + product.itemId();
                int remainingQuota = MarketConsignmentPolicy.MAX_UNITS_PER_ITEM_PER_CYCLE
                        - transferredThisCycle.getOrDefault(cycleKey, 0);
                for (StorageAt storage : storages) {
                    if (remainingQuota <= 0) break;
                    int available = count(storage.inventory(), product.item());
                    int current = state.marketStock(region, product.itemId(), day, quote.stock());
                    int transfer = MarketConsignmentPolicy.transferCount(
                            available, current, MarketStockPolicy.MAX_STOCK, remainingQuota);
                    if (transfer <= 0) continue;

                    // Credita somente a quantidade efetivamente removida. Mesmo que
                    // um inventário mude durante a operação, nunca criamos estoque sem
                    // retirar a mercadoria física correspondente.
                    int removed = remove(storage.inventory(), product.item(), transfer);
                    if (removed <= 0) continue;
                    storage.inventory().markDirty();
                    int updatedStock = state.adjustMarketStock(
                            region, product.itemId(), day, quote.stock(), removed);
                    int credited = updatedStock - current;
                    if (credited < removed) {
                        // O limite persistente pode rejeitar parte do lote; devolvemos
                        // a diferença ao mesmo depósito para não destruir mercadorias.
                        restore(world, storage.position(), storage.inventory(), product.item(),
                                removed - Math.max(0, credited));
                        storage.inventory().markDirty();
                    }
                    if (credited <= 0) continue;
                    transferredThisCycle.merge(cycleKey, credited, Integer::sum);
                    remainingQuota -= credited;
                }
            }
        }
    }

    private static List<StorageAt> findStorages(ServerWorld world, BlockPos stall) {
        List<StorageAt> found = new java.util.ArrayList<>();
        Mutable cursor = new Mutable();
        for (int dx = -4; dx <= 4; dx++) for (int dy = -2; dy <= 2; dy++)
            for (int dz = -4; dz <= 4; dz++) {
                cursor.set(stall.getX() + dx, stall.getY() + dy, stall.getZ() + dz);
                if (!world.getChunkManager().isChunkLoaded(cursor.getX() >> 4, cursor.getZ() >> 4)) continue;
                var block = world.getBlockState(cursor);
                if (!block.isOf(Blocks.CHEST) && !block.isOf(Blocks.BARREL)) continue;
                BlockEntity entity = world.getBlockEntity(cursor);
                if (!(entity instanceof Inventory inventory)
                        || !(entity instanceof Nameable nameable)
                        || !MarketConsignmentPolicy.isConsignmentContainer(
                                nameable.getCustomName() == null ? null : nameable.getCustomName().getString())
                        || !containsConsignableProduct(inventory)) continue;
                found.add(new StorageAt(cursor.toImmutable(), inventory));
            }
        found.sort(java.util.Comparator.comparingDouble(storage ->
                storage.position().getSquaredDistance(stall)));
        return found;
    }

    private static boolean containsConsignableProduct(Inventory inventory) {
        for (Product product : PRODUCTS) if (count(inventory, product.item()) > 0) return true;
        return false;
    }

    private static int count(Inventory inventory, Item item) {
        int total = 0;
        for (int slot = 0; slot < inventory.size(); slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (stack.isOf(item)) total += stack.getCount();
        }
        return total;
    }

    private static int remove(Inventory inventory, Item item, int amount) {
        int remaining = amount;
        for (int slot = 0; slot < inventory.size() && remaining > 0; slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (!stack.isOf(item)) continue;
            int removed = Math.min(remaining, stack.getCount());
            stack.decrement(removed);
            if (stack.isEmpty()) inventory.setStack(slot, ItemStack.EMPTY);
            remaining -= removed;
        }
        return amount - remaining;
    }

    private static void restore(ServerWorld world, BlockPos position, Inventory inventory,
                                Item item, int amount) {
        int remaining = amount;
        for (int slot = 0; slot < inventory.size() && remaining > 0; slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (!stack.isEmpty() && !stack.isOf(item)) continue;
            int capacity = stack.isEmpty() ? item.getMaxCount() : stack.getMaxCount() - stack.getCount();
            int restored = Math.min(remaining, Math.max(0, capacity));
            if (restored <= 0) continue;
            if (stack.isEmpty()) inventory.setStack(slot, new ItemStack(item, restored));
            else stack.increment(restored);
            remaining -= restored;
        }
        // Se outro sistema ocupou o espaço durante a operação, devolvemos o
        // excedente como entidade no próprio depósito em vez de descartá-lo.
        if (remaining > 0) {
            world.spawnEntity(new ItemEntity(world, position.getX() + 0.5,
                    position.getY() + 0.5, position.getZ() + 0.5,
                    new ItemStack(item, remaining)));
        }
    }

}
