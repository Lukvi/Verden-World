package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.WhaleContent;
import io.github.lukvi.verdenworld.entity.WhaleEntity;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Corpo, cabeça, cauda em três partes e duas nadadeiras compridas. Pele: tools/arte/baleia.py. */
final class WhaleClient {
    private static final EntityModelLayer LAYER = new EntityModelLayer(VerdenWorldMod.id("baleia"), "main");

    private WhaleClient() { }

    static void register() {
        EntityModelLayerRegistry.registerModelLayer(LAYER, WhaleClient::data);
        EntityRendererRegistry.register(WhaleContent.WHALE, Renderer::new);
    }

    /** O corpo gira em torno do próprio centro, para o salto inclinar a baleia inteira. */
    private static TexturedModelData data() {
        ModelData data = new ModelData();
        ModelPartData body = data.getRoot().addChild("body", ModelPartBuilder.create()
                .uv(0, 0).cuboid(-12, -10, -20, 24, 20, 40), ModelTransform.pivot(0, 10, 0));
        body.addChild("head", ModelPartBuilder.create()
                .uv(0, 60).cuboid(-11, -8, -20, 22, 16, 20)
                .uv(84, 60).cuboid(-10, 8, -19, 20, 3, 19), ModelTransform.pivot(0, 0, -20));
        body.addChild("dorsal", ModelPartBuilder.create()
                .uv(128, 0).cuboid(-1, -5, 0, 2, 5, 8), ModelTransform.pivot(0, -10, 8));
        ModelPartData tail = body.addChild("tail", ModelPartBuilder.create()
                .uv(0, 96).cuboid(-7, -6, 0, 14, 12, 18), ModelTransform.pivot(0, -1, 20));
        ModelPartData stem = tail.addChild("stem", ModelPartBuilder.create()
                .uv(64, 96).cuboid(-4, -3.5F, 0, 8, 7, 14), ModelTransform.pivot(0, 0, 18));
        stem.addChild("fluke", ModelPartBuilder.create()
                .uv(128, 20).cuboid(-16, -1, 0, 32, 2, 11), ModelTransform.pivot(0, 0, 12));
        body.addChild("fin_r", ModelPartBuilder.create()
                .uv(128, 40).cuboid(-18, -1, -3, 18, 2, 7), ModelTransform.of(-12, 7, -10, 0, 0.35F, -0.35F));
        body.addChild("fin_l", ModelPartBuilder.create()
                .uv(128, 52).cuboid(0, -1, -3, 18, 2, 7), ModelTransform.of(12, 7, -10, 0, -0.35F, 0.35F));
        return TexturedModelData.of(data, 256, 128);
    }

    private static final class Model extends EntityModel<WhaleEntity> {
        private final ModelPart body, tail, stem, fluke, finRight, finLeft;

        Model(ModelPart root) {
            body = root.getChild("body");
            tail = body.getChild("tail");
            stem = tail.getChild("stem");
            fluke = stem.getChild("fluke");
            finRight = body.getChild("fin_r");
            finLeft = body.getChild("fin_l");
        }

        @Override
        public void setAngles(WhaleEntity entity, float limbAngle, float limbDistance, float age,
                              float headYaw, float headPitch) {
            body.pitch = (float) Math.toRadians(headPitch);
            float beat = age * 0.12F;
            tail.pitch = (float) Math.sin(beat) * 0.16F;
            stem.pitch = (float) Math.sin(beat - 0.9F) * 0.22F;
            fluke.pitch = (float) Math.sin(beat - 1.8F) * 0.3F;
            finRight.roll = -0.35F + (float) Math.sin(beat * 0.5F) * 0.18F;
            finLeft.roll = -finRight.roll;
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
            body.render(matrices, vertices, light, overlay, color);
        }
    }

    private static final class Renderer extends MobEntityRenderer<WhaleEntity, Model> {
        private static final Identifier SKIN = VerdenWorldMod.id("textures/entity/fauna/baleia.png");

        Renderer(EntityRendererFactory.Context context) {
            super(context, new Model(context.getPart(LAYER)), 2.0F);
        }

        @Override
        protected void scale(WhaleEntity entity, MatrixStack matrices, float tickDelta) {
            float size = entity.calf() ? 1.1F : 2.3F;
            matrices.scale(size, size, size);
        }

        @Override
        public Identifier getTexture(WhaleEntity entity) {
            return SKIN;
        }
    }
}
