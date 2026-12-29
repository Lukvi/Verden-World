package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/jord_vida.py. Não edite à mão. */
final class JordGeometry {
    public static TexturedModelData gargoyle() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("plinth", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-5.0F, -8.0F, -5.0F, 10.0F, 8.0F, 10.0F),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("ledge", ModelPartBuilder.create().uv(0, 18)
                .cuboid(-6.0F, -2.0F, -6.0F, 12.0F, 2.0F, 12.0F),
                ModelTransform.pivot(0.0F, 16.0F, 0.0F));
        root.addChild("body", ModelPartBuilder.create().uv(72, 0)
                .cuboid(-3.5F, -7.0F, -2.5F, 7.0F, 8.0F, 7.0F),
                ModelTransform.of(0.0F, 13.0F, 1.0F, 0.35F, 0.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(48, 18)
                .cuboid(-3.0F, -5.0F, -4.0F, 6.0F, 5.0F, 6.0F),
                ModelTransform.pivot(0.0F, 6.6F, -2.0F));
        p_head.addChild("snout", ModelPartBuilder.create().uv(96, 18)
                .cuboid(-2.0F, -2.4F, -6.0F, 4.0F, 2.4F, 2.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("horn_r", ModelPartBuilder.create().uv(110, 18)
                .cuboid(-0.7F, -4.0F, -0.7F, 1.4F, 4.0F, 1.4F),
                ModelTransform.of(-2.2F, -4.6F, -0.5F, -0.4F, 0.0F, -0.5F));
        p_head.addChild("eye_r", ModelPartBuilder.create().uv(0, 32)
                .cuboid(-0.7F, -0.6F, -0.2F, 1.4F, 1.2F, 0.4F),
                ModelTransform.pivot(-1.5F, -3.2F, -4.1F));
        root.addChild("wing_r", ModelPartBuilder.create().uv(40, 0)
                .cuboid(-0.4F, -10.0F, 0.0F, 0.8F, 11.0F, 7.0F),
                ModelTransform.of(-3.6F, 10.0F, 2.0F, -0.3F, -0.5F, -0.35F));
        root.addChild("paw_r", ModelPartBuilder.create().uv(72, 18)
                .cuboid(-1.3F, 0.0F, -3.0F, 2.6F, 6.0F, 3.0F),
                ModelTransform.pivot(-2.8F, 10.0F, -2.4F));
        p_head.addChild("horn_l", ModelPartBuilder.create().uv(118, 18)
                .cuboid(-0.7F, -4.0F, -0.7F, 1.4F, 4.0F, 1.4F),
                ModelTransform.of(2.2F, -4.6F, -0.5F, -0.4F, 0.0F, 0.5F));
        p_head.addChild("eye_l", ModelPartBuilder.create().uv(6, 32)
                .cuboid(-0.7F, -0.6F, -0.2F, 1.4F, 1.2F, 0.4F),
                ModelTransform.pivot(1.5F, -3.2F, -4.1F));
        root.addChild("wing_l", ModelPartBuilder.create().uv(56, 0)
                .cuboid(-0.4F, -10.0F, 0.0F, 0.8F, 11.0F, 7.0F),
                ModelTransform.of(3.6F, 10.0F, 2.0F, -0.3F, 0.5F, 0.35F));
        root.addChild("paw_l", ModelPartBuilder.create().uv(84, 18)
                .cuboid(-1.3F, 0.0F, -3.0F, 2.6F, 6.0F, 3.0F),
                ModelTransform.pivot(2.8F, 10.0F, -2.4F));
        return TexturedModelData.of(data, 128, 128);
    }
    public static TexturedModelData lamp() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("post", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-1.0F, -34.0F, -1.0F, 2.0F, 34.0F, 2.0F),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("foot", ModelPartBuilder.create().uv(48, 0)
                .cuboid(-2.5F, -4.0F, -2.5F, 5.0F, 4.0F, 5.0F),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("arm", ModelPartBuilder.create().uv(28, 0)
                .cuboid(-0.6F, -0.6F, -8.0F, 1.2F, 1.2F, 8.0F),
                ModelTransform.pivot(0.0F, -8.0F, 0.0F));
        ModelPartData p_lamp = root.addChild("lamp", ModelPartBuilder.create().uv(116, 0)
                .cuboid(-0.3F, 0.0F, -0.3F, 0.6F, 2.0F, 0.6F),
                ModelTransform.pivot(0.0F, -7.6F, -7.0F));
        p_lamp.addChild("cap", ModelPartBuilder.create().uv(68, 0)
                .cuboid(-3.0F, 2.0F, -3.0F, 6.0F, 1.4F, 6.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_lamp.addChild("glass", ModelPartBuilder.create().uv(8, 0)
                .cuboid(-2.2F, 3.4F, -2.2F, 4.4F, 5.4F, 4.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_lamp.addChild("base", ModelPartBuilder.create().uv(92, 0)
                .cuboid(-2.6F, 8.8F, -2.6F, 5.2F, 1.2F, 5.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 128, 128);
    }
    public static TexturedModelData stall() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 38)
                .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 8.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(32, 38)
                .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 8.0F));
        root.addChild("right_arm", ModelPartBuilder.create().uv(56, 38)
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
        p_head.addChild("nose", ModelPartBuilder.create().uv(166, 54)
                .cuboid(-0.8F, -3.8F, -4.9F, 1.6F, 2.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_sides", ModelPartBuilder.create().uv(202, 38)
                .cuboid(-4.5F, -8.4F, -3.8F, 9.0F, 3.0F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hood", ModelPartBuilder.create().uv(132, 0)
                .cuboid(-4.6F, -9.0F, -3.6F, 9.2F, 9.6F, 8.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("collar", ModelPartBuilder.create().uv(64, 54)
                .cuboid(-4.4F, -0.4F, -2.5F, 8.8F, 1.8F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("counter", ModelPartBuilder.create().uv(170, 0)
                .cuboid(-15.0F, 0.0F, -3.0F, 30.0F, 11.0F, 6.0F),
                ModelTransform.pivot(0.0F, 13.0F, -3.0F));
        root.addChild("pole_l", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 36.0F, 1.6F),
                ModelTransform.pivot(-16.0F, -12.0F, -6.0F));
        root.addChild("pole_r", ModelPartBuilder.create().uv(8, 0)
                .cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 36.0F, 1.6F),
                ModelTransform.pivot(16.0F, -12.0F, -6.0F));
        root.addChild("roof", ModelPartBuilder.create().uv(16, 0)
                .cuboid(-18.0F, -1.0F, -9.0F, 36.0F, 1.4F, 22.0F),
                ModelTransform.of(0.0F, -12.0F, 0.0F, 0.1F, 0.0F, 0.0F));
        root.addChild("trim", ModelPartBuilder.create().uv(92, 54)
                .cuboid(-18.0F, 0.0F, -0.4F, 36.0F, 3.0F, 0.8F),
                ModelTransform.pivot(0.0F, -12.4F, -9.0F));
        root.addChild("good0", ModelPartBuilder.create().uv(32, 54)
                .cuboid(0.0F, -4.0F, -2.0F, 3.6F, 4.0F, 3.6F),
                ModelTransform.pivot(-11.0F, 13.0F, -3.0F));
        root.addChild("good1", ModelPartBuilder.create().uv(238, 38)
                .cuboid(0.0F, -5.0F, -2.0F, 3.6F, 5.0F, 3.6F),
                ModelTransform.pivot(-5.0F, 13.0F, -3.0F));
        root.addChild("good2", ModelPartBuilder.create().uv(48, 54)
                .cuboid(0.0F, -4.0F, -2.0F, 3.6F, 4.0F, 3.6F),
                ModelTransform.pivot(1.0F, 13.0F, -3.0F));
        root.addChild("good3", ModelPartBuilder.create().uv(0, 54)
                .cuboid(0.0F, -5.0F, -2.0F, 3.6F, 5.0F, 3.6F),
                ModelTransform.pivot(7.0F, 13.0F, -3.0F));
        root.addChild("glow", ModelPartBuilder.create().uv(16, 54)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                ModelTransform.pivot(13.0F, -10.0F, -7.0F));
        root.addChild("tarp", ModelPartBuilder.create().uv(120, 38)
                .cuboid(-16.0F, 0.0F, -4.5F, 32.0F, 5.0F, 9.0F),
                ModelTransform.pivot(0.0F, 9.0F, -3.0F));
        return TexturedModelData.of(data, 256, 256);
    }
    public static TexturedModelData patrol() {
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
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(80, 0)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(96, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(112, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(1.9F, 12.0F, 0.0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(134, 29)
                .cuboid(-0.8F, -3.8F, -4.9F, 1.6F, 2.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_sides", ModelPartBuilder.create().uv(214, 0)
                .cuboid(-4.5F, -8.4F, -3.8F, 9.0F, 3.0F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("beard", ModelPartBuilder.create().uv(90, 29)
                .cuboid(-3.0F, -1.8F, -4.8F, 6.0F, 3.6F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("helmet", ModelPartBuilder.create().uv(178, 0)
                .cuboid(-4.5F, -9.4F, -4.5F, 9.0F, 4.0F, 9.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("cape", ModelPartBuilder.create().uv(128, 0)
                .cuboid(-4.5F, 0.0F, 2.2F, 9.0F, 14.0F, 0.7F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("breast", ModelPartBuilder.create().uv(148, 0)
                .cuboid(-4.4F, -0.2F, -2.7F, 8.8F, 9.0F, 5.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("pauldron_r", ModelPartBuilder.create().uv(0, 29)
                .cuboid(-3.8F, -3.0F, -2.8F, 5.2F, 3.6F, 5.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_left_arm.addChild("pauldron_l", ModelPartBuilder.create().uv(24, 29)
                .cuboid(-1.4F, -3.0F, -2.8F, 5.2F, 3.6F, 5.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("crest", ModelPartBuilder.create().uv(48, 29)
                .cuboid(-0.6F, -12.4F, -3.0F, 1.2F, 3.0F, 7.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("shaft", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-0.6F, -10.0F, -1.8F, 1.2F, 27.0F, 1.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("blade", ModelPartBuilder.create().uv(66, 29)
                .cuboid(-0.5F, -16.0F, -3.4F, 1.0F, 6.0F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_left_arm.addChild("handle", ModelPartBuilder.create().uv(126, 29)
                .cuboid(0.4F, 9.0F, -1.0F, 1.2F, 2.4F, 1.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_left_arm.addChild("lantern", ModelPartBuilder.create().uv(74, 29)
                .cuboid(-0.8F, 11.4F, -2.0F, 3.6F, 4.0F, 3.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_left_arm.addChild("lantern_top", ModelPartBuilder.create().uv(106, 29)
                .cuboid(-1.1F, 10.8F, -2.3F, 4.2F, 0.8F, 4.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }
    public static TexturedModelData rat() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-2.0F, -2.6F, -3.0F, 4.0F, 3.0F, 6.0F),
                ModelTransform.pivot(0.0F, 23.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(36, 0)
                .cuboid(-1.4F, -2.0F, -3.0F, 2.8F, 2.4F, 3.0F),
                ModelTransform.pivot(0.0F, 22.4F, -3.0F));
        p_head.addChild("ear_r", ModelPartBuilder.create().uv(48, 0)
                .cuboid(-0.8F, -1.4F, -0.2F, 1.6F, 1.6F, 0.4F),
                ModelTransform.pivot(-1.2F, -1.8F, -0.6F));
        p_head.addChild("ear_l", ModelPartBuilder.create().uv(54, 0)
                .cuboid(-0.8F, -1.4F, -0.2F, 1.6F, 1.6F, 0.4F),
                ModelTransform.pivot(1.2F, -1.8F, -0.6F));
        root.addChild("tail", ModelPartBuilder.create().uv(20, 0)
                .cuboid(-0.3F, -0.3F, 0.0F, 0.6F, 0.6F, 7.0F),
                ModelTransform.pivot(0.0F, 23.0F, 3.0F));
        root.addChild("leg_fr", ModelPartBuilder.create().uv(60, 0)
                .cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 1.2F, 1.0F),
                ModelTransform.pivot(-1.4F, 22.8F, -2.0F));
        root.addChild("leg_fl", ModelPartBuilder.create().uv(0, 9)
                .cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 1.2F, 1.0F),
                ModelTransform.pivot(1.4F, 22.8F, -2.0F));
        root.addChild("leg_br", ModelPartBuilder.create().uv(4, 9)
                .cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 1.2F, 1.0F),
                ModelTransform.pivot(-1.4F, 22.8F, 2.0F));
        root.addChild("leg_bl", ModelPartBuilder.create().uv(8, 9)
                .cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 1.2F, 1.0F),
                ModelTransform.pivot(1.4F, 22.8F, 2.0F));
        return TexturedModelData.of(data, 64, 64);
    }
}
