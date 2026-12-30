package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;

/** Acrescenta focinho, orelhas e presas cúbicas sem substituir a skin ou o equipamento. */
public final class LycanthropyPlayerFeature extends
        FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    private final net.minecraft.client.model.ModelPart head;

    public LycanthropyPlayerFeature(
            FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context,
            net.minecraft.client.model.ModelPart root) {
        super(context);
        this.head = root.getChild("head");
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                       AbstractClientPlayerEntity player, float limbAngle, float limbDistance,
                       float tickDelta, float animationProgress, float headYaw, float headPitch) {
        if (!LycanthropyClientState.isTransformed(player.getUuid())) return;
        matrices.push();
        getContextModel().getHead().rotate(matrices);
        VertexConsumer vertices = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(
                VerdenWorldMod.id("textures/entity/lycanthrope_player.png")));
        head.render(matrices, vertices, light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
    }
}
