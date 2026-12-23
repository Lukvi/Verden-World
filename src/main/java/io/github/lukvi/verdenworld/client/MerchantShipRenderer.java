package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenMerchantShipEntity;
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

/** Navio mercante com convés, dois mastros, velas e volumes de carga. */
public final class MerchantShipRenderer extends EntityRenderer<VerdenMerchantShipEntity> {
    private final BlockRenderManager blocks;

    public MerchantShipRenderer(EntityRendererFactory.Context context) {
        super(context);
        blocks = context.getBlockRenderManager();
        shadowRadius = 1.4F;
    }

    @Override
    public void render(VerdenMerchantShipEntity entity, float yaw, float tickDelta,
                       MatrixStack matrices, VertexConsumerProvider vertices, int light) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
        BlockState hull = Blocks.DARK_OAK_PLANKS.getDefaultState();
        BlockState deck = Blocks.SPRUCE_PLANKS.getDefaultState();
        BlockState mast = Blocks.DARK_OAK_FENCE.getDefaultState();
        BlockState sail = Blocks.WHITE_WOOL.getDefaultState();
        BlockState cargo = Blocks.BARREL.getDefaultState();
        part(hull, matrices, vertices, light, -1.25F, -0.12F, -2.10F, 2.50F, 0.38F, 4.20F);
        part(hull, matrices, vertices, light, -1.12F, 0.24F, -1.88F, 2.24F, 0.22F, 3.76F);
        part(deck, matrices, vertices, light, -1.02F, 0.42F, -1.78F, 2.04F, 0.12F, 3.56F);
        part(mast, matrices, vertices, light, -0.06F, 0.48F, -0.92F, 0.12F, 2.70F, 0.12F);
        part(mast, matrices, vertices, light, -0.06F, 0.48F, 0.76F, 0.12F, 2.35F, 0.12F);
        part(sail, matrices, vertices, light, 0.08F, 0.88F, -0.82F, 0.08F, 1.55F, 1.05F);
        part(sail, matrices, vertices, light, 0.08F, 0.84F, 0.82F, 0.08F, 1.35F, 0.90F);
        part(cargo, matrices, vertices, light, -0.72F, 0.55F, -0.25F, 0.48F, 0.52F, 0.48F);
        part(cargo, matrices, vertices, light, 0.22F, 0.55F, -0.25F, 0.48F, 0.52F, 0.48F);
        part(cargo, matrices, vertices, light, -0.25F, 0.55F, 0.42F, 0.48F, 0.52F, 0.48F);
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
    public Identifier getTexture(VerdenMerchantShipEntity entity) {
        return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
    }
}
