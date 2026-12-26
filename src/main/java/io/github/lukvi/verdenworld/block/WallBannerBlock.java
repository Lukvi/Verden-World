package io.github.lukvi.verdenworld.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

/** Estandarte de parede: um pano fino encostado na face em que foi colocado. */
public final class WallBannerBlock extends HorizontalFacingBlock {
    private static final MapCodec<WallBannerBlock> CODEC = createCodec(WallBannerBlock::new);

    public WallBannerBlock(Settings settings) {
        super(settings);
        setDefaultState(stateManager.getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override protected MapCodec<WallBannerBlock> getCodec() { return CODEC; }

    @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override public BlockState getPlacementState(ItemPlacementContext context) {
        return getDefaultState().with(FACING, context.getHorizontalPlayerFacing().getOpposite());
    }

    @Override protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return switch (state.get(FACING)) {
            case SOUTH -> createCuboidShape(0, 0, 0, 16, 16, 1);
            case EAST -> createCuboidShape(0, 0, 0, 1, 16, 16);
            case WEST -> createCuboidShape(15, 0, 0, 16, 16, 16);
            default -> createCuboidShape(0, 0, 15, 16, 16, 16);
        };
    }
}
