package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.MarketConsignmentPolicy;
import io.github.lukvi.verdenworld.core.MarketVendorCatalog;
import io.github.lukvi.verdenworld.core.WorkshopProductionPolicy;
import io.github.lukvi.verdenworld.core.WorkshopStoragePolicy;
import io.github.lukvi.verdenworld.core.WorkshopSearchPolicy;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Nameable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.Mutable;

import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Produção física de pequena escala: o morador precisa estar junto à sua oficina
 * e a um baú/barril próximo. Entradas são consumidas e saídas ficam no inventário.
 */
public final class ResidentWorkshopService {
    private static final long FAILED_SEARCH_RETRY_TICKS = 100L;
    private record FailedSearchKey(UUID residentId, String dimension) { }
    private static final int MAX_FAILED_SEARCH_CACHE = 512;
    private static final Map<FailedSearchKey, Long> LAST_FAILED_SEARCH_TICKS = new LinkedHashMap<>(64, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<FailedSearchKey, Long> eldest) {
            return size() > MAX_FAILED_SEARCH_CACHE;
        }
    };

    private ResidentWorkshopService() { }

    public static boolean tryProduce(ServerWorld world, VerdenResidentEntity resident) {
        if (resident == null || !resident.isAlive() || resident.isRemoved()) return false;
        long now = world.getTime();
        long minimumCooldown = WorkshopProductionPolicy.minimumCooldownTicks(resident.getProfileId());
        if (minimumCooldown == Long.MAX_VALUE
                || !resident.canProduceWorkshopAt(now, minimumCooldown)) return false;
        FailedSearchKey searchKey = new FailedSearchKey(resident.getUuid(),
                world.getRegistryKey().getValue().toString());
        long lastFailedSearch = LAST_FAILED_SEARCH_TICKS.getOrDefault(searchKey, Long.MIN_VALUE);
        if (!WorkshopSearchPolicy.shouldSearch(now, lastFailedSearch, FAILED_SEARCH_RETRY_TICKS)) return false;

        Station station = findStation(world, resident);
        if (station == null) {
            LAST_FAILED_SEARCH_TICKS.put(searchKey, now);
            return false;
        }
        LAST_FAILED_SEARCH_TICKS.remove(searchKey);
        WorkshopProductionPolicy.Recipe recipe = station.recipe();
        if (recipe == null || !resident.canProduceWorkshopAt(now, recipe.cooldownTicks())) return false;

        Inventory storage = station.storage();
        Item output = item(recipe.outputItemId());
        if (output == null) return false;
        List<Item> inputs = new ArrayList<>(recipe.inputs().size());
        for (WorkshopProductionPolicy.Ingredient ingredient : recipe.inputs()) {
            Item input = item(ingredient.itemId());
            if (input == null) return false;
            inputs.add(input);
        }

        // A busca da estação já valida insumos e espaço, mas o inventário pode
        // mudar entre a descoberta e a produção. Trate a troca como transação:
        // se qualquer quantidade divergir, restaure exatamente os slots originais.
        List<ItemStack> before = new ArrayList<>(storage.size());
        for (int slot = 0; slot < storage.size(); slot++) {
            before.add(storage.getStack(slot).copy());
        }

        for (int index = 0; index < recipe.inputs().size(); index++) {
            WorkshopProductionPolicy.Ingredient ingredient = recipe.inputs().get(index);
            int removed = removeItems(storage, inputs.get(index), ingredient.count());
            if (removed != ingredient.count()) {
                restoreStorage(storage, before);
                return false;
            }
        }
        int inserted = insertItems(storage, output, recipe.outputCount());
        if (inserted != recipe.outputCount()) {
            restoreStorage(storage, before);
            return false;
        }

        storage.markDirty();
        resident.markWorkshopProduction(now);
        return true;
    }

    private record Station(BlockPos position, String id, Inventory storage,
                           WorkshopProductionPolicy.Recipe recipe) { }

    private static Station findStation(ServerWorld world, VerdenResidentEntity resident) {
        Station best = null;
        double bestDistance = Double.MAX_VALUE;
        BlockPos origin = resident.getBlockPos();
        Mutable cursor = new Mutable();
        for (int dx = -3; dx <= 3; dx++) for (int dy = -2; dy <= 2; dy++)
            for (int dz = -3; dz <= 3; dz++) {
                cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                if (!world.getChunkManager().isChunkLoaded(cursor.getX() >> 4, cursor.getZ() >> 4)) continue;
                String id = stationId(world, cursor);
                if (id == null) continue;
                // Um mesmo posto pode executar várias etapas do ofício. A primeira
                // receita cujos insumos e espaço de saída existem no depósito é a
                // etapa pronta; receitas sem materiais não bloqueiam as seguintes.
                for (WorkshopProductionPolicy.Recipe recipe
                        : WorkshopProductionPolicy.recipes(resident.getProfileId(), id)) {
                    // Não deixe uma etapa com recarga longa bloquear outra receita
                    // pronta no mesmo posto (ex.: móveis e caixotes do carpinteiro).
                    if (!resident.canProduceWorkshopAt(world.getTime(), recipe.cooldownTicks())) continue;
                    Item output = item(recipe.outputItemId());
                    if (output == null) continue;

                    Inventory storage = findStorage(world, cursor, recipe.inputs(),
                            output, recipe.outputCount());
                    if (storage == null) continue;
                    double distance = resident.squaredDistanceTo(cursor.getX() + 0.5,
                            cursor.getY() + 0.5, cursor.getZ() + 0.5);
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        best = new Station(cursor.toImmutable(), id, storage, recipe);
                    }
                    break;
                }
            }
        return best;
    }

    private static String stationId(ServerWorld world, BlockPos pos) {
        var state = world.getBlockState(pos);
        if (state.isOf(Blocks.FURNACE)) return "minecraft:furnace";
        if (state.isOf(Blocks.SMOKER)) return "minecraft:smoker";
        if (state.isOf(Blocks.BLAST_FURNACE)) return "minecraft:blast_furnace";
        if (state.isOf(Blocks.COMPOSTER)) return "minecraft:composter";
        if (state.isOf(Blocks.CRAFTING_TABLE)) return "minecraft:crafting_table";
        if (state.isOf(Blocks.STONECUTTER)) return "minecraft:stonecutter";
        if (state.isOf(Blocks.LOOM)) return "minecraft:loom";
        return null;
    }

    private static Inventory findStorage(ServerWorld world, BlockPos station,
                                          List<WorkshopProductionPolicy.Ingredient> inputs,
                                          Item output, int outputCount) {
        Inventory best = null;
        double bestDistance = Double.MAX_VALUE;
        boolean bestIsMarketConsignment = false;
        Mutable cursor = new Mutable();
        for (int dx = -4; dx <= 4; dx++) for (int dy = -2; dy <= 2; dy++)
            for (int dz = -4; dz <= 4; dz++) {
                cursor.set(station.getX() + dx, station.getY() + dy, station.getZ() + dz);
                if (!world.getChunkManager().isChunkLoaded(cursor.getX() >> 4, cursor.getZ() >> 4)) continue;
                var state = world.getBlockState(cursor);
                if (!state.isOf(Blocks.CHEST) && !state.isOf(Blocks.BARREL)) continue;
                BlockEntity blockEntity = world.getBlockEntity(cursor);
                if (!(blockEntity instanceof Inventory inventory)) continue;
                List<Integer> availableInputs = new ArrayList<>(inputs.size());
                List<Integer> requiredInputs = new ArrayList<>(inputs.size());
                boolean supportedInputs = true;
                for (WorkshopProductionPolicy.Ingredient ingredient : inputs) {
                    Item input = item(ingredient.itemId());
                    if (input == null) {
                        supportedInputs = false;
                        break;
                    }
                    availableInputs.add(availableCount(inventory, input));
                    requiredInputs.add(ingredient.count());
                }
                if (!supportedInputs || !WorkshopStoragePolicy.canProduce(availableInputs,
                        freeCapacity(inventory, output), requiredInputs, outputCount)) continue;

                // Se houver um depósito explicitamente marcado e alcançável pela
                // coleta do mercado, a oficina o prioriza. Baús comuns continuam
                // funcionando como alternativa e nunca são consignados por acidente.
                boolean marketConsignment = isMarketConsignmentStorage(world, cursor, blockEntity);
                double distance = cursor.getSquaredDistance(station);
                if (best == null
                        || WorkshopStoragePolicy.shouldPreferConsignmentStorage(
                                marketConsignment, marketConsignment, bestIsMarketConsignment)
                        || (marketConsignment == bestIsMarketConsignment && distance < bestDistance)) {
                    bestDistance = distance;
                    best = inventory;
                    bestIsMarketConsignment = marketConsignment;
                }
            }
        return best;
    }

    /** O depósito só conta como ligado ao mercado se a coleta existente o alcança. */
    private static boolean isMarketConsignmentStorage(ServerWorld world, BlockPos storage,
                                                       BlockEntity blockEntity) {
        if (!(blockEntity instanceof Nameable nameable)) return false;
        var customName = nameable.getCustomName();
        if (!MarketConsignmentPolicy.isConsignmentContainer(
                customName == null ? null : customName.getString())) return false;

        for (MarketVendorCatalog.Stall stall : MarketVendorCatalog.stalls()) {
            Location location = VerdenWorldMod.terrain().byId.get(stall.locationId());
            if (location == null || location.pending) continue;
            int x = location.x + stall.xOffset();
            int z = location.z + stall.zOffset();
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;
            int y = world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (Math.abs(storage.getX() - x) <= 4
                    && Math.abs(storage.getZ() - z) <= 4
                    && Math.abs(storage.getY() - y) <= 2) return true;
        }
        return false;
    }

    private static Item item(String id) {
        return switch (id) {
            case "minecraft:wheat" -> Items.WHEAT;
            case "minecraft:bowl" -> Items.BOWL;
            case "minecraft:cooked_beef" -> Items.COOKED_BEEF;
            case "minecraft:bread" -> Items.BREAD;
            case "minecraft:wheat_seeds" -> Items.WHEAT_SEEDS;
            case "minecraft:carrot" -> Items.CARROT;
            case "minecraft:potato" -> Items.POTATO;
            case "minecraft:baked_potato" -> Items.BAKED_POTATO;
            case "minecraft:bone_meal" -> Items.BONE_MEAL;
            case "minecraft:oak_log" -> Items.OAK_LOG;
            case "minecraft:oak_planks" -> Items.OAK_PLANKS;
            case "minecraft:stick" -> Items.STICK;
            case "verden_world:tavern_table" -> VerdenWorldMod.TAVERN_TABLE_ITEM;
            case "verden_world:tavern_stool" -> VerdenWorldMod.TAVERN_STOOL_ITEM;
            case "verden_world:wooden_crate" -> VerdenWorldMod.WOODEN_CRATE_ITEM;
            case "verden_world:travel_stew" -> VerdenWorldMod.TRAVEL_STEW;
            default -> null;
        };
    }

    private static int availableCount(Inventory inventory, Item item) {
        int available = 0;
        for (int slot = 0; slot < inventory.size(); slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (stack.isOf(item)) available += stack.getCount();
        }
        return available;
    }

    private static int freeCapacity(Inventory inventory, Item item) {
        int capacity = 0;
        ItemStack probe = new ItemStack(item);
        int inventoryLimit = inventory.getMaxCountPerStack();
        for (int slot = 0; slot < inventory.size(); slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (!inventory.isValid(slot, probe)) continue;
            if (stack.isEmpty()) capacity += Math.min(item.getMaxCount(), inventoryLimit);
            else if (stack.isOf(item)) {
                int slotLimit = Math.min(stack.getMaxCount(), inventoryLimit);
                capacity += Math.max(0, slotLimit - stack.getCount());
            }
        }
        return capacity;
    }

    private static int removeItems(Inventory inventory, Item item, int amount) {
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

    private static int insertItems(Inventory inventory, Item item, int amount) {
        int remaining = amount;
        int inventoryLimit = inventory.getMaxCountPerStack();
        for (int slot = 0; slot < inventory.size() && remaining > 0; slot++) {
            ItemStack stack = inventory.getStack(slot);
            ItemStack probe = new ItemStack(item);
            if (!inventory.isValid(slot, probe)) continue;
            if (stack.isEmpty()) {
                int inserted = Math.min(remaining, Math.min(item.getMaxCount(), inventoryLimit));
                if (inserted <= 0) continue;
                inventory.setStack(slot, new ItemStack(item, inserted));
                remaining -= inserted;
            } else if (stack.isOf(item)) {
                int slotLimit = Math.min(stack.getMaxCount(), inventoryLimit);
                int inserted = Math.min(remaining, Math.max(0, slotLimit - stack.getCount()));
                if (inserted <= 0) continue;
                stack.increment(inserted);
                remaining -= inserted;
            }
        }
        return amount - remaining;
    }

    private static void restoreStorage(Inventory inventory, List<ItemStack> snapshot) {
        for (int slot = 0; slot < snapshot.size(); slot++) {
            inventory.setStack(slot, snapshot.get(slot).copy());
        }
        inventory.markDirty();
    }
}
