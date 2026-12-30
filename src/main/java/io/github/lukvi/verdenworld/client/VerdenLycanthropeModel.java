package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenLycanthropeEntity;
import net.minecraft.client.model.ModelPart;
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
 * A geometria cúbica (ModelPartBuilder) vem de tools/arte/licantropo.py, independente do lobo vanilla.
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
        return LycanthropeGeometry.data();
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
        rightLeg.pitch = -0.5F + MathHelper.cos(limbAngle * 0.6662F) * 1.1F * stride;
        leftLeg.pitch = -0.5F + MathHelper.cos(limbAngle * 0.6662F + (float) Math.PI) * 1.1F * stride;

        if (entity.getTarget() != null) {
            rightArm.pitch = -0.9F + MathHelper.sin(animationProgress * 0.5F) * 0.35F;
            leftArm.pitch = -0.9F - MathHelper.sin(animationProgress * 0.5F) * 0.35F;
        }
        tail.yaw = MathHelper.sin(animationProgress * 0.08F) * 0.14F;
        tail.pitch = -0.35F + MathHelper.sin(animationProgress * 0.12F) * 0.04F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        root.render(matrices, vertices, light, overlay, color);
    }
}
