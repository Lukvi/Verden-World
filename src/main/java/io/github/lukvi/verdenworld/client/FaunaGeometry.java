package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

/** Geometria gerada por tools/arte/criaturas.py; edite o script, não este arquivo. */
final class FaunaGeometry {
    private FaunaGeometry() { }

    public static TexturedModelData deerData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-4.0F, -4.0F, -7.0F, 8.0F, 8.0F, 14.0F),
                ModelTransform.pivot(0.0F, 11.0F, 0.0F));
        p_body.addChild("chest", ModelPartBuilder.create().uv(82, 0)
                .cuboid(-3.5F, -3.0F, -8.5F, 7.0F, 7.0F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("tail", ModelPartBuilder.create().uv(80, 22)
                .cuboid(-1.5F, -4.0F, 6.6F, 3.0F, 4.0F, 2.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(60, 0)
                .cuboid(-2.5F, -9.0F, -5.5F, 5.0F, 5.0F, 6.0F),
                ModelTransform.pivot(0.0F, 9.0F, -6.0F));
        p_head.addChild("neck", ModelPartBuilder.create().uv(44, 0)
                .cuboid(-2.0F, -6.0F, -2.0F, 4.0F, 9.0F, 4.0F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.35F, 0.0F, 0.0F));
        p_head.addChild("muzzle", ModelPartBuilder.create().uv(32, 22)
                .cuboid(-1.6F, -7.0F, -8.8F, 3.2F, 3.0F, 3.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("ear_r", ModelPartBuilder.create().uv(114, 22)
                .cuboid(-3.0F, -1.2F, -0.5F, 3.0F, 2.0F, 1.0F),
                ModelTransform.of(-2.2F, -8.5F, -0.5F, 0.0F, 0.2F, 0.45F));
        p_head.addChild("ear_l", ModelPartBuilder.create().uv(0, 31)
                .cuboid(0.0F, -1.2F, -0.5F, 3.0F, 2.0F, 1.0F),
                ModelTransform.of(2.2F, -8.5F, -0.5F, 0.0F, -0.2F, -0.45F));
        ModelPartData p_antler_r = p_head.addChild("antler_r", ModelPartBuilder.create().uv(24, 22)
                .cuboid(-0.5F, -7.0F, -0.5F, 1.0F, 7.0F, 1.0F),
                ModelTransform.of(-1.4F, -8.8F, -1.0F, -0.25F, 0.0F, -0.42F));
        p_antler_r.addChild("tine_r_a", ModelPartBuilder.create().uv(98, 22)
                .cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                ModelTransform.of(0.0F, -3.0F, 0.0F, 0.9F, 0.0F, 0.0F));
        p_antler_r.addChild("tine_r_b", ModelPartBuilder.create().uv(90, 22)
                .cuboid(-0.5F, -4.5F, -0.5F, 1.0F, 4.5F, 1.0F),
                ModelTransform.of(0.0F, -6.5F, 0.0F, 0.2F, 0.0F, -0.6F));
        p_antler_r.addChild("tine_r_c", ModelPartBuilder.create().uv(106, 22)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                ModelTransform.of(0.0F, -6.8F, 0.0F, 0.3F, 0.0F, 0.55F));
        ModelPartData p_antler_l = p_head.addChild("antler_l", ModelPartBuilder.create().uv(28, 22)
                .cuboid(-0.5F, -7.0F, -0.5F, 1.0F, 7.0F, 1.0F),
                ModelTransform.of(1.4F, -8.8F, -1.0F, -0.25F, 0.0F, 0.42F));
        p_antler_l.addChild("tine_l_a", ModelPartBuilder.create().uv(102, 22)
                .cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                ModelTransform.of(0.0F, -3.0F, 0.0F, 0.9F, 0.0F, 0.0F));
        p_antler_l.addChild("tine_l_b", ModelPartBuilder.create().uv(94, 22)
                .cuboid(-0.5F, -4.5F, -0.5F, 1.0F, 4.5F, 1.0F),
                ModelTransform.of(0.0F, -6.5F, 0.0F, 0.2F, 0.0F, 0.6F));
        p_antler_l.addChild("tine_l_c", ModelPartBuilder.create().uv(110, 22)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                ModelTransform.of(0.0F, -6.8F, 0.0F, 0.3F, 0.0F, -0.55F));
        ModelPartData p_right_front_leg = root.addChild("right_front_leg", ModelPartBuilder.create().uv(102, 0)
                .cuboid(-1.2F, -1.0F, -1.5F, 2.4F, 6.0F, 3.0F),
                ModelTransform.pivot(-2.6F, 15.0F, -5.0F));
        p_right_front_leg.addChild("right_front_leg_shin", ModelPartBuilder.create().uv(48, 22)
                .cuboid(-0.8F, 4.5F, -0.8F, 1.6F, 4.5F, 1.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_left_front_leg = root.addChild("left_front_leg", ModelPartBuilder.create().uv(114, 0)
                .cuboid(-1.2F, -1.0F, -1.5F, 2.4F, 6.0F, 3.0F),
                ModelTransform.pivot(2.6F, 15.0F, -5.0F));
        p_left_front_leg.addChild("left_front_leg_shin", ModelPartBuilder.create().uv(56, 22)
                .cuboid(-0.8F, 4.5F, -0.8F, 1.6F, 4.5F, 1.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_right_hind_leg = root.addChild("right_hind_leg", ModelPartBuilder.create().uv(0, 22)
                .cuboid(-1.2F, -1.0F, -1.5F, 2.4F, 6.0F, 3.0F),
                ModelTransform.pivot(-2.6F, 15.0F, 5.0F));
        p_right_hind_leg.addChild("right_hind_leg_shin", ModelPartBuilder.create().uv(64, 22)
                .cuboid(-0.8F, 4.5F, -0.8F, 1.6F, 4.5F, 1.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_left_hind_leg = root.addChild("left_hind_leg", ModelPartBuilder.create().uv(12, 22)
                .cuboid(-1.2F, -1.0F, -1.5F, 2.4F, 6.0F, 3.0F),
                ModelTransform.pivot(2.6F, 15.0F, 5.0F));
        p_left_hind_leg.addChild("left_hind_leg_shin", ModelPartBuilder.create().uv(72, 22)
                .cuboid(-0.8F, 4.5F, -0.8F, 1.6F, 4.5F, 1.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 128, 64);
    }

    public static TexturedModelData boarData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-5.0F, -5.0F, -6.0F, 10.0F, 10.0F, 13.0F),
                ModelTransform.pivot(0.0F, 14.0F, 0.0F));
        p_body.addChild("shoulders", ModelPartBuilder.create().uv(46, 0)
                .cuboid(-5.5F, -6.0F, -7.0F, 11.0F, 11.0F, 6.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("mane", ModelPartBuilder.create().uv(80, 0)
                .cuboid(-1.0F, -9.0F, -7.0F, 2.0F, 4.0F, 11.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("tail", ModelPartBuilder.create().uv(96, 23)
                .cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                ModelTransform.of(0.0F, -3.0F, 7.0F, 0.5F, 0.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 23)
                .cuboid(-4.0F, -3.5F, -6.0F, 8.0F, 8.0F, 6.0F),
                ModelTransform.of(0.0F, 14.5F, -7.0F, 0.12F, 0.0F, 0.0F));
        p_head.addChild("snout", ModelPartBuilder.create().uv(28, 23)
                .cuboid(-2.5F, 0.0F, -10.0F, 5.0F, 3.6F, 4.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("jaw", ModelPartBuilder.create().uv(100, 23)
                .cuboid(-2.2F, 3.4F, -8.6F, 4.4F, 1.4F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("ear_r", ModelPartBuilder.create().uv(118, 23)
                .cuboid(-1.5F, -3.0F, -0.5F, 3.0F, 3.0F, 1.0F),
                ModelTransform.of(-3.0F, -3.0F, -2.0F, -0.2F, 0.2F, -0.35F));
        p_head.addChild("ear_l", ModelPartBuilder.create().uv(0, 37)
                .cuboid(-1.5F, -3.0F, -0.5F, 3.0F, 3.0F, 1.0F),
                ModelTransform.of(3.0F, -3.0F, -2.0F, -0.2F, -0.2F, 0.35F));
        ModelPartData p_tusk_r = p_head.addChild("tusk_r", ModelPartBuilder.create().uv(8, 37)
                .cuboid(-0.5F, -2.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                ModelTransform.of(-2.9F, 2.6F, -8.4F, 0.0F, 0.0F, -0.45F));
        p_tusk_r.addChild("tusk_r_tip", ModelPartBuilder.create().uv(12, 37)
                .cuboid(-0.4F, -2.2F, -0.4F, 0.8F, 2.2F, 0.8F),
                ModelTransform.of(0.0F, -1.8F, 0.0F, 0.0F, 0.0F, 0.55F));
        ModelPartData p_tusk_l = p_head.addChild("tusk_l", ModelPartBuilder.create().uv(16, 37)
                .cuboid(-0.5F, -2.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                ModelTransform.of(2.9F, 2.6F, -8.4F, 0.0F, 0.0F, 0.45F));
        p_tusk_l.addChild("tusk_l_tip", ModelPartBuilder.create().uv(20, 37)
                .cuboid(-0.4F, -2.2F, -0.4F, 0.8F, 2.2F, 0.8F),
                ModelTransform.of(0.0F, -1.8F, 0.0F, 0.0F, 0.0F, -0.55F));
        root.addChild("right_front_leg", ModelPartBuilder.create().uv(48, 23)
                .cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                ModelTransform.pivot(-3.4F, 19.0F, -4.5F));
        root.addChild("left_front_leg", ModelPartBuilder.create().uv(60, 23)
                .cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                ModelTransform.pivot(3.4F, 19.0F, -4.5F));
        root.addChild("right_hind_leg", ModelPartBuilder.create().uv(72, 23)
                .cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                ModelTransform.pivot(-3.2F, 19.0F, 5.0F));
        root.addChild("left_hind_leg", ModelPartBuilder.create().uv(84, 23)
                .cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                ModelTransform.pivot(3.2F, 19.0F, 5.0F));
        return TexturedModelData.of(data, 128, 64);
    }

    public static TexturedModelData wolfData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-4.0F, -4.0F, -3.0F, 8.0F, 8.0F, 11.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        p_body.addChild("chest", ModelPartBuilder.create().uv(38, 0)
                .cuboid(-5.0F, -5.0F, -8.0F, 10.0F, 10.0F, 7.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("mane", ModelPartBuilder.create().uv(72, 0)
                .cuboid(-1.0F, -7.0F, -8.0F, 2.0F, 3.0F, 13.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("tail", ModelPartBuilder.create().uv(24, 19)
                .cuboid(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 10.0F),
                ModelTransform.of(0.0F, -2.0F, 8.0F, -0.5F, 0.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(50, 19)
                .cuboid(-3.5F, -4.0F, -5.0F, 7.0F, 7.0F, 6.0F),
                ModelTransform.pivot(0.0F, 10.0F, -8.0F));
        p_head.addChild("muzzle", ModelPartBuilder.create().uv(76, 19)
                .cuboid(-2.0F, -0.5F, -9.0F, 4.0F, 3.0F, 4.5F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("jaw", ModelPartBuilder.create().uv(94, 19)
                .cuboid(-1.6F, 2.6F, -8.0F, 3.2F, 1.2F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("fang_r", ModelPartBuilder.create().uv(0, 35)
                .cuboid(-1.7F, 2.0F, -8.8F, 0.7F, 1.8F, 0.7F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("fang_l", ModelPartBuilder.create().uv(4, 35)
                .cuboid(1.0F, 2.0F, -8.8F, 0.7F, 1.8F, 0.7F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("ear_r", ModelPartBuilder.create().uv(110, 19)
                .cuboid(-1.0F, -3.0F, -0.5F, 2.4F, 3.4F, 1.0F),
                ModelTransform.of(-2.4F, -3.6F, -1.0F, 0.0F, 0.0F, -0.2F));
        p_head.addChild("ear_l", ModelPartBuilder.create().uv(118, 19)
                .cuboid(-1.4F, -3.0F, -0.5F, 2.4F, 3.4F, 1.0F),
                ModelTransform.of(2.4F, -3.6F, -1.0F, 0.0F, 0.0F, 0.2F));
        root.addChild("right_front_leg", ModelPartBuilder.create().uv(102, 0)
                .cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 13.0F, 3.0F),
                ModelTransform.pivot(-3.6F, 12.0F, -6.0F));
        root.addChild("left_front_leg", ModelPartBuilder.create().uv(114, 0)
                .cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 13.0F, 3.0F),
                ModelTransform.pivot(3.6F, 12.0F, -6.0F));
        root.addChild("right_hind_leg", ModelPartBuilder.create().uv(0, 19)
                .cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 13.0F, 3.0F),
                ModelTransform.pivot(-2.8F, 12.0F, 6.0F));
        root.addChild("left_hind_leg", ModelPartBuilder.create().uv(12, 19)
                .cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 13.0F, 3.0F),
                ModelTransform.pivot(2.8F, 12.0F, 6.0F));
        return TexturedModelData.of(data, 128, 64);
    }
}
