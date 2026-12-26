package io.github.lukvi.verdenworld.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

/** Lareira: chamas, fumaça e estalos. Não queima quem encosta. */
public final class HearthBlock extends HorizontalFacingBlock {
    private static final MapCodec<HearthBlock> CODEC = createCodec(HearthBlock::new);

    public HearthBlock(Settings settings) {
        super(settings);
        setDefaultState(stateManager.getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override protected MapCodec<HearthBlock> getCodec() { return CODEC; }

    @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override public BlockState getPlacementState(ItemPlacementContext context) {
        return getDefaultState().with(FACING, context.getHorizontalPlayerFacing().getOpposite());
    }

    @Override public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.35;
        double y = pos.getY() + 0.3;
        double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.35;
        world.addParticle(ParticleTypes.FLAME, x, y, z, 0.0, 0.008, 0.0);
        if (random.nextInt(3) == 0) world.addParticle(ParticleTypes.SMOKE, x, y + 0.3, z, 0.0, 0.02, 0.0);
        if (random.nextInt(12) == 0) world.playSound(x, y, z, SoundEvents.BLOCK_CAMPFIRE_CRACKLE,
                SoundCategory.BLOCKS, 0.6F, 0.9F + random.nextFloat() * 0.2F, false);
    }
}
