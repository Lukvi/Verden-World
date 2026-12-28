package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/flerin_guardas.py. Não edite à mão. */
final class GuardGeometry {
    public static TexturedModelData sword() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(20, 0)
                .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(52, 0)
                .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(76, 0)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(92, 0)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(108, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(124, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(1.9F, 12.0F, 0.0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(58, 18)
                .cuboid(-0.8F, -3.8F, -4.9F, 1.6F, 2.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_sides", ModelPartBuilder.create().uv(166, 0)
                .cuboid(-4.5F, -8.4F, -3.8F, 9.0F, 3.0F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("beard", ModelPartBuilder.create().uv(22, 18)
                .cuboid(-3.0F, -1.8F, -4.8F, 6.0F, 3.6F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("satchel", ModelPartBuilder.create().uv(38, 18)
                .cuboid(-1.2F, 7.0F, -2.0F, 3.6F, 4.0F, 1.8F),
                ModelTransform.pivot(-2.6F, 2.6F, -1.2F));
        p_head.addChild("bandana", ModelPartBuilder.create().uv(202, 0)
                .cuboid(-4.5F, -8.8F, -4.5F, 9.0F, 2.2F, 9.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("pauldron", ModelPartBuilder.create().uv(0, 18)
                .cuboid(-3.6F, -2.8F, -2.6F, 5.0F, 3.4F, 5.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("grip", ModelPartBuilder.create().uv(50, 18)
                .cuboid(-0.6F, 7.5F, -1.0F, 1.2F, 2.5F, 1.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("crossguard", ModelPartBuilder.create().uv(64, 18)
                .cuboid(-1.8F, 9.6F, -1.4F, 3.6F, 1.0F, 2.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("blade", ModelPartBuilder.create().uv(140, 0)
                .cuboid(-0.5F, 9.8F, -13.0F, 1.0F, 1.6F, 12.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_left_arm.addChild("shield", ModelPartBuilder.create().uv(0, 0)
                .cuboid(0.8F, 1.0F, -4.0F, 1.2F, 10.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }
    public static TexturedModelData spear() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(8, 0)
                .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(40, 0)
                .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(64, 0)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
        root.addChild("left_arm", ModelPartBuilder.create().uv(80, 0)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(96, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(112, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(1.9F, 12.0F, 0.0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(76, 28)
                .cuboid(-0.8F, -3.8F, -4.9F, 1.6F, 2.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_long", ModelPartBuilder.create().uv(148, 0)
                .cuboid(-4.4F, -7.0F, 3.2F, 8.8F, 11.0F, 1.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_sides", ModelPartBuilder.create().uv(170, 0)
                .cuboid(-4.5F, -8.4F, -3.8F, 9.0F, 3.0F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("cape", ModelPartBuilder.create().uv(128, 0)
                .cuboid(-4.5F, 0.0F, 2.2F, 9.0F, 14.0F, 0.7F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("satchel", ModelPartBuilder.create().uv(48, 28)
                .cuboid(-1.2F, 7.0F, -2.0F, 3.6F, 4.0F, 1.8F),
                ModelTransform.pivot(-2.6F, 2.6F, -1.2F));
        p_body.addChild("collar", ModelPartBuilder.create().uv(20, 28)
                .cuboid(-4.4F, -0.4F, -2.5F, 8.8F, 1.8F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("headband", ModelPartBuilder.create().uv(206, 0)
                .cuboid(-4.6F, -7.4F, -4.6F, 9.2F, 1.2F, 9.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("bracer", ModelPartBuilder.create().uv(0, 28)
                .cuboid(-2.3F, 4.0F, -2.3F, 4.6F, 4.0F, 4.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("shaft", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-0.6F, -10.0F, -1.8F, 1.2F, 26.0F, 1.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("tip", ModelPartBuilder.create().uv(60, 28)
                .cuboid(-1.0F, -15.0F, -1.7F, 2.0F, 5.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("tassel", ModelPartBuilder.create().uv(66, 28)
                .cuboid(-1.2F, -10.0F, -2.0F, 2.4F, 2.0F, 1.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }
}
