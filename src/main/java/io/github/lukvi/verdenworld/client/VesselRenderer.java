package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.SailingVesselEntity;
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

/** Desenha as embarcações com o modelo de caixas gerado por tools/arte/barcos.py. */
public final class VesselRenderer<T extends SailingVesselEntity> extends EntityRenderer<T> {
    static final EntityModelLayer SAILING_BOAT =
            new EntityModelLayer(Identifier.of("verden_world", "sailing_boat"), "main");
    static final EntityModelLayer MERCHANT_SHIP =
            new EntityModelLayer(Identifier.of("verden_world", "merchant_ship"), "main");

    private final ModelPart root;
    private final Identifier texture;

    VesselRenderer(EntityRendererFactory.Context context, EntityModelLayer layer, float shadow) {
        super(context);
        this.root = context.getPart(layer);
        this.texture = Identifier.of("verden_world", "textures/entity/" + layer.getId().getPath() + ".png");
        this.shadowRadius = shadow;
    }

    static void registerLayers() {
        net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry
                .registerModelLayer(SAILING_BOAT, SailingBoatGeometry::sailingBoat);
        net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry
                .registerModelLayer(MERCHANT_SHIP, MerchantShipGeometry::merchantShip);
    }

    @Override
    public void render(T entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertices, int light) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
        // Sobe, desce e aderna com as ondas; cada embarcação num compasso.
        float wave = (entity.age + tickDelta) * 0.07F + entity.getId();
        matrices.translate(0.0F, net.minecraft.util.math.MathHelper.sin(wave) * 0.09F, 0.0F);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(
                net.minecraft.util.math.MathHelper.sin(wave * 0.8F) * 3.0F));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(
                net.minecraft.util.math.MathHelper.cos(wave * 0.6F) * 1.8F));
        matrices.scale(-1.0F, -1.0F, 1.0F);
        // O casco flutua cerca de 0,65 bloco abaixo da água; sobe o modelo para o convés ficar seco.
        matrices.translate(0.0F, -1.95F, 0.0F);
        root.render(matrices, vertices.getBuffer(RenderLayer.getEntityCutoutNoCull(texture)),
                light, OverlayTexture.DEFAULT_UV, 0xFFFFFFFF);
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertices, light);
    }

    @Override
    public Identifier getTexture(T entity) {
        return texture;
    }
}
