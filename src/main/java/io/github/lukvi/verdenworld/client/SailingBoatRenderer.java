package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenSailingBoatEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** Modelo inicial do pequeno barco robusto com mastro, vela e leme. */
public final class SailingBoatRenderer extends EntityRenderer<VerdenSailingBoatEntity> {
    private final BlockRenderManager blocks;

    public SailingBoatRenderer(EntityRendererFactory.Context context) {
        super(context);
        blocks = context.getBlockRenderManager();
        shadowRadius = 0.55F;
    }

    @Override
    public void render(VerdenSailingBoatEntity entity, float yaw, float tickDelta,
                       MatrixStack matrices, VertexConsumerProvider vertices, int light) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
        BlockState hull = Blocks.SPRUCE_PLANKS.getDefaultState();
        BlockState mast = Blocks.SPRUCE_FENCE.getDefaultState();
        BlockState sail = Blocks.WHITE_WOOL.getDefaultState();
        BlockState deck = Blocks.SPRUCE_SLAB.getDefaultState();
        part(hull, matrices, vertices, light, -0.72F, -0.08F, -1.05F, 1.44F, 0.30F, 2.10F);
        part(hull, matrices, vertices, light, -0.62F, 0.18F, -0.88F, 1.24F, 0.20F, 1.76F);
        part(deck, matrices, vertices, light, -0.56F, 0.35F, -0.78F, 1.12F, 0.10F, 1.56F);
        part(mast, matrices, vertices, light, -0.06F, 0.40F, -0.10F, 0.12F, 2.15F, 0.12F);
        part(sail, matrices, vertices, light, 0.08F, 0.72F, -0.02F, 0.08F, 1.38F, 0.88F);
        part(hull, matrices, vertices, light, -0.08F, 0.26F, 0.90F, 0.16F, 0.18F, 0.42F);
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
    public Identifier getTexture(VerdenSailingBoatEntity entity) {
        return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
    }
}
