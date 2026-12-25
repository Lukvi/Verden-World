package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenCargoCartEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** Renderização da carroça com geometria e textura próprias do mod. */
public final class CargoCartRenderer extends EntityRenderer<VerdenCargoCartEntity> {
    private static final Identifier TEXTURE =
            Identifier.of("verden_world", "textures/entity/cargo_cart.png");
    private final CargoCartModel model;

    public CargoCartRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.model = new CargoCartModel(context.getPart(CargoCartModel.LAYER));
        this.shadowRadius = 0.65F;
    }

    @Override
    public void render(VerdenCargoCartEntity entity, float yaw, float tickDelta,
                       MatrixStack matrices, VertexConsumerProvider vertices, int light) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
        matrices.scale(-1.0F, -1.0F, 1.0F);
        matrices.translate(0.0F, -1.5F, 0.0F);
        model.animate(entity, tickDelta);
        model.render(matrices, vertices.getBuffer(RenderLayer.getEntityCutout(TEXTURE)),
                light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertices, light);
    }

    @Override
    public Identifier getTexture(VerdenCargoCartEntity entity) {
        return TEXTURE;
    }
}
