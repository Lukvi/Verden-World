package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.FlerinDoveEntity;
import io.github.lukvi.verdenworld.event.FlerinStreetLife;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.Identifier;

public final class DoveClient {
    private static final EntityModelLayer LAYER =
            new EntityModelLayer(Identifier.of("verden_world", "flerin_dove"), "main");
    private static final Identifier TEXTURE = Identifier.of("verden_world", "textures/entity/flerin_dove.png");

    private DoveClient() { }

    public static void register() {
        EntityModelLayerRegistry.registerModelLayer(LAYER, DoveGeometry::dove);
        EntityRendererRegistry.register(FlerinStreetLife.DOVE, Renderer::new);
    }

    private static final class Model extends SinglePartEntityModel<FlerinDoveEntity> {
        private final ModelPart root;

        private Model(ModelPart root) {
            this.root = root;
        }

        @Override
        public ModelPart getPart() {
            return root;
        }

        @Override
        public void setAngles(FlerinDoveEntity dove, float limbAngle, float limbDistance,
                              float time, float headYaw, float headPitch) {
            boolean flying = dove.isFlying();
            float flap = flying ? 1.4F + (float) Math.sin(time * 1.3F) * 0.9F : 0;
            root.getChild("wing_r").roll = flap;
            root.getChild("wing_l").roll = -flap;
            // No chão, cada uma cisca no seu ritmo.
            boolean peck = !flying && (time + dove.getId() * 17) % 60 < 14;
            root.getChild("head").pitch = peck ? 0.9F + (float) Math.sin(time * 1.1F) * 0.3F : 0;
            root.getChild("tail").pitch = 0.25F + (float) Math.sin(time * (flying ? 0.6F : 0.25F) + dove.getId()) * 0.18F;
            // Pulinhos no chão e o corpo subindo e descendo a cada batida de asa.
            boolean hop = !flying && (time + dove.getId() * 29) % 90 > 78;
            root.pivotY = flying ? (float) Math.sin(time * 1.3F) * 0.6F
                    : hop ? -Math.abs((float) Math.sin(time * 0.8F)) * 1.6F : 0;
            root.getChild("leg_r").visible = !flying;
            root.getChild("leg_l").visible = !flying;
        }
    }

    private static final class Renderer extends MobEntityRenderer<FlerinDoveEntity, Model> {
        private Renderer(EntityRendererFactory.Context context) {
            super(context, new Model(context.getPart(LAYER)), 0.2F);
        }

        @Override
        public Identifier getTexture(FlerinDoveEntity dove) {
            return TEXTURE;
        }
    }
}
