package io.github.lukvi.verdenworld.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** Candelabro ou poste que solta partículas nas pontas das chamas. */
public final class FlameDecorBlock extends Block {
    private final ParticleEffect particle;
    private final double[][] flames;
    private final VoxelShape shape;

    public FlameDecorBlock(Settings settings, ParticleEffect particle, VoxelShape shape, double[][] flames) {
        super(settings);
        this.particle = particle;
        this.shape = shape;
        this.flames = flames;
    }

    @Override protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return shape;
    }

    @Override public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        for (double[] flame : flames) {
            world.addParticle(particle, pos.getX() + flame[0] + (random.nextDouble() - 0.5) * 0.08,
                    pos.getY() + flame[1], pos.getZ() + flame[2] + (random.nextDouble() - 0.5) * 0.08,
                    0.0, 0.01, 0.0);
        }
    }
}
