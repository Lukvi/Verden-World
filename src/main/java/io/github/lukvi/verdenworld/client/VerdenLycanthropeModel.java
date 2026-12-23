package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenLycanthropeEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/**
 * Interpretação visual de gameplay do licantropo descrito nos livros:
 * corpo humanoide grande e musculoso, olhos negros, presas e garras.
 * A geometria é cúbica e independente do modelo de lobo vanilla.
 */
public final class VerdenLycanthropeModel extends EntityModel<VerdenLycanthropeEntity> {
    public static final EntityModelLayer LAYER =
            new EntityModelLayer(Identifier.of("verden_world", "lycanthrope"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart tail;

    public VerdenLycanthropeModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.tail = root.getChild("tail");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        root.addChild("body", ModelPartBuilder.create().uv(40, 24)
                        .cuboid(-6.0F, 0.0F, -3.0F, 12.0F, 14.0F, 6.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 0)
                        .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData muzzle = head.addChild("muzzle", ModelPartBuilder.create().uv(40, 0)
                        .cuboid(-2.0F, -1.0F, -3.0F, 4.0F, 3.0F, 4.0F),
                ModelTransform.pivot(0.0F, 1.0F, -3.0F));
        muzzle.addChild("left_fang", ModelPartBuilder.create().uv(120, 8)
                        .cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                ModelTransform.pivot(-1.0F, 1.0F, -2.0F));
        muzzle.addChild("right_fang", ModelPartBuilder.create().uv(120, 8)
                        .cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                ModelTransform.pivot(1.0F, 1.0F, -2.0F));
        head.addChild("left_ear", ModelPartBuilder.create().uv(64, 0)
                        .cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                ModelTransform.pivot(-3.0F, -7.0F, -1.0F));
        head.addChild("right_ear", ModelPartBuilder.create().uv(64, 0)
                        .cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                ModelTransform.pivot(3.0F, -7.0F, -1.0F));

        ModelPartData rightArm = root.addChild("right_arm", ModelPartBuilder.create().uv(80, 0)
                        .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-7.0F, 2.0F, 0.0F));
        ModelPartData leftArm = root.addChild("left_arm", ModelPartBuilder.create().uv(100, 0)
                        .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(7.0F, 2.0F, 0.0F));
        ModelPartBuilder claws = ModelPartBuilder.create().uv(120, 0)
                .cuboid(-1.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F)
                .cuboid(-0.5F, 0.5F, -0.5F, 1.0F, 3.0F, 1.0F)
                .cuboid(0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F);
        rightArm.addChild("claws", claws, ModelTransform.pivot(0.0F, 8.0F, -1.5F));
        leftArm.addChild("claws", claws, ModelTransform.pivot(0.0F, 8.0F, -1.5F));

        root.addChild("right_leg", ModelPartBuilder.create().uv(80, 24)
                        .cuboid(-2.5F, 0.0F, -2.5F, 5.0F, 14.0F, 5.0F),
                ModelTransform.pivot(-3.0F, 14.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(104, 24)
                        .cuboid(-2.5F, 0.0F, -2.5F, 5.0F, 14.0F, 5.0F),
                ModelTransform.pivot(3.0F, 14.0F, 0.0F));
        root.addChild("tail", ModelPartBuilder.create().uv(0, 48)
                        .cuboid(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 8.0F),
                ModelTransform.pivot(0.0F, 10.0F, 3.0F));
        return TexturedModelData.of(data, 128, 128);
    }

    @Override
    public void setAngles(VerdenLycanthropeEntity entity, float limbAngle, float limbDistance,
                          float animationProgress, float headYaw, float headPitch) {
        head.yaw = headYaw * 0.017453292F;
        head.pitch = headPitch * 0.017453292F;
        body.roll = MathHelper.sin(animationProgress * 0.04F) * 0.018F;

        float stride = Math.min(1.0F, limbDistance) * 1.25F;
        rightArm.pitch = MathHelper.cos(limbAngle * 0.6662F + (float) Math.PI) * stride - 0.04F;
        leftArm.pitch = MathHelper.cos(limbAngle * 0.6662F) * stride - 0.04F;
        rightLeg.pitch = MathHelper.cos(limbAngle * 0.6662F) * 1.1F * stride;
        leftLeg.pitch = MathHelper.cos(limbAngle * 0.6662F + (float) Math.PI) * 1.1F * stride;

        if (entity.getTarget() != null) {
            rightArm.pitch = -0.72F;
            leftArm.pitch = -0.72F;
        }
        tail.yaw = MathHelper.sin(animationProgress * 0.08F) * 0.14F;
        tail.pitch = 0.18F + MathHelper.sin(animationProgress * 0.12F) * 0.04F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        root.render(matrices, vertices, light, overlay, color);
    }
}
