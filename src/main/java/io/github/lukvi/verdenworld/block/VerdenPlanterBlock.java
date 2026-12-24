package io.github.lukvi.verdenworld.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;

/** Jardineira urbana: o vaso bloqueia passagem, mas a folhagem cúbica não cria uma parede invisível. */
public final class VerdenPlanterBlock extends Block {
    private static final VoxelShape SHAPE = VoxelShapes.union(
            VoxelShapes.cuboid(1.0D / 16.0D, 0.0D, 4.0D / 16.0D,
                    15.0D / 16.0D, 6.0D / 16.0D, 12.0D / 16.0D),
            VoxelShapes.cuboid(0.0D, 6.0D / 16.0D, 3.0D / 16.0D,
                    1.0D, 8.0D / 16.0D, 13.0D / 16.0D));

    public VerdenPlanterBlock(Settings settings) {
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
