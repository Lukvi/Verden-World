package io.github.lukvi.verdenworld;

import io.github.lukvi.verdenworld.block.FlameDecorBlock;
import io.github.lukvi.verdenworld.block.WallBannerBlock;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import org.joml.Vector3f;

/** Blocos decorativos inspirados nas descrições dos livros. */
public final class DecorContent {
    private static final List<Item> ITEMS = new ArrayList<>();

    private DecorContent() { }

    public static void register() {
        add("marmore_montainezz", new Block(Block.Settings.copy(Blocks.CALCITE).strength(1.5F)));
        add("pedra_negra_nagdaar", new Block(Block.Settings.copy(Blocks.BLACKSTONE)));
        add("candelabro_veroogh", new FlameDecorBlock(
                Block.Settings.copy(Blocks.LANTERN).luminance(state -> 12),
                new DustParticleEffect(new Vector3f(0.66F, 0.36F, 0.95F), 0.7F),
                Block.createCuboidShape(2, 0, 5, 14, 16, 11),
                new double[][] {{3 / 16.0, 0.95, 0.5}, {0.5, 1.08, 0.5}, {13 / 16.0, 0.95, 0.5}}));
        add("poste_chama_palida", new FlameDecorBlock(
                Block.Settings.copy(Blocks.LANTERN).luminance(state -> 13),
                ParticleTypes.END_ROD, Block.createCuboidShape(5, 0, 5, 11, 16, 11),
                new double[][] {{0.5, 1.05, 0.5}}));
        add("estandarte_jord", new WallBannerBlock(
                Block.Settings.copy(Blocks.BLACK_WOOL).noCollision().nonOpaque()));
        add("estandarte_flerin", new WallBannerBlock(
                Block.Settings.copy(Blocks.RED_WOOL).noCollision().nonOpaque()));

        Registry.register(Registries.ITEM_GROUP, VerdenWorldMod.id("decoracao"), FabricItemGroup.builder()
                .displayName(Text.translatable("itemGroup.verden_world.decoracao"))
                .icon(() -> new ItemStack(ITEMS.get(ITEMS.size() - 2)))
                .entries((context, entries) -> ITEMS.forEach(entries::add))
                .build());
    }

    private static void add(String name, Block block) {
        Registry.register(Registries.BLOCK, VerdenWorldMod.id(name), block);
        ITEMS.add(Registry.register(Registries.ITEM, VerdenWorldMod.id(name),
                new BlockItem(block, new Item.Settings())));
    }
}
