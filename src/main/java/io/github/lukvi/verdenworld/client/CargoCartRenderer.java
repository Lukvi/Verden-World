package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenCargoCartEntity;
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

/** Modelo provisório de carroça renderizado com modelos de blocos vanilla. */
public final class CargoCartRenderer extends EntityRenderer<VerdenCargoCartEntity> {
    private final BlockRenderManager blocks;

    public CargoCartRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.blocks = context.getBlockRenderManager();
        this.shadowRadius = 0.65F;
    }

    @Override
    public void render(VerdenCargoCartEntity entity, float yaw, float tickDelta,
                       MatrixStack matrices, VertexConsumerProvider vertices, int light) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));

        BlockState deck = Blocks.OAK_SLAB.getDefaultState();
        BlockState frame = Blocks.SPRUCE_PLANKS.getDefaultState();
        BlockState rail = Blocks.SPRUCE_FENCE.getDefaultState();
        BlockState wheel = Blocks.SPRUCE_LOG.getDefaultState().with(PillarBlock.AXIS, Direction.Axis.X);
        BlockState shaft = Blocks.STRIPPED_SPRUCE_LOG.getDefaultState().with(PillarBlock.AXIS, Direction.Axis.Z);

        // Plataforma e quatro laterais baixas: carroça aberta para carga.
        part(deck, matrices, vertices, light, -0.62F, -0.02F, -0.72F, 1.24F, 0.18F, 1.44F);
        part(frame, matrices, vertices, light, -0.60F, 0.13F, -0.70F, 1.20F, 0.10F, 0.10F);
        part(frame, matrices, vertices, light, -0.60F, 0.13F, 0.60F, 1.20F, 0.10F, 0.10F);
        part(rail, matrices, vertices, light, -0.60F, 0.13F, -0.58F, 0.10F, 0.30F, 1.16F);
        part(rail, matrices, vertices, light, 0.50F, 0.13F, -0.58F, 0.10F, 0.30F, 1.16F);

        // Rodas em madeira escura, com o veio orientado no eixo transversal.
        part(wheel, matrices, vertices, light, -0.77F, -0.39F, -0.54F, 0.22F, 0.34F, 0.34F);
        part(wheel, matrices, vertices, light, 0.55F, -0.39F, -0.54F, 0.22F, 0.34F, 0.34F);
        part(wheel, matrices, vertices, light, -0.77F, -0.39F, 0.28F, 0.22F, 0.34F, 0.34F);
        part(wheel, matrices, vertices, light, 0.55F, -0.39F, 0.28F, 0.22F, 0.34F, 0.34F);

        // Dois varais frontais para ligação ao arreio.
        part(shaft, matrices, vertices, light, -0.43F, -0.04F, 0.66F, 0.12F, 0.12F, 0.88F);
        part(shaft, matrices, vertices, light, 0.31F, -0.04F, 0.66F, 0.12F, 0.12F, 0.88F);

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
    public Identifier getTexture(VerdenCargoCartEntity entity) {
        return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
    }
}