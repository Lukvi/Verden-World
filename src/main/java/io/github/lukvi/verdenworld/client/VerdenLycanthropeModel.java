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

/** Modelo quadrúpede cúbico original do licantropo, com focinho, orelhas, cauda e patas próprias. */
public final class VerdenLycanthropeModel extends EntityModel<VerdenLycanthropeEntity> {
    public static final EntityModelLayer LAYER =
            new EntityModelLayer(Identifier.of("verden_world", "lycanthrope"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart frontLeft;
    private final ModelPart frontRight;
    private final ModelPart backLeft;
    private final ModelPart backRight;

    public VerdenLycanthropeModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.tail = root.getChild("tail");
        this.frontLeft = root.getChild("front_left");
        this.frontRight = root.getChild("front_right");
        this.backLeft = root.getChild("back_left");
        this.backRight = root.getChild("back_right");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                        .cuboid(-6.0F, -4.0F, -9.0F, 12.0F, 8.0F, 18.0F),
                ModelTransform.pivot(0.0F, 10.0F, 0.0F));
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 28)
                        .cuboid(-4.0F, -4.0F, -4.0F, 8.0F, 7.0F, 7.0F),
                ModelTransform.pivot(0.0F, 8.0F, -8.0F));
        head.addChild("muzzle", ModelPartBuilder.create().uv(32, 28)
                        .cuboid(-2.0F, -1.0F, -3.0F, 4.0F, 3.0F, 4.0F),
                ModelTransform.pivot(0.0F, 1.0F, -4.0F));
        head.addChild("left_ear", ModelPartBuilder.create().uv(48, 28)
                        .cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                ModelTransform.pivot(-3.0F, -3.0F, -1.0F));
        head.addChild("right_ear", ModelPartBuilder.create().uv(48, 28)
                        .cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                ModelTransform.pivot(3.0F, -3.0F, -1.0F));

        root.addChild("tail", ModelPartBuilder.create().uv(0, 46)
                        .cuboid(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 9.0F),
                ModelTransform.pivot(0.0F, 9.0F, 8.0F));

        root.addChild("front_left", ModelPartBuilder.create().uv(32, 46)
                        .cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                ModelTransform.pivot(4.0F, 13.0F, -6.0F));
        root.addChild("front_right", ModelPartBuilder.create().uv(32, 46)
                        .cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                ModelTransform.pivot(-4.0F, 13.0F, -6.0F));
        root.addChild("back_left", ModelPartBuilder.create().uv(32, 46)
                        .cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                ModelTransform.pivot(4.0F, 13.0F, 6.0F));
        root.addChild("back_right", ModelPartBuilder.create().uv(32, 46)
                        .cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                ModelTransform.pivot(-4.0F, 13.0F, 6.0F));
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void setAngles(VerdenLycanthropeEntity entity, float limbAngle, float limbDistance,
                          float animationProgress, float headYaw, float headPitch) {
        head.yaw = headYaw * 0.017453292F;
        head.pitch = headPitch * 0.017453292F;
        body.roll = MathHelper.sin(animationProgress * 0.04F) * 0.018F;
        float stride = Math.min(1.0F, limbDistance) * 1.25F;
        frontLeft.pitch = MathHelper.cos(limbAngle * 0.6662F) * stride;
        frontRight.pitch = MathHelper.cos(limbAngle * 0.6662F + (float) Math.PI) * stride;
        backLeft.pitch = MathHelper.cos(limbAngle * 0.6662F + (float) Math.PI) * stride;
        backRight.pitch = MathHelper.cos(limbAngle * 0.6662F) * stride;
        tail.yaw = MathHelper.sin(animationProgress * 0.08F) * 0.14F;
        tail.pitch = 0.18F + MathHelper.sin(animationProgress * 0.12F) * 0.04F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        root.render(matrices, vertices, light, overlay, color);
    }
}
