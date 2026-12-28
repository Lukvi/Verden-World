package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.CaravanCampEntity;
import io.github.lukvi.verdenworld.entity.CaravanMerchantEntity;
import io.github.lukvi.verdenworld.event.FlerinCaravan;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public final class CaravanClient {
    private static final EntityModelLayer MERCHANT = layer("caravan_merchant");
    private static final EntityModelLayer CAMP = layer("caravan_camp");

    private CaravanClient() { }

    private static EntityModelLayer layer(String name) {
        return new EntityModelLayer(Identifier.of("verden_world", name), "main");
    }

    public static void register() {
        EntityModelLayerRegistry.registerModelLayer(MERCHANT, CaravanGeometry::merchant);
        EntityModelLayerRegistry.registerModelLayer(CAMP, CaravanGeometry::camp);
        EntityRendererRegistry.register(FlerinCaravan.MERCHANT, MerchantRenderer::new);
        EntityRendererRegistry.register(FlerinCaravan.CAMP, CampRenderer::new);
    }

    private static final class MerchantModel extends SinglePartEntityModel<CaravanMerchantEntity> {
        private final ModelPart root;

        private MerchantModel(ModelPart root) {
            this.root = root;
        }

        @Override
        public ModelPart getPart() {
            return root;
        }

        @Override
        public void setAngles(CaravanMerchantEntity entity, float limbAngle, float limbDistance,
                              float time, float headYaw, float headPitch) {
            float stride = MathHelper.cos(limbAngle * 0.6662F) * limbDistance;
            root.getChild("right_leg").pitch = stride * 1.3F;
            root.getChild("left_leg").pitch = -stride * 1.3F;
            root.getChild("left_arm").pitch = stride + MathHelper.sin(time * 0.07F) * 0.05F;
            root.getChild("right_arm").pitch = -0.35F - stride * 0.3F;
            root.getChild("head").yaw = headYaw * MathHelper.RADIANS_PER_DEGREE;
            root.getChild("head").pitch = headPitch * MathHelper.RADIANS_PER_DEGREE;
        }
    }

    private static final class CampModel extends SinglePartEntityModel<CaravanCampEntity> {
        private final ModelPart root;

        private CampModel(ModelPart root) {
            this.root = root;
        }

        @Override
        public ModelPart getPart() {
            return root;
        }

        @Override
        public void setAngles(CaravanCampEntity entity, float limbAngle, float limbDistance,
                              float time, float headYaw, float headPitch) {
            root.getChild("flame_a").yScale = 0.85F + MathHelper.sin(time * 0.7F) * 0.2F;
            root.getChild("flame_b").yScale = 0.85F + MathHelper.sin(time * 1.1F + 2) * 0.3F;
            root.getChild("flame_b").yaw = time * 0.15F;
            root.getChild("flag").yaw = MathHelper.sin(time * 0.12F) * 0.35F;
        }
    }

    private static final class MerchantRenderer extends MobEntityRenderer<CaravanMerchantEntity, MerchantModel> {
        private MerchantRenderer(EntityRendererFactory.Context context) {
            super(context, new MerchantModel(context.getPart(MERCHANT)), 0.5F);
        }

        @Override
        public Identifier getTexture(CaravanMerchantEntity entity) {
            return Identifier.of("verden_world", "textures/entity/caravan_merchant.png");
        }
    }

    private static final class CampRenderer extends MobEntityRenderer<CaravanCampEntity, CampModel> {
        private CampRenderer(EntityRendererFactory.Context context) {
            super(context, new CampModel(context.getPart(CAMP)), 1.0F);
        }

        @Override
        public Identifier getTexture(CaravanCampEntity entity) {
            return Identifier.of("verden_world", "textures/entity/caravan_camp.png");
        }
    }
}
