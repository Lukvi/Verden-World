package io.github.lukvi.verdenworld;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;

/**
 * O que o acampamento, o marco de trilha e a corda deixam no chão: blocos com aparência própria no
 * lugar da fogueira, do lampião e da escada do Minecraft, funcionando como eles.
 */
public final class CampBlocks {
    public static final Block CAMPFIRE = block("fogueira_viajante", new CampfireBlock(true, 1,
            AbstractBlock.Settings.copy(Blocks.CAMPFIRE)));
    public static final Block TRAIL_MARKER = block("marco_trilha", new LanternBlock(
            AbstractBlock.Settings.copy(Blocks.LANTERN)));
    // O construtor de LadderBlock é protegido; a subclasse vazia só o expõe.
    public static final Block ROPE = block("corda_escalada", new LadderBlock(
            AbstractBlock.Settings.copy(Blocks.LADDER)) { });

    private CampBlocks() { }

    private static Block block(String name, Block block) {
        return Registry.register(Registries.BLOCK, VerdenWorldMod.id(name), block);
    }

    static void register() {
        // Soltar qualquer pedaço recolhe a corda inteira, que volta a ser um só item.
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (world.isClient || !state.isOf(ROPE)) return;
            for (int step : new int[]{1, -1}) {
                BlockPos next = pos.up(step);
                while (world.getBlockState(next).isOf(ROPE)) {
                    world.removeBlock(next, false);
                    next = next.up(step);
                }
            }
            if (!player.getAbilities().creativeMode)
                Block.dropStack(world, pos, new ItemStack(VerdenWorldMod.TRAVELER_ROPE));
        });
    }
}
