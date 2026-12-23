package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenPassengerCarriageEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PillarBlock;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;

/** Carruagem fechada em madeira escura, com detalhes dourados e rodas de madeira. */
public final class PassengerCarriageRenderer extends EntityRenderer<VerdenPassengerCarriageEntity> {
    private final BlockRenderManager blocks;

    public PassengerCarriageRenderer(EntityRendererFactory.Context context) {
        super(context);
        blocks = context.getBlockRenderManager();
        shadowRadius = 0.9F;
    }

    @Override
    public void render(VerdenPassengerCarriageEntity entity, float yaw, float tickDelta,
                       MatrixStack matrices, VertexConsumerProvider vertices, int light) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
        BlockState floor = Blocks.DARK_OAK_PLANKS.getDefaultState();
        BlockState wall = Blocks.SPRUCE_PLANKS.getDefaultState();
        BlockState trim = Blocks.GOLD_BLOCK.getDefaultState();
        BlockState glass = Blocks.GLASS_PANE.getDefaultState();
        BlockState wheel = Blocks.DARK_OAK_LOG.getDefaultState().with(PillarBlock.AXIS, Direction.Axis.X);
        part(floor, matrices, vertices, light, -0.88F, -0.02F, -0.78F, 1.76F, 0.16F, 1.72F);
        part(wall, matrices, vertices, light, -0.82F, 0.12F, -0.70F, 1.64F, 0.92F, 0.12F);
        part(wall, matrices, vertices, light, -0.82F, 0.12F, 0.58F, 1.64F, 0.92F, 0.12F);
        part(wall, matrices, vertices, light, -0.82F, 0.12F, -0.58F, 0.12F, 0.92F, 1.16F);
        part(wall, matrices, vertices, light, 0.70F, 0.12F, -0.58F, 0.12F, 0.92F, 1.16F);
        part(glass, matrices, vertices, light, -0.68F, 0.55F, -0.02F, 0.08F, 0.30F, 0.68F);
        part(glass, matrices, vertices, light, 0.60F, 0.55F, -0.02F, 0.08F, 0.30F, 0.68F);
        part(wall, matrices, vertices, light, -0.94F, 1.04F, -0.86F, 1.88F, 0.16F, 1.88F);
        part(trim, matrices, vertices, light, -0.90F, 0.98F, -0.82F, 1.80F, 0.07F, 0.08F);
        part(trim, matrices, vertices, light, -0.90F, 0.98F, 0.72F, 1.80F, 0.07F, 0.08F);
        part(wheel, matrices, vertices, light, -1.02F, -0.40F, -0.52F, 0.22F, 0.42F, 0.42F);
        part(wheel, matrices, vertices, light, 0.80F, -0.40F, -0.52F, 0.22F, 0.42F, 0.42F);
        part(wheel, matrices, vertices, light, -1.02F, -0.40F, 0.32F, 0.22F, 0.42F, 0.42F);
        part(wheel, matrices, vertices, light, 0.80F, -0.40F, 0.32F, 0.22F, 0.42F, 0.42F);
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertices, light);
    }

    private void part(BlockState state, MatrixStack matrices, VertexConsumerProvider vertices, int light,
                      float x, float y, float z, float sx, float sy, float sz) {
        matrices.push();
        matrices.translate(x, y, z);
        matrices.scale(sx, sy, sz);
        blocks.renderBlockAsEntity(state, matrices, vertices, light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
    }

    @Override
    public Identifier getTexture(VerdenPassengerCarriageEntity entity) {
        return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
    }
}
