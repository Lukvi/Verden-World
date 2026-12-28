package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/flerin_banca.py. Não edite à mão. */
final class StallGeometry {
    public static TexturedModelData stall() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 38)
                .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 8.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(32, 38)
                .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 8.0F));
        p_body.addChild("vendor_apron", ModelPartBuilder.create().uv(186, 38)
                .cuboid(-3.0F, 1.0F, -2.45F, 6.0F, 9.0F, 0.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(56, 38)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-5.0F, 2.0F, 8.0F));
        root.addChild("left_arm", ModelPartBuilder.create().uv(72, 38)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 8.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(88, 38)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-1.9F, 12.0F, 8.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(104, 38)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(1.9F, 12.0F, 8.0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(146, 64)
                .cuboid(-0.8F, -3.8F, -4.9F, 1.6F, 2.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_sides", ModelPartBuilder.create().uv(150, 38)
                .cuboid(-4.5F, -8.4F, -3.8F, 9.0F, 3.0F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("bun", ModelPartBuilder.create().uv(100, 54)
                .cuboid(-2.5F, -10.0F, 1.0F, 5.0F, 4.0F, 4.5F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("collar", ModelPartBuilder.create().uv(154, 54)
                .cuboid(-4.4F, -0.4F, -2.5F, 8.8F, 1.8F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("ladle", ModelPartBuilder.create().uv(120, 54)
                .cuboid(-0.5F, 8.0F, -7.0F, 1.0F, 1.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("counter", ModelPartBuilder.create().uv(162, 0)
                .cuboid(-16.0F, 0.0F, -3.0F, 32.0F, 11.0F, 6.0F),
                ModelTransform.pivot(0.0F, 13.0F, -3.0F));
        root.addChild("board", ModelPartBuilder.create().uv(0, 54)
                .cuboid(-17.0F, -1.4F, -4.0F, 34.0F, 1.4F, 8.0F),
                ModelTransform.pivot(0.0F, 13.0F, -3.0F));
        root.addChild("pot", ModelPartBuilder.create().uv(120, 38)
                .cuboid(-4.0F, -6.0F, -3.5F, 8.0F, 6.0F, 7.0F),
                ModelTransform.pivot(-6.0F, 11.6F, -3.0F));
        root.addChild("stew", ModelPartBuilder.create().uv(182, 54)
                .cuboid(-3.2F, -6.4F, -2.8F, 6.4F, 0.6F, 5.6F),
                ModelTransform.pivot(-6.0F, 11.6F, -3.0F));
        root.addChild("pole_l", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 36.0F, 1.6F),
                ModelTransform.pivot(-17.0F, -12.0F, -6.0F));
        root.addChild("pole_r", ModelPartBuilder.create().uv(8, 0)
                .cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 36.0F, 1.6F),
                ModelTransform.pivot(17.0F, -12.0F, -6.0F));
        root.addChild("pole_bl", ModelPartBuilder.create().uv(16, 0)
                .cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 36.0F, 1.6F),
                ModelTransform.pivot(-17.0F, -12.0F, 14.0F));
        root.addChild("pole_br", ModelPartBuilder.create().uv(24, 0)
                .cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 36.0F, 1.6F),
                ModelTransform.pivot(17.0F, -12.0F, 14.0F));
        root.addChild("roof", ModelPartBuilder.create().uv(32, 0)
                .cuboid(-19.0F, -1.0F, -10.0F, 38.0F, 1.4F, 27.0F),
                ModelTransform.of(0.0F, -12.0F, 0.0F, 0.08F, 0.0F, 0.0F));
        root.addChild("flap", ModelPartBuilder.create().uv(68, 64)
                .cuboid(-19.0F, 0.0F, -0.4F, 38.0F, 4.0F, 0.8F),
                ModelTransform.pivot(0.0F, -12.4F, -10.0F));
        root.addChild("basket0", ModelPartBuilder.create().uv(208, 54)
                .cuboid(-2.2F, -2.0F, -2.4F, 4.4F, 2.0F, 4.8F),
                ModelTransform.pivot(2.0F, 11.6F, -3.0F));
        root.addChild("fruit0", ModelPartBuilder.create().uv(20, 64)
                .cuboid(-1.6F, -3.4F, -1.8F, 3.2F, 1.6F, 3.6F),
                ModelTransform.pivot(2.0F, 11.6F, -3.0F));
        root.addChild("basket1", ModelPartBuilder.create().uv(228, 54)
                .cuboid(-2.2F, -2.0F, -2.4F, 4.4F, 2.0F, 4.8F),
                ModelTransform.pivot(7.0F, 11.6F, -3.0F));
        root.addChild("fruit1", ModelPartBuilder.create().uv(36, 64)
                .cuboid(-1.6F, -3.4F, -1.8F, 3.2F, 1.6F, 3.6F),
                ModelTransform.pivot(7.0F, 11.6F, -3.0F));
        root.addChild("basket2", ModelPartBuilder.create().uv(0, 64)
                .cuboid(-2.2F, -2.0F, -2.4F, 4.4F, 2.0F, 4.8F),
                ModelTransform.pivot(12.0F, 11.6F, -3.0F));
        root.addChild("fruit2", ModelPartBuilder.create().uv(52, 64)
                .cuboid(-1.6F, -3.4F, -1.8F, 3.2F, 1.6F, 3.6F),
                ModelTransform.pivot(12.0F, 11.6F, -3.0F));
        root.addChild("hang0", ModelPartBuilder.create().uv(138, 54)
                .cuboid(-0.9F, 0.0F, -0.9F, 1.8F, 6.0F, 1.8F),
                ModelTransform.pivot(-13.0F, -11.0F, -7.0F));
        root.addChild("hang1", ModelPartBuilder.create().uv(84, 54)
                .cuboid(-0.9F, 0.0F, -0.9F, 1.8F, 8.0F, 1.8F),
                ModelTransform.pivot(-10.0F, -11.0F, -7.0F));
        root.addChild("hang2", ModelPartBuilder.create().uv(146, 54)
                .cuboid(-0.9F, 0.0F, -0.9F, 1.8F, 6.0F, 1.8F),
                ModelTransform.pivot(9.0F, -11.0F, -7.0F));
        root.addChild("hang3", ModelPartBuilder.create().uv(92, 54)
                .cuboid(-0.9F, 0.0F, -0.9F, 1.8F, 8.0F, 1.8F),
                ModelTransform.pivot(12.0F, -11.0F, -7.0F));
        root.addChild("fly0", ModelPartBuilder.create().uv(152, 64)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 0.8F, 0.8F),
                ModelTransform.pivot(7.0F, 6.0F, -4.0F));
        root.addChild("fly1", ModelPartBuilder.create().uv(156, 64)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 0.8F, 0.8F),
                ModelTransform.pivot(7.0F, 6.0F, -4.0F));
        root.addChild("fly2", ModelPartBuilder.create().uv(160, 64)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 0.8F, 0.8F),
                ModelTransform.pivot(7.0F, 6.0F, -4.0F));
        return TexturedModelData.of(data, 256, 256);
    }
    public static TexturedModelData lizard() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-2.0F, -2.0F, -3.5F, 4.0F, 2.4F, 7.0F),
                ModelTransform.pivot(0.0F, 22.6F, 0.0F));
        root.addChild("head", ModelPartBuilder.create().uv(36, 0)
                .cuboid(-1.6F, -1.8F, -3.6F, 3.2F, 2.0F, 3.6F),
                ModelTransform.pivot(0.0F, 22.4F, -3.4F));
        ModelPartData p_tail = root.addChild("tail", ModelPartBuilder.create().uv(22, 0)
                .cuboid(-1.0F, -1.0F, 0.0F, 2.0F, 1.4F, 5.0F),
                ModelTransform.pivot(0.0F, 22.6F, 3.4F));
        p_tail.addChild("tip", ModelPartBuilder.create().uv(52, 0)
                .cuboid(-0.5F, -0.5F, 0.0F, 1.0F, 0.9F, 5.0F),
                ModelTransform.pivot(0.0F, -0.3F, 4.8F));
        root.addChild("leg_fr", ModelPartBuilder.create().uv(0, 10)
                .cuboid(-2.4F, 0.0F, -0.6F, 2.4F, 1.0F, 1.2F),
                ModelTransform.pivot(-2.0F, 23.0F, -2.4F));
        root.addChild("leg_fl", ModelPartBuilder.create().uv(10, 10)
                .cuboid(0.0F, 0.0F, -0.6F, 2.4F, 1.0F, 1.2F),
                ModelTransform.pivot(2.0F, 23.0F, -2.4F));
        root.addChild("leg_br", ModelPartBuilder.create().uv(20, 10)
                .cuboid(-2.4F, 0.0F, -0.6F, 2.4F, 1.0F, 1.2F),
                ModelTransform.pivot(-2.0F, 23.0F, 2.4F));
        root.addChild("leg_bl", ModelPartBuilder.create().uv(30, 10)
                .cuboid(0.0F, 0.0F, -0.6F, 2.4F, 1.0F, 1.2F),
                ModelTransform.pivot(2.0F, 23.0F, 2.4F));
        return TexturedModelData.of(data, 64, 64);
    }
}
