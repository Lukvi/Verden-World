package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenBalloonEntity;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Desenha o balão, que oscila devagar ao vento. */
public final class BalloonRenderer extends EntityRenderer<VerdenBalloonEntity> {
    static final EntityModelLayer LAYER = new EntityModelLayer(Identifier.of("verden_world", "balloon"), "main");
    private static final Identifier TEXTURE = Identifier.of("verden_world", "textures/entity/balloon.png");
    private final ModelPart root;

    public BalloonRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.root = context.getPart(LAYER);
        this.shadowRadius = 1.0F;
    }

    static void registerLayer() {
        net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry
                .registerModelLayer(LAYER, BalloonGeometry::balloon);
    }

    /** O envelope é muito maior que a caixa da entidade: sem isto sumiria ao olhar para cima. */
    @Override
    public boolean shouldRender(VerdenBalloonEntity entity, Frustum frustum, double x, double y, double z) {
        return entity.squaredDistanceTo(x, y, z) < 192 * 192;
    }

    @Override
    public void render(VerdenBalloonEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertices, int light) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(
                MathHelper.sin((entity.age + tickDelta) * 0.03F) * 1.5F));
        matrices.scale(-1.0F, -1.0F, 1.0F);
        matrices.translate(0.0F, -1.5F, 0.0F);
        root.render(matrices, vertices.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE)),
                light, OverlayTexture.DEFAULT_UV, 0xFFFFFFFF);
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertices, light);
    }

    @Override
    public Identifier getTexture(VerdenBalloonEntity entity) {
        return TEXTURE;
    }
}
