package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

/** Troll curvado, de braços longos, com passada pesada e golpe de cima para baixo. */
final class TrollModel<T extends MobEntity> extends EntityModel<T> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    TrollModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance,
                          float animationProgress, float headYaw, float headPitch) {
        head.yaw = headYaw * 0.017453292F;
        head.pitch = headPitch * 0.017453292F;
        float walk = Math.min(1.0F, limbDistance);
        float swing = MathHelper.cos(limbAngle * 0.5F) * walk;
        float breath = MathHelper.sin(animationProgress * 0.05F) * 0.05F;
        rightLeg.pitch = swing * 1.1F;
        leftLeg.pitch = -swing * 1.1F;
        float smash = MathHelper.sin(handSwingProgress * (float) Math.PI) * 2.2F;
        rightArm.pitch = -swing * 0.8F + breath - smash;
        leftArm.pitch = swing * 0.8F - breath - smash;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        root.render(matrices, vertices, light, overlay, color);
    }
}
