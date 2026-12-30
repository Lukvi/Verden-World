package io.github.lukvi.verdenworld.nature;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.World;

/** Lírio púrpura: colhe a erva sem arrancar a planta, que volta a florir. */
public final class LilyBlock extends GlowPlantBlock {
    public static final BooleanProperty HARVESTED = BooleanProperty.of("colhido");

    LilyBlock(Settings settings, VoxelShape shape) {
        super(settings, shape, ParticleTypes.GLOW, false);
        setDefaultState(getDefaultState().with(HARVESTED, false));
    }

    @Override
    public void appendProperties(StateManager.Builder<Block, BlockState> builder) { builder.add(HARVESTED); }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (state.get(HARVESTED)) return ActionResult.PASS;
        if (!world.isClient) {
            player.getInventory().offerOrDrop(new ItemStack(Nature.HERB));
            world.setBlockState(pos, state.with(HARVESTED, true), Block.NOTIFY_ALL);
            world.playSound(null, pos, SoundEvents.BLOCK_SWEET_BERRY_BUSH_PICK_BERRIES, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
        return ActionResult.success(world.isClient);
    }

    @Override
    public boolean hasRandomTicks(BlockState state) { return state.get(HARVESTED); }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        if (random.nextInt(5) == 0) world.setBlockState(pos, state.with(HARVESTED, false), Block.NOTIFY_ALL);
    }
}
