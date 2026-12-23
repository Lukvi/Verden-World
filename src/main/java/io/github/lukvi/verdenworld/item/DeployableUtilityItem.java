package io.github.lukvi.verdenworld.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Ferramenta de campo que instala uma estrutura simples no bloco adjacente.
 * A colocação respeita substituibilidade, suporte do bloco e modo criativo.
 */
public final class DeployableUtilityItem extends Item {
    private final Block placedBlock;

    public DeployableUtilityItem(Block placedBlock, Settings settings) {
        super(settings);
        this.placedBlock = placedBlock;
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos targetPos = context.getBlockPos().offset(context.getSide());
        BlockState targetState = world.getBlockState(targetPos);
        BlockState placementState = placedBlock.getDefaultState();

        if (!targetState.isReplaceable() || !placementState.canPlaceAt(world, targetPos)) {
            return ActionResult.FAIL;
        }

        PlayerEntity player = context.getPlayer();
        if (!world.isClient) {
            if (!world.setBlockState(targetPos, placementState)) {
                return ActionResult.FAIL;
            }
            world.playSound(null, targetPos, SoundEvents.BLOCK_WOOD_PLACE,
                    SoundCategory.BLOCKS, 1.0F, 0.9F + world.getRandom().nextFloat() * 0.2F);
            if (player == null || !player.getAbilities().creativeMode) {
                context.getStack().decrement(1);
            }
        }
        return ActionResult.success(world.isClient);
    }
}
