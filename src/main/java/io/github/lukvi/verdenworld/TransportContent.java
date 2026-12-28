package io.github.lukvi.verdenworld;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Blocos de estrada. Andar sobre eles é um pouco mais rápido. */
public final class TransportContent {
    private TransportContent() { }

    public static void register() {
        add("estrada_pavimento");
        add("estrada_sulco");
    }

    private static void add(String name) {
        Block block = Registry.register(Registries.BLOCK, VerdenWorldMod.id(name),
                new Block(AbstractBlock.Settings.copy(Blocks.COBBLESTONE).velocityMultiplier(1.1F)));
        Item item = Registry.register(Registries.ITEM, VerdenWorldMod.id(name),
                new BlockItem(block, new Item.Settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(entries -> entries.add(item));
    }
}
