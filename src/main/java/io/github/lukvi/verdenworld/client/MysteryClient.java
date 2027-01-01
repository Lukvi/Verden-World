package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.KrakenArmEntity;
import io.github.lukvi.verdenworld.entity.NoronaGhostEntity;
import io.github.lukvi.verdenworld.event.MaarizMysteries;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public final class MysteryClient {
    private static final EntityModelLayer GHOST =
            new EntityModelLayer(Identifier.of("verden_world", "norona_ghost"), "main");

    private MysteryClient() { }

    public static void register() {
        EntityModelLayerRegistry.registerModelLayer(GHOST, MysteryGeometry::ghost);
        EntityRendererRegistry.register(MaarizMysteries.GHOST, GhostRenderer::new);
        JordClient.add(MaarizMysteries.ARM, "kraken_arm", MysteryGeometry::arm, false, (root, entity, time, a, d, yaw) -> {
            // Sobe, ondula e afunda, ponta atrasada em relação à base.
            float age = time;
            float rise = MathHelper.clamp(Math.min(age / 45.0F, (KrakenArmEntity.LIFE - age) / 40.0F), 0, 1);
            root.pivotY = (1 - rise) * 110.0F;
            ModelPart part = root.getChild("seg0");
            for (int i = 0; i < 7; i++) {
                part.roll = MathHelper.sin(time * 0.07F - i * 0.75F) * (0.08F + i * 0.05F);
                part.pitch = MathHelper.cos(time * 0.05F - i * 0.6F) * (0.04F + i * 0.035F);
                if (i < 6) part = part.getChild("seg" + (i + 1));
            }
        });
    }

    private static final class GhostModel extends SinglePartEntityModel<NoronaGhostEntity> {
        private final ModelPart root;

        private GhostModel(ModelPart root) {
            super(RenderLayer::getEntityTranslucent);
            this.root = root;
        }

        @Override
        public ModelPart getPart() {
            return root;
        }

        @Override
        public void setAngles(NoronaGhostEntity ghost, float limbAngle, float limbDistance,
                              float time, float headYaw, float headPitch) {
            root.pivotY = MathHelper.sin(time * 0.05F) * 2.0F - 3.0F;
            root.getChild("head").yaw = headYaw * MathHelper.RADIANS_PER_DEGREE;
            root.getChild("head").roll = MathHelper.sin(time * 0.02F) * 0.25F;
            root.getChild("arm_r").pitch = -0.9F + MathHelper.sin(time * 0.06F) * 0.1F;
            root.getChild("arm_l").roll = -0.15F - MathHelper.sin(time * 0.04F) * 0.1F;
        }
    }

    private static final class GhostRenderer extends MobEntityRenderer<NoronaGhostEntity, GhostModel> {
        private GhostRenderer(EntityRendererFactory.Context context) {
            super(context, new GhostModel(context.getPart(GHOST)), 0.0F);
        }

        @Override
        public Identifier getTexture(NoronaGhostEntity ghost) {
            return Identifier.of("verden_world", "textures/entity/norona_ghost.png");
        }
    }
}
