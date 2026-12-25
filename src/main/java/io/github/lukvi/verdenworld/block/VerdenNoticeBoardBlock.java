package io.github.lukvi.verdenworld.block;

import io.github.lukvi.verdenworld.world.VerdenCommands;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;

/** Quadro físico que encaminha o jogador ao painel central de Verden. */
public final class VerdenNoticeBoardBlock extends Block {
    private static final VoxelShape BOARD_SHAPE = VoxelShapes.union(
            VoxelShapes.cuboid(1.0D / 16.0D, 0.0D, 6.0D / 16.0D, 4.0D / 16.0D, 11.0D / 16.0D, 10.0D / 16.0D),
            VoxelShapes.cuboid(12.0D / 16.0D, 0.0D, 6.0D / 16.0D, 15.0D / 16.0D, 11.0D / 16.0D, 10.0D / 16.0D),
            VoxelShapes.cuboid(0.0D, 8.0D / 16.0D, 4.0D / 16.0D, 1.0D, 16.0D / 16.0D, 12.0D / 16.0D),
            VoxelShapes.cuboid(0.0D, 15.0D / 16.0D, 3.0D / 16.0D, 1.0D, 1.0D, 13.0D / 16.0D));
    public VerdenNoticeBoardBlock(Settings settings) { super(settings); }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return BOARD_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return BOARD_SHAPE;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, net.minecraft.util.math.BlockPos pos,
                                 PlayerEntity player, BlockHitResult hit) {
        if (world.isClient) return ActionResult.SUCCESS;
        if (player instanceof ServerPlayerEntity serverPlayer) {
            // O quadro é o ponto físico de acesso aos pedidos da comunidade.
            VerdenCommands.sendPanel(serverPlayer, 4);
            return ActionResult.CONSUME;
        }
        return ActionResult.PASS;
    }
}
