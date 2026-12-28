package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.CaravanGuardEntity;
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

public final class GuardClient {
    private static final EntityModelLayer SWORD =
            new EntityModelLayer(Identifier.of("verden_world", "guard_sword"), "main");
    private static final EntityModelLayer SPEAR =
            new EntityModelLayer(Identifier.of("verden_world", "guard_spear"), "main");

    private GuardClient() { }

    public static void register() {
        EntityModelLayerRegistry.registerModelLayer(SWORD, GuardGeometry::sword);
        EntityModelLayerRegistry.registerModelLayer(SPEAR, GuardGeometry::spear);
        EntityRendererRegistry.register(FlerinCaravan.SWORD_GUARD,
                context -> new Renderer(context, SWORD, "guard_sword"));
        EntityRendererRegistry.register(FlerinCaravan.SPEAR_GUARD,
                context -> new Renderer(context, SPEAR, "guard_spear"));
    }

    private static final class Model extends SinglePartEntityModel<CaravanGuardEntity> {
        private final ModelPart root;

        private Model(ModelPart root) {
            this.root = root;
        }

        @Override
        public ModelPart getPart() {
            return root;
        }

        @Override
        public void setAngles(CaravanGuardEntity guard, float limbAngle, float limbDistance,
                              float time, float headYaw, float headPitch) {
            float stride = MathHelper.cos(limbAngle * 0.6662F) * limbDistance;
            float strike = MathHelper.sin(guard.handSwingProgress * MathHelper.PI);
            root.getChild("right_leg").pitch = stride * 1.3F;
            root.getChild("left_leg").pitch = -stride * 1.3F;
            root.getChild("right_arm").pitch = -0.2F - stride * 0.4F - strike * 1.6F;
            root.getChild("left_arm").pitch = stride * 0.6F - (guard.isAttacking() ? 0.9F : 0);
            root.getChild("body").yaw = strike * 0.25F;
            root.getChild("head").yaw = headYaw * MathHelper.RADIANS_PER_DEGREE
                    + (limbDistance < 0.05F ? MathHelper.sin(time * 0.03F) * 0.4F : 0);
            root.getChild("head").pitch = headPitch * MathHelper.RADIANS_PER_DEGREE;
        }
    }

    private static final class Renderer extends MobEntityRenderer<CaravanGuardEntity, Model> {
        private final Identifier texture;

        private Renderer(EntityRendererFactory.Context context, EntityModelLayer layer, String name) {
            super(context, new Model(context.getPart(layer)), 0.5F);
            texture = Identifier.of("verden_world", "textures/entity/" + name + ".png");
        }

        @Override
        public Identifier getTexture(CaravanGuardEntity guard) {
            return texture;
        }
    }
}
