package io.github.lukvi.verdenworld.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import java.util.ArrayDeque;
import java.util.HashSet;

/** Portão dos reinos: um clique ergue o vão inteiro, fileira por fileira; ele desce sozinho. */
public final class KingdomGateBlock extends Block {
    public static final BooleanProperty OPEN = Properties.OPEN;
    private static final int LIMIT = 512, STAY = 200;

    public KingdomGateBlock(Settings settings) {
        super(settings);
        setDefaultState(getDefaultState().with(OPEN, false));
    }

    @Override
    public void appendProperties(StateManager.Builder<Block, BlockState> builder) { builder.add(OPEN); }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient) return ActionResult.SUCCESS;
        HashSet<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(pos.toImmutable());
        seen.add(pos.toImmutable());
        while (!queue.isEmpty()) {
            BlockPos at = queue.poll();
            world.scheduleBlockTick(at, this, 1 + below(world, at) * 3);
            for (BlockPos near : BlockPos.iterate(at.add(-1, -1, -1), at.add(1, 1, 1))) {
                if (seen.size() < LIMIT && world.getBlockState(near).isOf(this) && seen.add(near.toImmutable()))
                    queue.add(near.toImmutable());
            }
        }
        world.playSound(null, pos, SoundEvents.BLOCK_IRON_DOOR_OPEN, SoundCategory.BLOCKS, 2.0F, 0.5F);
        return ActionResult.SUCCESS;
    }

    private int below(BlockView world, BlockPos pos) {
        int n = 0;
        while (n < 16 && world.getBlockState(pos.down(n + 1)).isOf(this)) n++;
        return n;
    }

    @Override
    public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        if (!state.get(OPEN)) {
            world.setBlockState(pos, state.with(OPEN, true), Block.NOTIFY_LISTENERS);
            // O alto do portão desce primeiro.
            world.scheduleBlockTick(pos, this, STAY + Math.max(0, 12 - below(world, pos)) * 4);
        } else if (!world.getOtherEntities(null, new Box(pos).expand(0.5)).isEmpty()) {
            world.scheduleBlockTick(pos, this, 20); // nunca fecha em cima de alguém
        } else {
            world.setBlockState(pos, state.with(OPEN, false), Block.NOTIFY_LISTENERS);
        }
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return state.get(OPEN) ? VoxelShapes.empty() : VoxelShapes.fullCube();
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return state.get(OPEN) ? VoxelShapes.empty() : VoxelShapes.fullCube();
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return state.get(OPEN) ? BlockRenderType.INVISIBLE : BlockRenderType.MODEL;
    }
}
