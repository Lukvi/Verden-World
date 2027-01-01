package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** A folhagem avermelhada da árvore do lago na Interseção dos Rios. */
public final class IntersectionBlocks {
    private IntersectionBlocks() { }

    public static void register() {
        Block leaves = Registry.register(Registries.BLOCK, VerdenWorldMod.id("folhas_rubras"),
                new LeavesBlock(AbstractBlock.Settings.copy(Blocks.OAK_LEAVES)));
        Item item = Registry.register(Registries.ITEM, VerdenWorldMod.id("folhas_rubras"),
                new BlockItem(leaves, new Item.Settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(entries -> entries.add(item));
    }
}
