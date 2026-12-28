package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.FlerinDecorEntity;
import io.github.lukvi.verdenworld.entity.FlerinLizardEntity;
import io.github.lukvi.verdenworld.event.FlerinDecor;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Desenho e animação da banca de comida e do lagarto. */
final class StallClient {
    private static final EntityModelLayer STALL =
            new EntityModelLayer(Identifier.of("verden_world", "food_stall"), "main");
    private static final EntityModelLayer LIZARD =
            new EntityModelLayer(Identifier.of("verden_world", "flerin_lizard"), "main");

    private StallClient() { }

    static void register() {
        EntityModelLayerRegistry.registerModelLayer(STALL, StallGeometry::stall);
        EntityModelLayerRegistry.registerModelLayer(LIZARD, StallGeometry::lizard);
        EntityRendererRegistry.register(FlerinDecor.FOOD_STALL, StallRenderer::new);
        EntityRendererRegistry.register(FlerinDecor.LIZARD, LizardRenderer::new);
    }

    private static final class StallModel extends SinglePartEntityModel<FlerinDecorEntity> {
        private final ModelPart root;

        private StallModel(ModelPart root) {
            this.root = root;
        }

        @Override
        public ModelPart getPart() {
            return root;
        }

        @Override
        public void setAngles(FlerinDecorEntity entity, float limbAngle, float limbDistance,
                              float time, float headYaw, float headPitch) {
            // A cozinheira mexe a panela e de vez em quando olha a rua.
            root.getChild("right_arm").pitch = -0.75F + MathHelper.sin(time * 0.18F) * 0.18F;
            root.getChild("right_arm").yaw = MathHelper.cos(time * 0.18F) * 0.22F;
            root.getChild("left_arm").pitch = -0.2F;
            root.getChild("head").yaw = MathHelper.sin(time * 0.025F) * 0.5F;
            root.getChild("flap").pitch = MathHelper.sin(time * 0.1F) * 0.2F;
            for (int i = 0; i < 4; i++) root.getChild("hang" + i).roll = MathHelper.sin(time * 0.07F + i) * 0.12F;
            for (int i = 0; i < 3; i++) {
                ModelPart fly = root.getChild("fly" + i);
                float a = time * (0.35F + i * 0.07F) + i * 2.1F;
                fly.pivotX = 7 + MathHelper.cos(a) * (3 + i);
                fly.pivotY = 5 + MathHelper.sin(a * 1.7F) * 2;
                fly.pivotZ = -4 + MathHelper.sin(a) * (2 + i);
            }
        }
    }

    private static final class LizardModel extends SinglePartEntityModel<FlerinLizardEntity> {
        private final ModelPart root;

        private LizardModel(ModelPart root) {
            this.root = root;
        }

        @Override
        public ModelPart getPart() {
            return root;
        }

        @Override
        public void setAngles(FlerinLizardEntity entity, float limbAngle, float limbDistance,
                              float time, float headYaw, float headPitch) {
            float stride = MathHelper.cos(limbAngle * 1.5F) * limbDistance;
            root.getChild("leg_fr").yaw = stride;
            root.getChild("leg_bl").yaw = -stride;
            root.getChild("leg_fl").yaw = stride;
            root.getChild("leg_br").yaw = -stride;
            root.getChild("tail").yaw = MathHelper.sin(time * 0.1F) * 0.25F + stride * 0.6F;
            root.getChild("tail").getChild("tip").yaw = MathHelper.sin(time * 0.1F - 1) * 0.4F;
            // Parado ao sol, levanta a cabeça de tempos em tempos.
            root.getChild("head").pitch = time % 110 < 30 ? -0.45F : 0;
        }
    }

    private static final class StallRenderer extends MobEntityRenderer<FlerinDecorEntity, StallModel> {
        private StallRenderer(EntityRendererFactory.Context context) {
            super(context, new StallModel(context.getPart(STALL)), 1.0F);
        }

        @Override
        public Identifier getTexture(FlerinDecorEntity entity) {
            return Identifier.of("verden_world", "textures/entity/food_stall.png");
        }
    }

    private static final class LizardRenderer extends MobEntityRenderer<FlerinLizardEntity, LizardModel> {
        private LizardRenderer(EntityRendererFactory.Context context) {
            super(context, new LizardModel(context.getPart(LIZARD)), 0.2F);
        }

        @Override
        public Identifier getTexture(FlerinLizardEntity entity) {
            return Identifier.of("verden_world", "textures/entity/flerin_lizard.png");
        }
    }
}
