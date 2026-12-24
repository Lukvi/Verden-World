package io.github.lukvi.verdenworld.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;

/** Banco público de madeira, com volume cúbico próprio e colisão sob o assento. */
public final class VerdenBenchBlock extends Block {
    private static final VoxelShape SHAPE = VoxelShapes.union(
            VoxelShapes.cuboid(1.0D / 16.0D, 7.0D / 16.0D, 3.0D / 16.0D, 15.0D / 16.0D, 10.0D / 16.0D, 13.0D / 16.0D),
            VoxelShapes.cuboid(2.0D / 16.0D, 0.0D, 4.0D / 16.0D, 4.0D / 16.0D, 7.0D / 16.0D, 6.0D / 16.0D),
            VoxelShapes.cuboid(12.0D / 16.0D, 0.0D, 4.0D / 16.0D, 14.0D / 16.0D, 7.0D / 16.0D, 6.0D / 16.0D),
            VoxelShapes.cuboid(2.0D / 16.0D, 0.0D, 10.0D / 16.0D, 4.0D / 16.0D, 7.0D / 16.0D, 12.0D / 16.0D),
            VoxelShapes.cuboid(12.0D / 16.0D, 0.0D, 10.0D / 16.0D, 14.0D / 16.0D, 7.0D / 16.0D, 12.0D / 16.0D),
            VoxelShapes.cuboid(1.0D / 16.0D, 9.0D / 16.0D, 11.0D / 16.0D, 15.0D / 16.0D, 15.0D / 16.0D, 13.0D / 16.0D));

    public VerdenBenchBlock(Settings settings) { super(settings); }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }
}
