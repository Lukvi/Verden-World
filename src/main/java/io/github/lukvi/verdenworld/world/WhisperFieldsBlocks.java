package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.ShortPlantBlock;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Plantas dos Campos Sussurrantes. */
public final class WhisperFieldsBlocks {
    private WhisperFieldsBlocks() { }

    public static void register() {
        add("flor_sussurrante", new FlowerBlock(StatusEffects.NIGHT_VISION, 5.0F,
                AbstractBlock.Settings.copy(Blocks.POPPY).luminance(state -> 10)));
        add("capim_dourado", new ShortPlantBlock(AbstractBlock.Settings.copy(Blocks.SHORT_GRASS)) { });
        add("folhas_prateadas", new LeavesBlock(AbstractBlock.Settings.copy(Blocks.OAK_LEAVES)));
    }

    private static void add(String name, Block block) {
        Registry.register(Registries.BLOCK, VerdenWorldMod.id(name), block);
        Item item = Registry.register(Registries.ITEM, VerdenWorldMod.id(name), new BlockItem(block, new Item.Settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(entries -> entries.add(item));
    }
}
