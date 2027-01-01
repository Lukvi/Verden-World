package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenPassengerCarriageEntity;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** Carruagem fechada em madeira escura com detalhes dourados e quatro rodas de raios. */
public final class PassengerCarriageRenderer extends EntityRenderer<VerdenPassengerCarriageEntity> {
    public static final EntityModelLayer LAYER =
            new EntityModelLayer(Identifier.of("verden_world", "passenger_carriage"), "main");
    private static final Identifier TEXTURE =
            Identifier.of("verden_world", "textures/entity/passenger_carriage.png");
    private final ModelPart root;

    public PassengerCarriageRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.root = context.getPart(LAYER);
        this.shadowRadius = 0.9F;
    }

    static void registerLayer() {
        net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry
                .registerModelLayer(LAYER, CarriageGeometry::carriage);
    }

    @Override
    public void render(VerdenPassengerCarriageEntity entity, float yaw, float tickDelta,
                       MatrixStack matrices, VertexConsumerProvider vertices, int light) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
        // Sacolejo proporcional ao giro das rodas: parada, a carroça fica quieta.
        matrices.translate(0.0F, Math.abs(net.minecraft.util.math.MathHelper.sin(
                entity.getWheelAngle(tickDelta) * 2.5F)) * 0.045F, 0.0F);
        matrices.scale(-1.0F, -1.0F, 1.0F);
        matrices.translate(0.0F, -1.5F, 0.0F);
        float wheels = entity.getWheelAngle(tickDelta);
        root.getChild("rear_r").pitch = wheels;
        root.getChild("rear_l").pitch = wheels;
        root.getChild("front_r").pitch = wheels * 1.25F;
        root.getChild("front_l").pitch = wheels * 1.25F;
        root.getChild("shafts").pitch = entity.getLeashHolder() == null ? 0.45F : 0.0F;
        root.render(matrices, vertices.getBuffer(RenderLayer.getEntityCutout(TEXTURE)),
                light, OverlayTexture.DEFAULT_UV, 0xFFFFFFFF);
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertices, light);
    }

    @Override
    public Identifier getTexture(VerdenPassengerCarriageEntity entity) {
        return TEXTURE;
    }
}
