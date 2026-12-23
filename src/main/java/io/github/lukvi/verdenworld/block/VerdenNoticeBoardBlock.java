package io.github.lukvi.verdenworld.block;

import io.github.lukvi.verdenworld.world.VerdenCommands;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;

/** Quadro físico que encaminha o jogador ao painel central de Verden. */
public final class VerdenNoticeBoardBlock extends Block {
    public VerdenNoticeBoardBlock(Settings settings) { super(settings); }

    @Override
    protected ActionResult onUse(BlockState state, World world, net.minecraft.util.math.BlockPos pos,
                                 PlayerEntity player, net.minecraft.util.Hand hand, BlockHitResult hit) {
        if (world.isClient) return ActionResult.SUCCESS;
        if (player instanceof ServerPlayerEntity serverPlayer) {
            VerdenCommands.sendPanel(serverPlayer);
            return ActionResult.CONSUME;
        }
        return ActionResult.PASS;
    }
}
