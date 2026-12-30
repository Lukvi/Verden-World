package io.github.lukvi.verdenworld.nature;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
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
        scenery();
        HERB = item("erva_verlaaf", new Item(new Item.Settings()));
        block("lirio_verlaaf", new LilyBlock(plant(10), Block.createCuboidShape(3, 0, 3, 13, 12, 13)));
        block("cogumelo_luar", new GlowPlantBlock(plant(8), Block.createCuboidShape(3, 0, 3, 13, 10, 13),
                ParticleTypes.GLOW, false));
        block("pedra_runica", new GlowPlantBlock(AbstractBlock.Settings.create().strength(2.0F, 6.0F).nonOpaque()
                .luminance(state -> 6).sounds(BlockSoundGroup.STONE),
                Block.createCuboidShape(3, 0, 5, 13, 16, 11), ParticleTypes.WITCH, true));
    }

    private static void scenery() {
        block("chapeu_luar", new Block(AbstractBlock.Settings.create().strength(0.4F).luminance(state -> 9)
                .sounds(BlockSoundGroup.FUNGUS)));
        block("folhas_lilas", new LeavesBlock(AbstractBlock.Settings.copy(Blocks.AZALEA_LEAVES)));
        block("monolito_runico", new GlowPlantBlock(stone(5), Block.createCuboidShape(3, 0, 5, 13, 16, 11),
                ParticleTypes.WITCH, true));
        block("altar_druida", new GlowPlantBlock(stone(8), Block.createCuboidShape(1, 0, 1, 15, 14, 15),
                ParticleTypes.WITCH, true));
        block("cristal_verlaaf", new GlowPlantBlock(plant(14), Block.createCuboidShape(5, 0, 5, 11, 14, 11),
                ParticleTypes.END_ROD, false));
        block("orbe_verlaaf", new GlowPlantBlock(plant(13), Block.createCuboidShape(4, 6, 4, 12, 16, 12),
                ParticleTypes.GLOW, false));
        block("cipo_verlaaf", new GlowPlantBlock(plant(0), Block.createCuboidShape(6, 0, 6, 10, 16, 10),
                ParticleTypes.GLOW, false));
        block("junco_verlaaf", new GlowPlantBlock(plant(0), Block.createCuboidShape(2, 0, 2, 14, 12, 14),
                ParticleTypes.GLOW, false));
        Block floor = new GlowPlantBlock(AbstractBlock.Settings.create().strength(0.5F).nonOpaque()
                .sounds(BlockSoundGroup.MOSS_BLOCK), Block.createCuboidShape(0, 0, 0, 16, 1, 16), ParticleTypes.GLOW, false);
        block("chao_musgoso", floor);
        block("runa_chao", new GlowPlantBlock(AbstractBlock.Settings.create().strength(0.5F).nonOpaque()
                .luminance(state -> 7), Block.createCuboidShape(0, 0, 0, 16, 1, 16), ParticleTypes.WITCH, false));
    }

    private static AbstractBlock.Settings stone(int light) {
        return AbstractBlock.Settings.create().strength(2.0F, 6.0F).nonOpaque().luminance(state -> light)
                .sounds(BlockSoundGroup.STONE);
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
