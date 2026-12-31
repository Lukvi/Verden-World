package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/maariz_surpresas.py. Não edite à mão. */
final class SurpriseGeometry {
    public static TexturedModelData mark() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("cross", ModelPartBuilder.create().uv(8, 0)
                .cuboid(-8.0F, -0.6F, -8.0F, 16.0F, 0.6F, 16.0F),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("shovel", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-0.6F, -18.0F, -0.6F, 1.2F, 18.0F, 1.2F),
                ModelTransform.of(9.0F, 24.0F, 5.0F, 0.0F, 0.0F, -0.25F));
        root.addChild("grip", ModelPartBuilder.create().uv(0, 20)
                .cuboid(-2.0F, -19.4F, -0.6F, 4.0F, 1.4F, 1.2F),
                ModelTransform.of(9.0F, 24.0F, 5.0F, 0.0F, 0.0F, -0.25F));
        root.addChild("mound", ModelPartBuilder.create().uv(72, 0)
                .cuboid(-4.0F, -3.0F, -4.0F, 8.0F, 3.0F, 8.0F),
                ModelTransform.pivot(-10.0F, 24.0F, 7.0F));
        root.addChild("skull", ModelPartBuilder.create().uv(104, 0)
                .cuboid(-2.0F, -3.4F, -2.0F, 4.0F, 3.4F, 4.0F),
                ModelTransform.of(-9.0F, 24.0F, -8.0F, 0.0F, 0.6F, 0.0F));
        return TexturedModelData.of(data, 128, 128);
    }
    public static TexturedModelData red() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(32, 0)
                .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(56, 0)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(72, 0)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(88, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(104, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(1.9F, 12.0F, 0.0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(44, 16)
                .cuboid(-0.8F, -3.8F, -4.9F, 1.6F, 2.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_sides", ModelPartBuilder.create().uv(120, 0)
                .cuboid(-4.5F, -8.4F, -3.8F, 9.0F, 3.0F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("beard", ModelPartBuilder.create().uv(28, 16)
                .cuboid(-3.0F, -1.8F, -4.8F, 6.0F, 3.6F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("sash", ModelPartBuilder.create().uv(0, 16)
                .cuboid(-4.4F, 8.6F, -2.4F, 8.8F, 2.6F, 4.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("headband", ModelPartBuilder.create().uv(156, 0)
                .cuboid(-4.5F, -6.6F, -4.5F, 9.0F, 1.4F, 9.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("wrap_r", ModelPartBuilder.create().uv(192, 0)
                .cuboid(-2.4F, 5.6F, -2.4F, 4.8F, 4.6F, 4.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_left_arm.addChild("wrap_l", ModelPartBuilder.create().uv(212, 0)
                .cuboid(-2.4F, 5.6F, -2.4F, 4.8F, 4.6F, 4.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }
    public static TexturedModelData black() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(32, 0)
                .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(56, 0)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(72, 0)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(88, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(104, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(1.9F, 12.0F, 0.0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(44, 16)
                .cuboid(-0.8F, -3.8F, -4.9F, 1.6F, 2.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_sides", ModelPartBuilder.create().uv(120, 0)
                .cuboid(-4.5F, -8.4F, -3.8F, 9.0F, 3.0F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("beard", ModelPartBuilder.create().uv(28, 16)
                .cuboid(-3.0F, -1.8F, -4.8F, 6.0F, 3.6F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("sash", ModelPartBuilder.create().uv(0, 16)
                .cuboid(-4.4F, 8.6F, -2.4F, 8.8F, 2.6F, 4.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("headband", ModelPartBuilder.create().uv(156, 0)
                .cuboid(-4.5F, -6.6F, -4.5F, 9.0F, 1.4F, 9.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("wrap_r", ModelPartBuilder.create().uv(192, 0)
                .cuboid(-2.4F, 5.6F, -2.4F, 4.8F, 4.6F, 4.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_left_arm.addChild("wrap_l", ModelPartBuilder.create().uv(212, 0)
                .cuboid(-2.4F, 5.6F, -2.4F, 4.8F, 4.6F, 4.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }
}
