package io.github.lukvi.verdenworld.item;

import net.minecraft.block.BlockState;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * Corda de escalada portátil. Ancorada numa face vertical, instala uma pequena
 * sequência de degraus de escada contra a mesma parede.
 */
public final class TravelerRopeItem extends Item {
    private static final int MAX_SEGMENTS = 4;

    public TravelerRopeItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        PlayerEntity player = context.getPlayer();
        Direction face = context.getSide();
        if (!face.getAxis().isHorizontal()) {
            if (player == null) return ActionResult.FAIL;
            face = player.getHorizontalFacing().getOpposite();
        }

        BlockPos first = context.getBlockPos().offset(face);
        BlockState ladder = Blocks.LADDER.getDefaultState().with(LadderBlock.FACING, face);
        int placeCount = 0;
        for (int i = 0; i < MAX_SEGMENTS; i++) {
            BlockPos pos = first.up(i);
            BlockState existing = world.getBlockState(pos);
            if (!existing.isReplaceable() || !ladder.canPlaceAt(world, pos)) break;
            placeCount++;
        }
        if (placeCount == 0) return ActionResult.FAIL;

        if (!world.isClient) {
            for (int i = 0; i < placeCount; i++) {
                BlockPos pos = first.up(i);
                if (!world.setBlockState(pos, ladder)) {
                    for (int rollback = 0; rollback < i; rollback++) {
                        world.breakBlock(first.up(rollback), false);
                    }
                    return ActionResult.FAIL;
                }
            }
            world.playSound(null, first, SoundEvents.BLOCK_LADDER_PLACE,
                    SoundCategory.BLOCKS, 0.9F, 0.9F + world.getRandom().nextFloat() * 0.2F);
            if (player == null || !player.getAbilities().creativeMode) {
                context.getStack().decrement(1);
            }
        }
        return ActionResult.success(world.isClient);
    }
}
