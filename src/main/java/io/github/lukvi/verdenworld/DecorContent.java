package io.github.lukvi.verdenworld;

import io.github.lukvi.verdenworld.block.FlameDecorBlock;
import io.github.lukvi.verdenworld.block.HearthBlock;
import io.github.lukvi.verdenworld.block.KingdomGateBlock;
import io.github.lukvi.verdenworld.block.SeatDecorBlock;
import io.github.lukvi.verdenworld.block.WallBannerBlock;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CarpetBlock;
import net.minecraft.block.PillarBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.TransparentBlock;
import net.minecraft.block.WallBlock;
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
        for (String kingdom : new String[] {"jord", "nagdaar", "veroogh", "flerin"})
            add("portao_" + kingdom, new KingdomGateBlock(
                    Block.Settings.copy(Blocks.IRON_BLOCK).strength(-1.0F, 3600000.0F).nonOpaque()));
        Block marble = add("marmore_montainezz", new Block(Block.Settings.copy(Blocks.CALCITE).strength(1.5F)));
        Block bricks = add("marmore_tijolos", new Block(Block.Settings.copy(marble)));
        add("marmore_lavrado", new Block(Block.Settings.copy(marble)));
        add("marmore_coluna", new PillarBlock(Block.Settings.copy(marble)));
        add("marmore_escada", new StairsBlock(bricks.getDefaultState(), Block.Settings.copy(marble)) { });
        add("marmore_laje", new SlabBlock(Block.Settings.copy(marble)));

        add("pedra_negra_nagdaar", new Block(Block.Settings.copy(Blocks.BLACKSTONE)));
        Block dark = add("pedra_negra_tijolos", new Block(Block.Settings.copy(Blocks.BLACKSTONE)));
        add("pedra_negra_rachada", new Block(Block.Settings.copy(Blocks.BLACKSTONE)));
        add("pedra_negra_lavrada", new Block(Block.Settings.copy(Blocks.BLACKSTONE)));
        add("pedra_negra_escada", new StairsBlock(dark.getDefaultState(), Block.Settings.copy(Blocks.BLACKSTONE)) { });
        add("pedra_negra_laje", new SlabBlock(Block.Settings.copy(Blocks.BLACKSTONE)));
        add("pedra_negra_muro", new WallBlock(Block.Settings.copy(Blocks.BLACKSTONE).solid()));

        add("arenito_lavrado_flerin", new Block(Block.Settings.copy(Blocks.CHISELED_SANDSTONE)));
        add("vitral_purpura", new TransparentBlock(Block.Settings.copy(Blocks.PURPLE_STAINED_GLASS)) { });
        add("candelabro_veroogh", new FlameDecorBlock(
                Block.Settings.copy(Blocks.LANTERN).luminance(state -> 12),
                new DustParticleEffect(new Vector3f(0.66F, 0.36F, 0.95F), 0.7F),
                Block.createCuboidShape(2, 0, 5, 14, 16, 11),
                new double[][] {{3.5 / 16.0, 0.92, 0.5}, {0.5, 1.04, 0.5}, {12.5 / 16.0, 0.92, 0.5}}));
        add("poste_chama_palida", new FlameDecorBlock(
                Block.Settings.copy(Blocks.LANTERN).luminance(state -> 14),
                ParticleTypes.END_ROD, Block.createCuboidShape(3, 0, 3, 13, 16, 13),
                new double[][] {{0.5, 0.6, 0.5}}));
        add("braseiro_ferro", new FlameDecorBlock(
                Block.Settings.copy(Blocks.LANTERN).luminance(state -> 15),
                ParticleTypes.FLAME, Block.createCuboidShape(1, 0, 1, 15, 13, 15),
                new double[][] {{0.35, 0.8, 0.4}, {0.65, 0.78, 0.6}, {0.5, 0.82, 0.5}}));
        add("vaso_ipe", new FlameDecorBlock(
                Block.Settings.copy(Blocks.FLOWER_POT), ParticleTypes.CHERRY_LEAVES,
                Block.createCuboidShape(3.5, 0, 3.5, 12.5, 16, 12.5), new double[][] {}));
        add("ipe_folhas", new net.minecraft.block.CherryLeavesBlock(Block.Settings.copy(Blocks.CHERRY_LEAVES)));
        add("estandarte_jord", new WallBannerBlock(
                Block.Settings.copy(Blocks.BLACK_WOOL).noCollision().nonOpaque()));
        add("estandarte_flerin", new WallBannerBlock(
                Block.Settings.copy(Blocks.RED_WOOL).noCollision().nonOpaque()));

        add("lustre_cristal", new FlameDecorBlock(
                Block.Settings.copy(Blocks.LANTERN).luminance(state -> 15),
                ParticleTypes.END_ROD, Block.createCuboidShape(2, 0, 2, 14, 16, 14),
                new double[][] {{0.5, 0.05, 0.5}}));
        add("poltrona_real", new SeatDecorBlock(Block.Settings.copy(Blocks.OAK_PLANKS).nonOpaque()));
        add("trono_real", new SeatDecorBlock(Block.Settings.copy(Blocks.GOLD_BLOCK).nonOpaque()));
        add("tapecaria_flerin", new WallBannerBlock(
                Block.Settings.copy(Blocks.RED_WOOL).noCollision().nonOpaque()));
        add("tapete_real", new CarpetBlock(Block.Settings.copy(Blocks.RED_CARPET)) { });
        add("cristal_yettus", new FlameDecorBlock(
                Block.Settings.copy(Blocks.AMETHYST_CLUSTER).luminance(state -> 9).nonOpaque(),
                new DustParticleEffect(new Vector3f(1.0F, 0.74F, 0.30F), 0.6F),
                Block.createCuboidShape(3, 0, 3, 13, 14, 13), new double[][] {{0.5, 0.9, 0.5}}));

        add("barril_porto", new Block(Block.Settings.copy(Blocks.BARREL).nonOpaque()));
        add("caixa_peixe", new SeatDecorBlock(Block.Settings.copy(Blocks.BARREL).nonOpaque()));
        add("cabeco_amarracao", new SeatDecorBlock(Block.Settings.copy(Blocks.CHAIN).nonOpaque()));
        add("ancora", new WallBannerBlock(Block.Settings.copy(Blocks.CHAIN).noCollision().nonOpaque()));
        add("rede_pesca", new WallBannerBlock(Block.Settings.copy(Blocks.COBWEB).noCollision().nonOpaque()));

        add("lareira_pedra", new HearthBlock(
                Block.Settings.copy(Blocks.STONE_BRICKS).luminance(state -> 14).nonOpaque()));
        add("mesa_mapas", new Block(Block.Settings.copy(Blocks.OAK_PLANKS).nonOpaque()));
        add("estante_grimorios", new SeatDecorBlock(Block.Settings.copy(Blocks.BOOKSHELF).nonOpaque()));
        add("canecas", new Block(Block.Settings.copy(Blocks.FLOWER_POT).nonOpaque()));

        Registry.register(Registries.ITEM_GROUP, VerdenWorldMod.id("decoracao"), FabricItemGroup.builder()
                .displayName(Text.translatable("itemGroup.verden_world.decoracao"))
                .icon(() -> new ItemStack(ITEMS.get(2)))
                .entries((context, entries) -> ITEMS.forEach(entries::add))
                .build());
    }

    private static Block add(String name, Block block) {
        Registry.register(Registries.BLOCK, VerdenWorldMod.id(name), block);
        ITEMS.add(Registry.register(Registries.ITEM, VerdenWorldMod.id(name),
                new BlockItem(block, new Item.Settings())));
        return block;
    }
}
