package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/maariz_vida.py. Não edite à mão. */
final class MaarizGeometry {
    public static TexturedModelData rack() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("post_a", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-1.0F, -30.0F, -1.0F, 2.0F, 30.0F, 2.0F),
                ModelTransform.pivot(-18.0F, 24.0F, 0.0F));
        root.addChild("post_b", ModelPartBuilder.create().uv(8, 0)
                .cuboid(-1.0F, -30.0F, -1.0F, 2.0F, 30.0F, 2.0F),
                ModelTransform.pivot(18.0F, 24.0F, 0.0F));
        root.addChild("beam", ModelPartBuilder.create().uv(144, 0)
                .cuboid(-19.0F, -1.0F, -0.8F, 38.0F, 1.4F, 1.6F),
                ModelTransform.pivot(0.0F, -5.0F, 0.0F));
        root.addChild("net_r", ModelPartBuilder.create().uv(16, 0)
                .cuboid(-8.0F, 0.0F, -0.3F, 16.0F, 20.0F, 0.5F),
                ModelTransform.pivot(-8.5F, -4.6F, -0.6F));
        root.addChild("net_l", ModelPartBuilder.create().uv(50, 0)
                .cuboid(-8.0F, 0.0F, -0.3F, 16.0F, 17.0F, 0.5F),
                ModelTransform.pivot(8.5F, -4.6F, 0.6F));
        root.addChild("fish0", ModelPartBuilder.create().uv(84, 0)
                .cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 6.0F, 1.0F),
                ModelTransform.pivot(-12.0F, -3.8F, -2.0F));
        root.addChild("fish1", ModelPartBuilder.create().uv(90, 0)
                .cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 6.0F, 1.0F),
                ModelTransform.pivot(-4.0F, -3.8F, -2.0F));
        root.addChild("fish2", ModelPartBuilder.create().uv(96, 0)
                .cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 6.0F, 1.0F),
                ModelTransform.pivot(4.0F, -3.8F, -2.0F));
        root.addChild("fish3", ModelPartBuilder.create().uv(102, 0)
                .cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 6.0F, 1.0F),
                ModelTransform.pivot(12.0F, -3.8F, -2.0F));
        root.addChild("float0", ModelPartBuilder.create().uv(108, 0)
                .cuboid(-1.2F, -1.2F, -1.2F, 2.4F, 2.4F, 2.4F),
                ModelTransform.pivot(-15.0F, 23.0F, 4.0F));
        root.addChild("float1", ModelPartBuilder.create().uv(120, 0)
                .cuboid(-1.2F, -1.2F, -1.2F, 2.4F, 2.4F, 2.4F),
                ModelTransform.pivot(-9.0F, 23.0F, 4.0F));
        root.addChild("float2", ModelPartBuilder.create().uv(132, 0)
                .cuboid(-1.2F, -1.2F, -1.2F, 2.4F, 2.4F, 2.4F),
                ModelTransform.pivot(-3.0F, 23.0F, 4.0F));
        return TexturedModelData.of(data, 256, 256);
    }
    public static TexturedModelData smokehouse() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("base", ModelPartBuilder.create().uv(56, 0)
                .cuboid(-8.0F, -7.0F, -7.0F, 16.0F, 7.0F, 14.0F),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("mouth", ModelPartBuilder.create().uv(6, 50)
                .cuboid(-3.0F, -5.0F, -0.4F, 6.0F, 5.0F, 0.8F),
                ModelTransform.pivot(0.0F, 24.0F, -7.0F));
        root.addChild("wall_r", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-1.0F, -18.0F, -6.0F, 2.0F, 18.0F, 12.0F),
                ModelTransform.pivot(-7.0F, 17.0F, 0.0F));
        root.addChild("wall_l", ModelPartBuilder.create().uv(28, 0)
                .cuboid(-1.0F, -18.0F, -6.0F, 2.0F, 18.0F, 12.0F),
                ModelTransform.pivot(7.0F, 17.0F, 0.0F));
        root.addChild("back", ModelPartBuilder.create().uv(0, 30)
                .cuboid(-6.0F, -18.0F, -1.0F, 12.0F, 18.0F, 2.0F),
                ModelTransform.pivot(0.0F, 17.0F, 5.0F));
        root.addChild("roof", ModelPartBuilder.create().uv(28, 30)
                .cuboid(-10.0F, -2.4F, -8.0F, 20.0F, 2.4F, 16.0F),
                ModelTransform.pivot(0.0F, -1.0F, 0.0F));
        root.addChild("chimney", ModelPartBuilder.create().uv(100, 30)
                .cuboid(-2.0F, -5.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                ModelTransform.pivot(0.0F, -3.4F, 2.0F));
        root.addChild("rod", ModelPartBuilder.create().uv(20, 50)
                .cuboid(-6.0F, -0.4F, -0.4F, 12.0F, 0.8F, 0.8F),
                ModelTransform.pivot(0.0F, 2.0F, -2.0F));
        root.addChild("fish0", ModelPartBuilder.create().uv(116, 30)
                .cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 6.0F, 1.0F),
                ModelTransform.pivot(-4.0F, 2.4F, -2.0F));
        root.addChild("fish1", ModelPartBuilder.create().uv(122, 30)
                .cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 6.0F, 1.0F),
                ModelTransform.pivot(0.0F, 2.4F, -2.0F));
        root.addChild("fish2", ModelPartBuilder.create().uv(0, 50)
                .cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 6.0F, 1.0F),
                ModelTransform.pivot(4.0F, 2.4F, -2.0F));
        return TexturedModelData.of(data, 128, 128);
    }
    public static TexturedModelData fisher() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(40, 0)
                .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(72, 0)
                .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(96, 0)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
        root.addChild("left_arm", ModelPartBuilder.create().uv(112, 0)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(128, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.of(-1.9F, 12.0F, 0.0F, -1.5F, 0.25F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(144, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.of(1.9F, 12.0F, 0.0F, -1.5F, -0.25F, 0.0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(122, 21)
                .cuboid(-0.8F, -3.8F, -4.9F, 1.6F, 2.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_sides", ModelPartBuilder.create().uv(200, 0)
                .cuboid(-4.5F, -8.4F, -3.8F, 9.0F, 3.0F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("beard", ModelPartBuilder.create().uv(84, 21)
                .cuboid(-3.0F, -1.8F, -4.8F, 6.0F, 3.6F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("satchel", ModelPartBuilder.create().uv(100, 21)
                .cuboid(-1.2F, 7.0F, -2.0F, 3.6F, 4.0F, 1.8F),
                ModelTransform.pivot(-2.6F, 2.6F, -1.2F));
        p_body.addChild("collar", ModelPartBuilder.create().uv(56, 21)
                .cuboid(-4.4F, -0.4F, -2.5F, 8.8F, 1.8F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("cap", ModelPartBuilder.create().uv(160, 0)
                .cuboid(-4.6F, -9.6F, -4.6F, 9.2F, 3.0F, 9.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("crate", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-5.0F, 0.0F, -5.0F, 10.0F, 11.0F, 10.0F),
                ModelTransform.pivot(0.0F, 13.0F, 2.0F));
        root.addChild("net", ModelPartBuilder.create().uv(0, 21)
                .cuboid(-9.0F, 0.0F, -7.0F, 18.0F, 0.6F, 10.0F),
                ModelTransform.of(0.0F, 13.0F, -4.0F, 0.25F, 0.0F, 0.0F));
        p_right_arm.addChild("needle", ModelPartBuilder.create().uv(112, 21)
                .cuboid(-0.4F, 10.0F, -3.0F, 0.8F, 0.8F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }
    public static TexturedModelData child() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-3.2F, -6.4F, -3.2F, 6.4F, 6.4F, 6.4F),
                ModelTransform.pivot(0.0F, 9.12F, 0.0F));
        root.addChild("body", ModelPartBuilder.create().uv(28, 0)
                .cuboid(-2.48F, 0.0F, -1.24F, 4.96F, 7.44F, 2.48F),
                ModelTransform.pivot(0.0F, 9.12F, 0.0F));
        root.addChild("right_arm", ModelPartBuilder.create().uv(44, 0)
                .cuboid(-1.24F, -1.24F, -1.24F, 2.48F, 7.44F, 2.48F),
                ModelTransform.pivot(-3.1F, 10.36F, 0.0F));
        root.addChild("left_arm", ModelPartBuilder.create().uv(56, 0)
                .cuboid(-1.24F, -1.24F, -1.24F, 2.48F, 7.44F, 2.48F),
                ModelTransform.pivot(3.1F, 10.36F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(68, 0)
                .cuboid(-1.24F, 0.0F, -1.24F, 2.48F, 7.44F, 2.48F),
                ModelTransform.pivot(-1.178F, 16.56F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(80, 0)
                .cuboid(-1.24F, 0.0F, -1.24F, 2.48F, 7.44F, 2.48F),
                ModelTransform.pivot(1.178F, 16.56F, 0.0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(122, 0)
                .cuboid(-0.64F, -3.04F, -3.92F, 1.28F, 1.6F, 0.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_sides", ModelPartBuilder.create().uv(92, 0)
                .cuboid(-3.6F, -6.72F, -3.04F, 7.2F, 2.4F, 6.72F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 128, 128);
    }
    public static TexturedModelData crab() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-4.0F, -2.0F, -3.0F, 8.0F, 3.0F, 6.0F),
                ModelTransform.pivot(0.0F, 21.6F, 0.0F));
        root.addChild("eye_r", ModelPartBuilder.create().uv(60, 0)
                .cuboid(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                ModelTransform.pivot(-1.6F, 19.6F, -2.6F));
        root.addChild("eye_l", ModelPartBuilder.create().uv(0, 9)
                .cuboid(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                ModelTransform.pivot(1.6F, 19.6F, -2.6F));
        root.addChild("claw_r", ModelPartBuilder.create().uv(28, 0)
                .cuboid(-1.6F, -1.4F, -3.4F, 3.2F, 2.4F, 3.4F),
                ModelTransform.of(-4.4F, 21.0F, -2.6F, 0.0F, 0.4F, 0.0F));
        root.addChild("leg_r0", ModelPartBuilder.create().uv(4, 9)
                .cuboid(-3.4F, -0.4F, -0.4F, 3.4F, 0.8F, 0.8F),
                ModelTransform.of(-4.0F, 21.8F, -1.4F, 0.0F, 0.0F, -0.5F));
        root.addChild("leg_r1", ModelPartBuilder.create().uv(14, 9)
                .cuboid(-3.4F, -0.4F, -0.4F, 3.4F, 0.8F, 0.8F),
                ModelTransform.of(-4.0F, 21.8F, 0.4F, 0.0F, 0.0F, -0.5F));
        root.addChild("leg_r2", ModelPartBuilder.create().uv(24, 9)
                .cuboid(-3.4F, -0.4F, -0.4F, 3.4F, 0.8F, 0.8F),
                ModelTransform.of(-4.0F, 21.8F, 2.2F, 0.0F, 0.0F, -0.5F));
        root.addChild("claw_l", ModelPartBuilder.create().uv(44, 0)
                .cuboid(-1.6F, -1.4F, -3.4F, 3.2F, 2.4F, 3.4F),
                ModelTransform.of(4.4F, 21.0F, -2.6F, 0.0F, -0.4F, 0.0F));
        root.addChild("leg_l0", ModelPartBuilder.create().uv(34, 9)
                .cuboid(0.0F, -0.4F, -0.4F, 3.4F, 0.8F, 0.8F),
                ModelTransform.of(4.0F, 21.8F, -1.4F, 0.0F, 0.0F, 0.5F));
        root.addChild("leg_l1", ModelPartBuilder.create().uv(44, 9)
                .cuboid(0.0F, -0.4F, -0.4F, 3.4F, 0.8F, 0.8F),
                ModelTransform.of(4.0F, 21.8F, 0.4F, 0.0F, 0.0F, 0.5F));
        root.addChild("leg_l2", ModelPartBuilder.create().uv(54, 9)
                .cuboid(0.0F, -0.4F, -0.4F, 3.4F, 0.8F, 0.8F),
                ModelTransform.of(4.0F, 21.8F, 2.2F, 0.0F, 0.0F, 0.5F));
        return TexturedModelData.of(data, 64, 64);
    }
}
