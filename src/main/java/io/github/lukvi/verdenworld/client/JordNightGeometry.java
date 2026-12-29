package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/jord_noite.py. Não edite à mão. */
final class JordNightGeometry {
    public static TexturedModelData bell() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("pillar_r", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-2.0F, -34.0F, -2.0F, 4.0F, 34.0F, 4.0F),
                ModelTransform.pivot(-11.0F, 24.0F, 0.0F));
        root.addChild("pillar_l", ModelPartBuilder.create().uv(16, 0)
                .cuboid(-2.0F, -34.0F, -2.0F, 4.0F, 34.0F, 4.0F),
                ModelTransform.pivot(11.0F, 24.0F, 0.0F));
        root.addChild("beam", ModelPartBuilder.create().uv(0, 38)
                .cuboid(-14.0F, -3.0F, -2.0F, 28.0F, 3.0F, 4.0F),
                ModelTransform.pivot(0.0F, -10.0F, 0.0F));
        root.addChild("roof_r", ModelPartBuilder.create().uv(76, 0)
                .cuboid(-16.0F, 0.0F, -5.0F, 17.0F, 1.6F, 10.0F),
                ModelTransform.of(0.0F, -20.0F, 0.0F, 0.0F, 0.0F, -0.45F));
        root.addChild("roof_l", ModelPartBuilder.create().uv(130, 0)
                .cuboid(-1.0F, 0.0F, -5.0F, 17.0F, 1.6F, 10.0F),
                ModelTransform.of(0.0F, -20.0F, 0.0F, 0.0F, 0.0F, 0.45F));
        ModelPartData p_bell = root.addChild("bell", ModelPartBuilder.create().uv(64, 38)
                .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                ModelTransform.pivot(0.0F, -10.0F, 0.0F));
        p_bell.addChild("dome", ModelPartBuilder.create().uv(184, 0)
                .cuboid(-4.0F, 3.0F, -4.0F, 8.0F, 4.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_bell.addChild("skirt", ModelPartBuilder.create().uv(32, 0)
                .cuboid(-5.5F, 7.0F, -5.5F, 11.0F, 5.0F, 11.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_bell.addChild("clapper", ModelPartBuilder.create().uv(72, 38)
                .cuboid(-1.0F, 12.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }
    public static TexturedModelData musician() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(46, 0)
                .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(78, 0)
                .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("right_arm", ModelPartBuilder.create().uv(102, 0)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
        root.addChild("left_arm", ModelPartBuilder.create().uv(118, 0)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(134, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.of(-1.9F, 12.0F, 0.0F, -1.5F, 0.2F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(150, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.of(1.9F, 12.0F, 0.0F, -1.5F, -0.2F, 0.0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(132, 22)
                .cuboid(-0.8F, -3.8F, -4.9F, 1.6F, 2.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_sides", ModelPartBuilder.create().uv(0, 22)
                .cuboid(-4.5F, -8.4F, -3.8F, 9.0F, 3.0F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("beard", ModelPartBuilder.create().uv(104, 22)
                .cuboid(-3.0F, -1.8F, -4.8F, 6.0F, 3.6F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hat_brim", ModelPartBuilder.create().uv(166, 0)
                .cuboid(-6.5F, -7.8F, -6.5F, 13.0F, 1.0F, 13.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hat_crown", ModelPartBuilder.create().uv(218, 0)
                .cuboid(-4.3F, -11.0F, -4.3F, 8.6F, 3.4F, 8.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("collar", ModelPartBuilder.create().uv(56, 22)
                .cuboid(-4.4F, -0.4F, -2.5F, 8.8F, 1.8F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("crate", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-6.0F, 0.0F, -5.0F, 12.0F, 11.0F, 11.0F),
                ModelTransform.pivot(0.0F, 13.0F, 2.0F));
        ModelPartData p_lute = root.addChild("lute", ModelPartBuilder.create().uv(36, 22)
                .cuboid(-4.0F, -3.0F, -2.0F, 8.0F, 7.0F, 2.0F),
                ModelTransform.of(-1.0F, 8.0F, -4.6F, 0.0F, 0.0F, -0.25F));
        p_lute.addChild("lute_neck", ModelPartBuilder.create().uv(138, 22)
                .cuboid(4.0F, -1.4F, -1.4F, 9.0F, 1.6F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("bowl", ModelPartBuilder.create().uv(84, 22)
                .cuboid(-2.5F, 0.0F, -2.5F, 5.0F, 1.6F, 5.0F),
                ModelTransform.pivot(7.0F, 22.4F, -9.0F));
        root.addChild("coins", ModelPartBuilder.create().uv(120, 22)
                .cuboid(-1.5F, -0.6F, -1.5F, 3.0F, 1.0F, 3.0F),
                ModelTransform.pivot(7.0F, 22.6F, -9.0F));
        return TexturedModelData.of(data, 256, 256);
    }
    public static TexturedModelData cat() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-2.2F, -2.5F, -4.0F, 4.4F, 4.6F, 8.0F),
                ModelTransform.pivot(0.0F, 18.5F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(26, 0)
                .cuboid(-2.4F, -2.4F, -3.4F, 4.8F, 4.0F, 4.0F),
                ModelTransform.pivot(0.0F, 16.4F, -3.6F));
        p_head.addChild("ear_r", ModelPartBuilder.create().uv(42, 13)
                .cuboid(-0.8F, -1.8F, -0.4F, 1.6F, 1.8F, 0.8F),
                ModelTransform.pivot(-1.6F, -2.3F, -1.6F));
        p_head.addChild("ear_l", ModelPartBuilder.create().uv(48, 13)
                .cuboid(-0.8F, -1.8F, -0.4F, 1.6F, 1.8F, 0.8F),
                ModelTransform.pivot(1.6F, -2.3F, -1.6F));
        ModelPartData p_tail = root.addChild("tail", ModelPartBuilder.create().uv(44, 0)
                .cuboid(-0.6F, -0.6F, 0.0F, 1.2F, 1.2F, 6.0F),
                ModelTransform.of(0.0F, 17.4F, 3.8F, 0.5F, 0.0F, 0.0F));
        p_tail.addChild("tail_tip", ModelPartBuilder.create().uv(32, 13)
                .cuboid(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 4.0F),
                ModelTransform.of(0.0F, 0.0F, 5.8F, 0.5F, 0.0F, 0.0F));
        root.addChild("leg_fr", ModelPartBuilder.create().uv(0, 13)
                .cuboid(-0.7F, 0.0F, -0.7F, 1.4F, 4.0F, 1.4F),
                ModelTransform.pivot(-1.3F, 20.0F, -3.0F));
        root.addChild("leg_fl", ModelPartBuilder.create().uv(8, 13)
                .cuboid(-0.7F, 0.0F, -0.7F, 1.4F, 4.0F, 1.4F),
                ModelTransform.pivot(1.3F, 20.0F, -3.0F));
        root.addChild("leg_br", ModelPartBuilder.create().uv(16, 13)
                .cuboid(-0.7F, 0.0F, -0.7F, 1.4F, 4.0F, 1.4F),
                ModelTransform.pivot(-1.3F, 20.0F, 3.0F));
        root.addChild("leg_bl", ModelPartBuilder.create().uv(24, 13)
                .cuboid(-0.7F, 0.0F, -0.7F, 1.4F, 4.0F, 1.4F),
                ModelTransform.pivot(1.3F, 20.0F, 3.0F));
        return TexturedModelData.of(data, 64, 64);
    }
}
