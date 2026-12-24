package io.github.lukvi.verdenworld.client;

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
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Quadrúpede cúbico compartilhado pelo cervo e pelo javali; filhotes são desenhados menores. */
public final class FaunaModel<T extends MobEntity> extends EntityModel<T> {
    public static final EntityModelLayer DEER = new EntityModelLayer(Identifier.of("verden_world", "deer"), "main");
    public static final EntityModelLayer BOAR = new EntityModelLayer(Identifier.of("verden_world", "boar"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;

    public FaunaModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("left_front_leg");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
    }

    public static TexturedModelData deerData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData bodyPart = root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                        .cuboid(-4.0F, -4.0F, -7.0F, 8.0F, 8.0F, 14.0F),
                ModelTransform.pivot(0.0F, 11.0F, 0.0F));
        ModelPartData headPart = root.addChild("head", ModelPartBuilder.create().uv(0, 22)
                        .cuboid(-2.5F, -8.0F, -5.0F, 5.0F, 5.0F, 7.0F),
                ModelTransform.pivot(0.0F, 8.0F, -7.0F));
        root.addChild("right_front_leg", ModelPartBuilder.create().uv(0, 36)
                        .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                ModelTransform.pivot(-2.5F, 15.0F, -5.0F));
        root.addChild("left_front_leg", ModelPartBuilder.create().uv(8, 36)
                        .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                ModelTransform.pivot(2.5F, 15.0F, -5.0F));
        root.addChild("right_hind_leg", ModelPartBuilder.create().uv(16, 36)
                        .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                ModelTransform.pivot(-2.5F, 15.0F, 5.0F));
        root.addChild("left_hind_leg", ModelPartBuilder.create().uv(24, 36)
                        .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                ModelTransform.pivot(2.5F, 15.0F, 5.0F));
        headPart.addChild("neck", ModelPartBuilder.create().uv(24, 22)
                        .cuboid(-1.5F, -4.0F, -2.0F, 3.0F, 7.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        headPart.addChild("left_antler", ModelPartBuilder.create().uv(38, 22)
                        .cuboid(1.5F, -14.0F, -1.0F, 1.0F, 6.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        headPart.addChild("right_antler", ModelPartBuilder.create().uv(38, 22)
                        .cuboid(-2.5F, -14.0F, -1.0F, 1.0F, 6.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        headPart.addChild("left_tine", ModelPartBuilder.create().uv(42, 22)
                        .cuboid(2.5F, -12.0F, -1.0F, 2.0F, 1.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        headPart.addChild("right_tine", ModelPartBuilder.create().uv(42, 22)
                        .cuboid(-4.5F, -12.0F, -1.0F, 2.0F, 1.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        bodyPart.addChild("tail", ModelPartBuilder.create().uv(48, 22)
                        .cuboid(-1.5F, -4.0F, 7.0F, 3.0F, 3.0F, 2.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 64, 64);
    }

    public static TexturedModelData boarData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData bodyPart = root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                        .cuboid(-5.0F, -5.0F, -7.0F, 10.0F, 10.0F, 14.0F),
                ModelTransform.pivot(0.0F, 14.0F, 0.0F));
        ModelPartData headPart = root.addChild("head", ModelPartBuilder.create().uv(0, 24)
                        .cuboid(-4.0F, -4.0F, -6.0F, 8.0F, 8.0F, 6.0F),
                ModelTransform.pivot(0.0F, 15.0F, -7.0F));
        root.addChild("right_front_leg", ModelPartBuilder.create().uv(0, 38)
                        .cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F),
                ModelTransform.pivot(-3.0F, 19.0F, -5.0F));
        root.addChild("left_front_leg", ModelPartBuilder.create().uv(12, 38)
                        .cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F),
                ModelTransform.pivot(3.0F, 19.0F, -5.0F));
        root.addChild("right_hind_leg", ModelPartBuilder.create().uv(24, 38)
                        .cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F),
                ModelTransform.pivot(-3.0F, 19.0F, 5.0F));
        root.addChild("left_hind_leg", ModelPartBuilder.create().uv(36, 38)
                        .cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F),
                ModelTransform.pivot(3.0F, 19.0F, 5.0F));
        bodyPart.addChild("mane", ModelPartBuilder.create().uv(0, 46)
                        .cuboid(-1.0F, -7.0F, -5.0F, 2.0F, 2.0F, 9.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        headPart.addChild("snout", ModelPartBuilder.create().uv(28, 24)
                        .cuboid(-2.0F, 0.0F, -9.0F, 4.0F, 3.0F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        headPart.addChild("left_tusk", ModelPartBuilder.create().uv(42, 24)
                        .cuboid(2.0F, 0.0F, -8.0F, 1.0F, 3.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        headPart.addChild("right_tusk", ModelPartBuilder.create().uv(42, 24)
                        .cuboid(-3.0F, 0.0F, -8.0F, 1.0F, 3.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance,
                          float animationProgress, float headYaw, float headPitch) {
        head.yaw = headYaw * 0.017453292F;
        head.pitch = headPitch * 0.017453292F;
        float swing = MathHelper.cos(limbAngle * 0.6662F) * 1.2F * limbDistance;
        rightFrontLeg.pitch = swing;
        leftHindLeg.pitch = swing;
        leftFrontLeg.pitch = -swing;
        rightHindLeg.pitch = -swing;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        matrices.push();
        if (child) {
            matrices.translate(0.0F, 0.75F, 0.0F);
            matrices.scale(0.5F, 0.5F, 0.5F);
        }
        root.render(matrices, vertices, light, overlay, color);
        matrices.pop();
    }
}
