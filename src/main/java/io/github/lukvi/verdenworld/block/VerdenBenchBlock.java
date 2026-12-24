package io.github.lukvi.verdenworld.block;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.TavernSeatEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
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
    public ActionResult onUse(BlockState state, net.minecraft.world.World world, BlockPos pos,
                              PlayerEntity player, BlockHitResult hit) {
        if (player.hasVehicle()) return ActionResult.PASS;
        if (world.isClient) return ActionResult.SUCCESS;
        if (!(world instanceof ServerWorld serverWorld)) return ActionResult.PASS;

        Box seatArea = new Box(pos.getX() + 0.2D, pos.getY() + 0.55D, pos.getZ() + 0.2D,
                pos.getX() + 0.8D, pos.getY() + 0.8D, pos.getZ() + 0.8D);
        boolean occupied = !serverWorld.getOtherEntities(null, seatArea,
                entity -> entity instanceof TavernSeatEntity && entity.hasPassengers()).isEmpty();
        if (occupied) {
            player.sendMessage(Text.translatable("message.verden_world.tavern_stool.occupied"), true);
            return ActionResult.CONSUME;
        }

        TavernSeatEntity seat = VerdenWorldMod.TAVERN_SEAT.create(serverWorld);
        if (seat == null) return ActionResult.FAIL;
        seat.refreshPositionAndAngles(pos.getX() + 0.5D, pos.getY() + 0.625D,
                pos.getZ() + 0.5D, player.getYaw(), 0.0F);
        if (!serverWorld.spawnEntity(seat)) return ActionResult.FAIL;
        if (!player.startRiding(seat, true)) {
            seat.discard();
            return ActionResult.FAIL;
        }
        return ActionResult.CONSUME;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }
}
