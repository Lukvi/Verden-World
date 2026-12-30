package io.github.lukvi.verdenworld.nature;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** Planta ou pedra de Verlaaf: forma própria e, de vez em quando, uma faísca de magia. */
public class GlowPlantBlock extends Block {
    private final VoxelShape shape;
    private final ParticleEffect spark;
    private final boolean solid;

    GlowPlantBlock(Settings settings, VoxelShape shape, ParticleEffect spark, boolean solid) {
        super(settings);
        this.shape = shape;
        this.spark = spark;
        this.solid = solid;
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return shape;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return solid ? shape : VoxelShapes.empty();
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (random.nextInt(9) == 0)
            world.addParticle(spark, pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 0.5 + random.nextDouble() * 0.6,
                    pos.getZ() + 0.2 + random.nextDouble() * 0.6, 0.0, 0.02, 0.0);
    }
}
