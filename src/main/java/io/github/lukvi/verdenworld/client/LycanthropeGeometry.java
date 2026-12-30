package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

/** Geometria gerada por tools/arte/licantropo.py; edite o script, não este arquivo. */
final class LycanthropeGeometry {
    private LycanthropeGeometry() { }

    static TexturedModelData data() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(68, 18)
                .cuboid(-4.0F, -7.0F, -2.5F, 8.0F, 9.0F, 5.0F),
                ModelTransform.of(0.0F, 8.0F, 2.0F, 0.42F, 0.0F, 0.0F));
        ModelPartData p_chest = p_body.addChild("chest", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-7.0F, -9.0F, -5.0F, 14.0F, 9.0F, 9.0F),
                ModelTransform.pivot(0.0F, -6.0F, 0.0F));
        p_chest.addChild("mane", ModelPartBuilder.create().uv(8, 34)
                .cuboid(-6.0F, -3.0F, -2.0F, 12.0F, 5.0F, 7.0F),
                ModelTransform.of(0.0F, -8.0F, 1.0F, 0.15F, 0.0F, 0.0F));
        p_chest.addChild("ridge", ModelPartBuilder.create().uv(0, 34)
                .cuboid(-1.0F, -2.0F, 0.0F, 2.0F, 11.0F, 2.0F),
                ModelTransform.of(0.0F, -7.0F, 4.0F, -0.12F, 0.0F, 0.0F));
        root.addChild("hips", ModelPartBuilder.create().uv(78, 34)
                .cuboid(-4.5F, -2.0F, -3.0F, 9.0F, 5.0F, 6.0F),
                ModelTransform.pivot(0.0F, 9.0F, 2.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(94, 18)
                .cuboid(-4.0F, -5.0F, -6.0F, 8.0F, 7.0F, 7.0F),
                ModelTransform.pivot(0.0F, -5.0F, -6.0F));
        p_head.addChild("brow", ModelPartBuilder.create().uv(58, 58)
                .cuboid(-4.5F, -5.2F, -6.8F, 9.0F, 2.0F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("snout", ModelPartBuilder.create().uv(88, 47)
                .cuboid(-2.5F, -1.5F, -11.0F, 5.0F, 3.0F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_jaw = p_head.addChild("jaw", ModelPartBuilder.create().uv(0, 58)
                .cuboid(-2.0F, 0.0F, -5.0F, 4.0F, 2.0F, 5.0F),
                ModelTransform.of(0.0F, 1.5F, -5.5F, 0.32F, 0.0F, 0.0F));
        p_head.addChild("fang_l", ModelPartBuilder.create().uv(106, 58)
                .cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                ModelTransform.pivot(-1.8F, 1.4F, -10.0F));
        p_head.addChild("fang_r", ModelPartBuilder.create().uv(110, 58)
                .cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                ModelTransform.pivot(1.8F, 1.4F, -10.0F));
        p_jaw.addChild("tooth_l", ModelPartBuilder.create().uv(114, 58)
                .cuboid(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F),
                ModelTransform.pivot(-1.3F, 0.0F, -4.3F));
        p_jaw.addChild("tooth_r", ModelPartBuilder.create().uv(118, 58)
                .cuboid(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F),
                ModelTransform.pivot(1.3F, 0.0F, -4.3F));
        p_head.addChild("ear_l", ModelPartBuilder.create().uv(18, 58)
                .cuboid(-1.5F, -5.0F, -1.0F, 3.0F, 5.0F, 2.0F),
                ModelTransform.of(-3.0F, -4.0F, -1.0F, -0.2F, 0.0F, -0.28F));
        p_head.addChild("ear_r", ModelPartBuilder.create().uv(28, 58)
                .cuboid(-1.5F, -5.0F, -1.0F, 3.0F, 5.0F, 2.0F),
                ModelTransform.of(3.0F, -4.0F, -1.0F, -0.2F, 0.0F, 0.28F));
        p_head.addChild("cheek_l", ModelPartBuilder.create().uv(38, 58)
                .cuboid(-2.0F, -1.0F, -1.0F, 2.0F, 4.0F, 3.0F),
                ModelTransform.of(-4.0F, 0.0F, -2.0F, 0.0F, 0.0F, 0.35F));
        p_head.addChild("cheek_r", ModelPartBuilder.create().uv(48, 58)
                .cuboid(0.0F, -1.0F, -1.0F, 2.0F, 4.0F, 3.0F),
                ModelTransform.of(4.0F, 0.0F, -2.0F, 0.0F, 0.0F, -0.35F));
        ModelPartData p_tail = root.addChild("tail", ModelPartBuilder.create().uv(0, 47)
                .cuboid(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 7.0F),
                ModelTransform.of(0.0F, 8.0F, 4.0F, -0.35F, 0.0F, 0.0F));
        p_tail.addChild("tail_tip", ModelPartBuilder.create().uv(22, 47)
                .cuboid(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 6.0F),
                ModelTransform.of(0.0F, 0.0F, 6.5F, -0.3F, 0.0F, 0.0F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(46, 0)
                .cuboid(-2.5F, -2.0F, -2.5F, 5.0F, 11.0F, 5.0F),
                ModelTransform.of(-9.0F, -1.0F, -2.0F, 0.0F, 0.0F, 0.1F));
        ModelPartData p_right_fore = p_right_arm.addChild("right_fore", ModelPartBuilder.create().uv(66, 0)
                .cuboid(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F),
                ModelTransform.of(-0.3F, 8.0F, 0.0F, -0.3F, 0.0F, 0.0F));
        p_right_arm.addChild("right_tuft", ModelPartBuilder.create().uv(108, 47)
                .cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 6.0F, 2.0F),
                ModelTransform.of(0.0F, 6.0F, 2.0F, 0.45F, 0.0F, 0.0F));
        p_right_fore.addChild("right_claw0", ModelPartBuilder.create().uv(82, 58)
                .cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                ModelTransform.of(-2.0F, 9.5F, -2.0F, -0.35F, 0.0F, 0.0F));
        p_right_fore.addChild("right_claw1", ModelPartBuilder.create().uv(86, 58)
                .cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                ModelTransform.of(0.0F, 9.5F, -2.0F, -0.35F, 0.0F, 0.0F));
        p_right_fore.addChild("right_claw2", ModelPartBuilder.create().uv(90, 58)
                .cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                ModelTransform.of(2.0F, 9.5F, -2.0F, -0.35F, 0.0F, 0.0F));
        ModelPartData p_right_leg = root.addChild("right_leg", ModelPartBuilder.create().uv(24, 18)
                .cuboid(-2.5F, -1.0F, -3.0F, 5.0F, 9.0F, 6.0F),
                ModelTransform.of(-3.8F, 10.0F, 2.0F, -0.5F, 0.0F, 0.04F));
        ModelPartData p_right_shin = p_right_leg.addChild("right_shin", ModelPartBuilder.create().uv(46, 34)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F),
                ModelTransform.of(0.0F, 7.0F, -0.5F, 1.1F, 0.0F, 0.0F));
        p_right_shin.addChild("right_foot", ModelPartBuilder.create().uv(40, 47)
                .cuboid(-2.5F, 0.0F, -5.0F, 5.0F, 2.0F, 7.0F),
                ModelTransform.of(0.0F, 7.0F, 0.0F, -0.6F, 0.0F, 0.0F));
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(90, 0)
                .cuboid(-2.5F, -2.0F, -2.5F, 5.0F, 11.0F, 5.0F),
                ModelTransform.of(9.0F, -1.0F, -2.0F, 0.0F, 0.0F, -0.1F));
        ModelPartData p_left_fore = p_left_arm.addChild("left_fore", ModelPartBuilder.create().uv(0, 18)
                .cuboid(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F),
                ModelTransform.of(0.3F, 8.0F, 0.0F, -0.3F, 0.0F, 0.0F));
        p_left_arm.addChild("left_tuft", ModelPartBuilder.create().uv(116, 47)
                .cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 6.0F, 2.0F),
                ModelTransform.of(0.0F, 6.0F, 2.0F, 0.45F, 0.0F, 0.0F));
        p_left_fore.addChild("left_claw0", ModelPartBuilder.create().uv(94, 58)
                .cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                ModelTransform.of(-2.0F, 9.5F, -2.0F, -0.35F, 0.0F, 0.0F));
        p_left_fore.addChild("left_claw1", ModelPartBuilder.create().uv(98, 58)
                .cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                ModelTransform.of(0.0F, 9.5F, -2.0F, -0.35F, 0.0F, 0.0F));
        p_left_fore.addChild("left_claw2", ModelPartBuilder.create().uv(102, 58)
                .cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                ModelTransform.of(2.0F, 9.5F, -2.0F, -0.35F, 0.0F, 0.0F));
        ModelPartData p_left_leg = root.addChild("left_leg", ModelPartBuilder.create().uv(46, 18)
                .cuboid(-2.5F, -1.0F, -3.0F, 5.0F, 9.0F, 6.0F),
                ModelTransform.of(3.8F, 10.0F, 2.0F, -0.5F, 0.0F, -0.04F));
        ModelPartData p_left_shin = p_left_leg.addChild("left_shin", ModelPartBuilder.create().uv(62, 34)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F),
                ModelTransform.of(0.0F, 7.0F, -0.5F, 1.1F, 0.0F, 0.0F));
        p_left_shin.addChild("left_foot", ModelPartBuilder.create().uv(64, 47)
                .cuboid(-2.5F, 0.0F, -5.0F, 5.0F, 2.0F, 7.0F),
                ModelTransform.of(0.0F, 7.0F, 0.0F, -0.6F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 128, 128);
    }
}
