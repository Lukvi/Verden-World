package io.github.lukvi.verdenworld.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;

/** Banqueta baixa de madeira para compor o mobiliário próprio da taverna de Villaes. */
public final class TavernStoolBlock extends Block {
    private static final VoxelShape SHAPE = VoxelShapes.union(
            Block.createCuboidShape(2, 8, 2, 14, 12, 14),
            Block.createCuboidShape(3, 0, 3, 5, 8, 5),
            Block.createCuboidShape(11, 0, 3, 13, 8, 5),
            Block.createCuboidShape(3, 0, 11, 5, 8, 13),
            Block.createCuboidShape(11, 0, 11, 13, 8, 13));

    public TavernStoolBlock(Settings settings) {
        super(settings);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }
}
