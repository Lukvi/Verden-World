package io.github.lukvi.verdenworld.block;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.TavernSeatEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.text.Text;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** Banqueta baixa de madeira, com geometria própria e assento funcional. */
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

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos,
                                 PlayerEntity player, BlockHitResult hit) {
        if (player.hasVehicle()) return ActionResult.PASS;
        if (world.isClient) return ActionResult.SUCCESS;
        if (!(world instanceof ServerWorld serverWorld)) return ActionResult.PASS;

        Box seatArea = new Box(pos.getX() + 0.35D, pos.getY() + 0.65D, pos.getZ() + 0.35D,
                pos.getX() + 0.65D, pos.getY() + 0.85D, pos.getZ() + 0.65D);
        boolean occupied = !serverWorld.getOtherEntities(null, seatArea,
                entity -> entity instanceof TavernSeatEntity && entity.hasPassengers()).isEmpty();
        if (occupied) {
            player.sendMessage(Text.translatable("message.verden_world.tavern_stool.occupied"), true);
            return ActionResult.CONSUME;
        }

        TavernSeatEntity seat = VerdenWorldMod.TAVERN_SEAT.create(serverWorld);
        if (seat == null) return ActionResult.FAIL;
        seat.refreshPositionAndAngles(pos.getX() + 0.5D, pos.getY() + 0.75D,
                pos.getZ() + 0.5D, player.getYaw(), 0.0F);
        seat.setNoGravity(true);
        seat.setInvisible(true);
        seat.setInvulnerable(true);
        seat.setSilent(true);
        if (!serverWorld.spawnEntity(seat)) return ActionResult.FAIL;
        if (!player.startRiding(seat, true)) {
            seat.discard();
            return ActionResult.FAIL;
        }
        return ActionResult.CONSUME;
    }
}
