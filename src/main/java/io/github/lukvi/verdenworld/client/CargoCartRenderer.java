package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenCargoCartEntity;
import net.minecraft.client.model.ModelPart;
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

/** Desenha a carroça: rodas girando, varais apoiados quando solta e carga quando há itens. */
public final class CargoCartRenderer extends EntityRenderer<VerdenCargoCartEntity> {
    public static final EntityModelLayer LAYER =
            new EntityModelLayer(Identifier.of("verden_world", "cargo_cart"), "main");
    private static final Identifier TEXTURE =
            Identifier.of("verden_world", "textures/entity/cargo_cart.png");
    private final ModelPart root;

    public CargoCartRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.root = context.getPart(LAYER);
        this.shadowRadius = 0.8F;
    }

    static void registerLayer() {
        net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry
                .registerModelLayer(LAYER, CartGeometry::cart);
    }

    @Override
    public void render(VerdenCargoCartEntity entity, float yaw, float tickDelta,
                       MatrixStack matrices, VertexConsumerProvider vertices, int light) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
        float wobble = entity.getDamageWobbleTicks() - tickDelta;
        if (wobble > 0.0F) {
            float strength = Math.max(0.0F, entity.getDamageWobbleStrength() - tickDelta);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(
                    MathHelper.sin(wobble) * wobble * strength / 10.0F * entity.getDamageWobbleSide()));
        }
        // Sacolejo proporcional ao giro das rodas: parada, a carroça fica quieta.
        matrices.translate(0.0F, Math.abs(net.minecraft.util.math.MathHelper.sin(
                entity.getWheelAngle(tickDelta) * 2.5F)) * 0.045F, 0.0F);
        matrices.scale(-1.0F, -1.0F, 1.0F);
        matrices.translate(0.0F, -1.5F, 0.0F);
        float wheels = entity.getWheelAngle(tickDelta);
        root.getChild("wheel_r").pitch = wheels;
        root.getChild("wheel_l").pitch = wheels;
        root.getChild("shafts").pitch = entity.getLeashHolder() == null ? 0.55F : 0.0F;
        root.getChild("cargo").visible = entity.isLoaded();
        root.render(matrices, vertices.getBuffer(RenderLayer.getEntityCutout(TEXTURE)),
                light, OverlayTexture.DEFAULT_UV, 0xFFFFFFFF);
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertices, light);
    }

    @Override
    public Identifier getTexture(VerdenCargoCartEntity entity) {
        return TEXTURE;
    }
}
