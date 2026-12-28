package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.SnakeCharmerEntity;
import io.github.lukvi.verdenworld.event.FlerinStreetLife;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.Identifier;

public final class SnakeCharmerClient {
    private static final EntityModelLayer LAYER =
            new EntityModelLayer(Identifier.of("verden_world", "snake_charmer"), "main");
    private static final Identifier TEXTURE = Identifier.of("verden_world", "textures/entity/snake_charmer.png");

    private SnakeCharmerClient() { }

    public static void register() {
        EntityModelLayerRegistry.registerModelLayer(LAYER, SnakeCharmerGeometry::charmer);
        EntityRendererRegistry.register(FlerinStreetLife.SNAKE_CHARMER, Renderer::new);
    }

    private static final class Model extends SinglePartEntityModel<SnakeCharmerEntity> {
        private final ModelPart root;

        private Model(ModelPart root) {
            this.root = root;
        }

        @Override
        public ModelPart getPart() {
            return root;
        }

        @Override
        public void setAngles(SnakeCharmerEntity entity, float limbAngle, float limbDistance,
                              float time, float headYaw, float headPitch) {
            root.getChild("head").roll = (float) Math.sin(time * 0.08F) * 0.08F;
            float sway = 0;
            for (int i = 0; i < 10; i++) {
                sway = (float) Math.sin(time * 0.12F + i * 0.55F) * i * 0.22F;
                sway += (float) Math.sin(i * 0.7F) * 1.8F;
                root.getChild("seg" + i).pivotX = sway;
            }
            root.getChild("snake_head").pivotX = sway;
            root.getChild("tongue").pivotX = sway;
            root.getChild("tongue").visible = (int) time % 30 < 8;
        }
    }

    private static final class Renderer extends MobEntityRenderer<SnakeCharmerEntity, Model> {
        private Renderer(EntityRendererFactory.Context context) {
            super(context, new Model(context.getPart(LAYER)), 0.5F);
        }

        @Override
        public Identifier getTexture(SnakeCharmerEntity entity) {
            return TEXTURE;
        }
    }
}
