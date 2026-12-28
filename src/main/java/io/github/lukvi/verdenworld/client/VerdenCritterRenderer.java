package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.WildLife;
import io.github.lukvi.verdenworld.entity.VerdenCritterEntity;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public final class VerdenCritterRenderer extends MobEntityRenderer<VerdenCritterEntity, VerdenCritterModel> {
    private final Map<WildLife.Variant, VerdenCritterModel> models = new EnumMap<>(WildLife.Variant.class);

    public VerdenCritterRenderer(EntityRendererFactory.Context context) {
        super(context, new VerdenCritterModel(context.getPart(VerdenCritterModel.layer(WildLife.Variant.SABIA))),
                0.15F);
        for (WildLife.Variant variant : WildLife.Variant.values()) {
            models.put(variant, new VerdenCritterModel(context.getPart(VerdenCritterModel.layer(variant))));
        }
    }

    @Override public void render(VerdenCritterEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                                 VertexConsumerProvider vertexConsumers, int light) {
        model = models.get(entity.variant());
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override protected void scale(VerdenCritterEntity entity, MatrixStack matrices, float tickDelta) {
        float size = switch (entity.variant().kind) {
            case SONGBIRD -> 0.7F;
            case GULL -> 1.0F;
            case BUTTERFLY -> 0.55F;
            case FROG -> 0.75F;
            case FISH -> 0.8F;
        };
        matrices.scale(size, size, size);
    }

    @Override public Identifier getTexture(VerdenCritterEntity entity) {
        return VerdenWorldMod.id("textures/entity/vida/" + entity.variant().id + ".png");
    }
}
