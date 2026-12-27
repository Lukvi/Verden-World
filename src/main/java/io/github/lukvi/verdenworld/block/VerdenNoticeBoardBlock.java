package io.github.lukvi.verdenworld.block;

import io.github.lukvi.verdenworld.event.BoardService;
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

/** Quadro, cartaz ou posto da cidade: cada um abre só o que lhe diz respeito. */
public class VerdenNoticeBoardBlock extends Block {
    private static final VoxelShape BOARD_SHAPE = VoxelShapes.union(
            VoxelShapes.cuboid(1.0D / 16.0D, 0.0D, 6.0D / 16.0D, 4.0D / 16.0D, 11.0D / 16.0D, 10.0D / 16.0D),
            VoxelShapes.cuboid(12.0D / 16.0D, 0.0D, 6.0D / 16.0D, 15.0D / 16.0D, 11.0D / 16.0D, 10.0D / 16.0D),
            VoxelShapes.cuboid(0.0D, 8.0D / 16.0D, 4.0D / 16.0D, 1.0D, 16.0D / 16.0D, 12.0D / 16.0D),
            VoxelShapes.cuboid(0.0D, 15.0D / 16.0D, 3.0D / 16.0D, 1.0D, 1.0D, 13.0D / 16.0D));
    private static final VoxelShape POST_SHAPE = VoxelShapes.union(
            VoxelShapes.cuboid(5.0D / 16.0D, 0.0D, 5.0D / 16.0D, 11.0D / 16.0D, 2.0D / 16.0D, 11.0D / 16.0D),
            VoxelShapes.cuboid(7.0D / 16.0D, 0.0D, 7.0D / 16.0D, 9.0D / 16.0D, 1.0D, 9.0D / 16.0D),
            VoxelShapes.cuboid(1.0D / 16.0D, 6.0D / 16.0D, 6.0D / 16.0D, 14.0D / 16.0D, 15.0D / 16.0D, 10.0D / 16.0D));
    private static final VoxelShape MIRROR_SHAPE = VoxelShapes.cuboid(
            2.0D / 16.0D, 0.0D, 6.0D / 16.0D, 14.0D / 16.0D, 1.0D, 10.0D / 16.0D);
    private final String kind;

    public VerdenNoticeBoardBlock(Settings settings) { this(settings, BoardService.BOARD); }

    public VerdenNoticeBoardBlock(Settings settings, String kind) {
        super(settings);
        this.kind = kind;
    }

    public String kind() { return kind; }

    private VoxelShape shape() {
        if (BoardService.COACH.equals(kind)) return POST_SHAPE;
        return BoardService.MIRROR.equals(kind) ? MIRROR_SHAPE : BOARD_SHAPE;
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return shape();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return shape();
    }

    @Override
    public ActionResult onUse(BlockState state, World world, net.minecraft.util.math.BlockPos pos,
                                 PlayerEntity player, BlockHitResult hit) {
        if (world.isClient) return ActionResult.SUCCESS;
        if (player instanceof ServerPlayerEntity serverPlayer) {
            BoardService.open(serverPlayer, pos, kind);
            return ActionResult.CONSUME;
        }
        return ActionResult.PASS;
    }
}
