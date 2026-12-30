package io.github.lukvi.verdenworld.nature;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;

public final class Nature {
    public static Item HERB;

    private Nature() { }

    public static void register() {
        HERB = item("erva_verlaaf", new Item(new Item.Settings()));
        block("lirio_verlaaf", new LilyBlock(plant(10), Block.createCuboidShape(3, 0, 3, 13, 12, 13)));
        block("cogumelo_luar", new GlowPlantBlock(plant(8), Block.createCuboidShape(3, 0, 3, 13, 10, 13),
                ParticleTypes.GLOW, false));
        block("pedra_runica", new GlowPlantBlock(AbstractBlock.Settings.create().strength(2.0F, 6.0F).nonOpaque()
                .luminance(state -> 6).sounds(BlockSoundGroup.STONE),
                Block.createCuboidShape(3, 0, 5, 13, 16, 11), ParticleTypes.WITCH, true));
    }

    private static AbstractBlock.Settings plant(int light) {
        return AbstractBlock.Settings.create().noCollision().breakInstantly().nonOpaque()
                .luminance(state -> light).sounds(BlockSoundGroup.GRASS);
    }

    private static Item item(String name, Item item) {
        Registry.register(Registries.ITEM, VerdenWorldMod.id(name), item);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(entries -> entries.add(item));
        return item;
    }

    private static void block(String name, Block block) {
        Registry.register(Registries.BLOCK, VerdenWorldMod.id(name), block);
        item(name, new BlockItem(block, new Item.Settings()));
    }
}
