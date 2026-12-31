package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.CrowEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Corvo de olhos violeta, com asas que batem. */
public final class CrowRenderer extends MobEntityRenderer<CrowEntity, CrowRenderer.Model> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Identifier.of("verden_world", "morke_corvo"), "main");

    public CrowRenderer(EntityRendererFactory.Context context) {
        super(context, new Model(context.getPart(LAYER)), 0.3F);
    }

    public static TexturedModelData data() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-2.5F, -3.0F, -3.0F, 5.0F, 5.0F, 8.0F)
                .uv(0, 18).cuboid(-2.0F, -2.0F, 5.0F, 4.0F, 1.0F, 5.0F), ModelTransform.pivot(0.0F, 18.0F, 0.0F));
        root.addChild("head", ModelPartBuilder.create().uv(16, 0).cuboid(-2.0F, -3.0F, -3.0F, 4.0F, 4.0F, 4.0F)
                .uv(40, 0).cuboid(-0.5F, -1.5F, -6.0F, 1.0F, 1.5F, 3.0F), ModelTransform.pivot(0.0F, 15.0F, -3.0F));
        root.addChild("right_wing", ModelPartBuilder.create().uv(0, 25).cuboid(-11.0F, -0.5F, -2.0F, 11.0F, 1.0F, 6.0F),
                ModelTransform.pivot(-2.5F, 16.0F, -1.0F));
        root.addChild("left_wing", ModelPartBuilder.create().uv(0, 25).mirrored().cuboid(0.0F, -0.5F, -2.0F, 11.0F, 1.0F, 6.0F),
                ModelTransform.pivot(2.5F, 16.0F, -1.0F));
        return TexturedModelData.of(data, 64, 32);
    }

    @Override
    public Identifier getTexture(CrowEntity entity) { return VerdenWorldMod.id("textures/entity/morke/corvo.png"); }

    public static final class Model extends SinglePartEntityModel<CrowEntity> {
        private final ModelPart root;

        Model(ModelPart root) { this.root = root; }

        @Override
        public ModelPart getPart() { return root; }

        @Override
        public void setAngles(CrowEntity entity, float limbAngle, float limbDistance, float time,
                              float headYaw, float headPitch) {
            float flap = MathHelper.sin(time * 0.55F) * 0.7F;
            root.getChild("right_wing").roll = flap;
            root.getChild("left_wing").roll = -flap;
            root.getChild("head").yaw = headYaw * 0.0174F;
        }
    }
}
