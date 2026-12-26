package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

/** Geometria gerada por tools/arte/criaturas.py; edite o script, não este arquivo. */
final class MedievalModels {
    private MedievalModels() { }

    public static TexturedModelData bandit() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("hat", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(40, 0)
                .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(72, 0)
                .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(96, 0)
                .cuboid(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
        root.addChild("left_arm", ModelPartBuilder.create().uv(112, 0)
                .cuboid(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(0, 18)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(16, 18)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(1.9F, 12.0F, 0.0F));
        p_head.addChild("hood_top", ModelPartBuilder.create().uv(38, 18)
                .cuboid(-4.6F, -9.0F, -4.4F, 9.2F, 1.2F, 9.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hood_back", ModelPartBuilder.create().uv(78, 18)
                .cuboid(-4.6F, -8.0F, 3.8F, 9.2F, 9.0F, 1.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hood_right", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-4.9F, -8.0F, -4.4F, 1.0F, 8.5F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hood_left", ModelPartBuilder.create().uv(20, 0)
                .cuboid(3.9F, -8.0F, -4.4F, 1.0F, 8.5F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hood_brim", ModelPartBuilder.create().uv(68, 34)
                .cuboid(-4.0F, -8.2F, -4.6F, 8.0F, 1.4F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("pouch", ModelPartBuilder.create().uv(50, 34)
                .cuboid(-1.5F, 0.0F, -1.0F, 3.0F, 3.5F, 1.5F),
                ModelTransform.pivot(2.6F, 8.4F, -2.4F));
        p_body.addChild("strap", ModelPartBuilder.create().uv(32, 18)
                .cuboid(-0.8F, 0.0F, -0.3F, 1.6F, 13.0F, 0.6F),
                ModelTransform.of(3.0F, 0.4F, -2.2F, 0.0F, 0.0F, 0.55F));
        p_right_arm.addChild("pad", ModelPartBuilder.create().uv(30, 34)
                .cuboid(-3.5F, -2.8F, -2.5F, 5.0F, 3.0F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("scarf", ModelPartBuilder.create().uv(0, 34)
                .cuboid(-4.5F, -0.6F, -2.7F, 9.0F, 2.2F, 5.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("scarf_tail", ModelPartBuilder.create().uv(60, 34)
                .cuboid(-1.0F, 0.0F, -0.4F, 2.4F, 5.0F, 0.8F),
                ModelTransform.of(-2.0F, 1.0F, 2.6F, 0.15F, 0.0F, 0.1F));
        return TexturedModelData.of(data, 128, 128);
    }
    public static TexturedModelData archer() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("hat", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(40, 0)
                .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(72, 0)
                .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("right_arm", ModelPartBuilder.create().uv(96, 0)
                .cuboid(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(112, 0)
                .cuboid(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(0, 18)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(16, 18)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(1.9F, 12.0F, 0.0F));
        p_head.addChild("hood_top", ModelPartBuilder.create().uv(46, 18)
                .cuboid(-4.6F, -9.0F, -4.4F, 9.2F, 1.2F, 9.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hood_back", ModelPartBuilder.create().uv(0, 34)
                .cuboid(-4.6F, -8.0F, 3.8F, 9.2F, 9.0F, 1.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hood_right", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-4.9F, -8.0F, -4.4F, 1.0F, 8.5F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hood_left", ModelPartBuilder.create().uv(20, 0)
                .cuboid(3.9F, -8.0F, -4.4F, 1.0F, 8.5F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hood_brim", ModelPartBuilder.create().uv(68, 34)
                .cuboid(-4.0F, -8.2F, -4.6F, 8.0F, 1.4F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hood_peak", ModelPartBuilder.create().uv(44, 34)
                .cuboid(-2.0F, -1.5F, 0.0F, 4.0F, 3.0F, 4.0F),
                ModelTransform.of(0.0F, -7.5F, 4.0F, -0.6F, 0.0F, 0.0F));
        p_body.addChild("quiver", ModelPartBuilder.create().uv(32, 18)
                .cuboid(-2.0F, -5.0F, 0.0F, 4.0F, 10.0F, 3.0F),
                ModelTransform.of(1.0F, 5.0F, 2.0F, 0.0F, 0.0F, 0.5F));
        p_body.addChild("arrow_a", ModelPartBuilder.create().uv(64, 34)
                .cuboid(-1.4F, -9.0F, 0.6F, 1.0F, 4.5F, 1.0F),
                ModelTransform.of(1.0F, 5.0F, 2.0F, 0.0F, 0.0F, 0.5F));
        p_body.addChild("arrow_b", ModelPartBuilder.create().uv(60, 34)
                .cuboid(0.3F, -10.0F, 1.2F, 1.0F, 5.5F, 1.0F),
                ModelTransform.of(1.0F, 5.0F, 2.0F, 0.0F, 0.0F, 0.5F));
        p_left_arm.addChild("bracer", ModelPartBuilder.create().uv(24, 34)
                .cuboid(-1.4F, 3.6F, -2.4F, 4.8F, 4.2F, 4.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("cape", ModelPartBuilder.create().uv(86, 18)
                .cuboid(-4.5F, 0.0F, 0.0F, 9.0F, 11.0F, 0.6F),
                ModelTransform.of(0.0F, 0.2F, 2.2F, 0.12F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 128, 128);
    }
    public static TexturedModelData knight() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("hat", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(22, 0)
                .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(54, 0)
                .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(78, 0)
                .cuboid(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(94, 0)
                .cuboid(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        ModelPartData p_right_leg = root.addChild("right_leg", ModelPartBuilder.create().uv(110, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
        ModelPartData p_left_leg = root.addChild("left_leg", ModelPartBuilder.create().uv(0, 18)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(1.9F, 12.0F, 0.0F));
        p_head.addChild("crest", ModelPartBuilder.create().uv(32, 18)
                .cuboid(-0.7F, -10.5F, -3.0F, 1.4F, 2.5F, 7.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("plume", ModelPartBuilder.create().uv(98, 18)
                .cuboid(-1.0F, -3.0F, 0.0F, 2.0F, 3.0F, 6.0F),
                ModelTransform.of(0.0F, -9.5F, 2.0F, -0.45F, 0.0F, 0.0F));
        p_body.addChild("tabard", ModelPartBuilder.create().uv(16, 18)
                .cuboid(-3.5F, 0.0F, -0.4F, 7.0F, 15.0F, 0.8F),
                ModelTransform.pivot(0.0F, 0.6F, -2.3F));
        p_body.addChild("gorget", ModelPartBuilder.create().uv(0, 34)
                .cuboid(-4.5F, -0.8F, -2.8F, 9.0F, 2.4F, 5.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("sword_belt", ModelPartBuilder.create().uv(30, 34)
                .cuboid(-4.4F, 9.0F, -2.9F, 8.8F, 1.8F, 5.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("pauldron_r", ModelPartBuilder.create().uv(50, 18)
                .cuboid(-4.0F, -3.4F, -3.0F, 6.0F, 4.0F, 6.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_left_arm.addChild("pauldron_l", ModelPartBuilder.create().uv(74, 18)
                .cuboid(-2.0F, -3.4F, -3.0F, 6.0F, 4.0F, 6.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_leg.addChild("knee_r", ModelPartBuilder.create().uv(60, 34)
                .cuboid(-2.4F, 5.0F, -2.9F, 4.8F, 2.6F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_left_leg.addChild("knee_l", ModelPartBuilder.create().uv(74, 34)
                .cuboid(-2.4F, 5.0F, -2.9F, 4.8F, 2.6F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("cape", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-5.0F, 0.0F, 0.0F, 10.0F, 17.0F, 0.6F),
                ModelTransform.of(0.0F, 0.3F, 2.5F, 0.14F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 128, 128);
    }
    public static TexturedModelData troll() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-7.5F, -13.0F, -5.0F, 15.0F, 13.0F, 10.0F),
                ModelTransform.of(0.0F, 9.0F, 0.0F, 0.22F, 0.0F, 0.0F));
        p_body.addChild("hump", ModelPartBuilder.create().uv(34, 41)
                .cuboid(-6.0F, -15.0F, -1.0F, 12.0F, 5.0F, 7.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_hips = root.addChild("hips", ModelPartBuilder.create().uv(72, 41)
                .cuboid(-5.5F, 0.0F, -4.0F, 11.0F, 4.0F, 8.0F),
                ModelTransform.pivot(0.0F, 9.0F, 0.0F));
        p_hips.addChild("loin", ModelPartBuilder.create().uv(72, 58)
                .cuboid(-3.5F, 0.0F, -0.5F, 7.0F, 8.0F, 1.0F),
                ModelTransform.pivot(0.0F, 3.0F, -4.0F));
        p_hips.addChild("loin_back", ModelPartBuilder.create().uv(104, 58)
                .cuboid(-4.0F, 0.0F, -0.5F, 8.0F, 7.0F, 1.0F),
                ModelTransform.pivot(0.0F, 3.0F, 4.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 41)
                .cuboid(-4.5F, -6.0F, -8.0F, 9.0F, 9.0F, 8.0F),
                ModelTransform.pivot(0.0F, -3.0F, -5.0F));
        p_head.addChild("brow", ModelPartBuilder.create().uv(28, 70)
                .cuboid(-5.0F, -5.0F, -9.0F, 10.0F, 2.4F, 2.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(0, 70)
                .cuboid(-1.5F, -3.0F, -10.0F, 3.0F, 4.0F, 2.5F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("jaw", ModelPartBuilder.create().uv(36, 58)
                .cuboid(-5.0F, 1.6F, -9.0F, 10.0F, 3.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("tusk_r", ModelPartBuilder.create().uv(12, 70)
                .cuboid(-4.2F, -1.8F, -9.4F, 1.6F, 4.0F, 1.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("tusk_l", ModelPartBuilder.create().uv(20, 70)
                .cuboid(2.6F, -1.8F, -9.4F, 1.6F, 4.0F, 1.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("ear_r", ModelPartBuilder.create().uv(52, 70)
                .cuboid(-4.0F, -1.5F, -0.5F, 4.0F, 3.0F, 1.0F),
                ModelTransform.of(-4.4F, -2.0F, -3.0F, 0.0F, 0.3F, 0.35F));
        p_head.addChild("ear_l", ModelPartBuilder.create().uv(62, 70)
                .cuboid(0.0F, -1.5F, -0.5F, 4.0F, 3.0F, 1.0F),
                ModelTransform.of(4.4F, -2.0F, -3.0F, 0.0F, -0.3F, -0.35F));
        p_head.addChild("tuft", ModelPartBuilder.create().uv(88, 58)
                .cuboid(-1.0F, -3.0F, -4.0F, 2.0F, 3.0F, 6.0F),
                ModelTransform.pivot(0.0F, -5.5F, 0.0F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(50, 0)
                .cuboid(-6.0F, -2.0F, -3.0F, 6.0F, 12.0F, 6.0F),
                ModelTransform.pivot(-7.2F, -1.0F, -1.0F));
        p_right_arm.addChild("right_fore", ModelPartBuilder.create().uv(74, 0)
                .cuboid(-6.8F, 9.0F, -3.8F, 7.4F, 10.0F, 7.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("right_band", ModelPartBuilder.create().uv(0, 58)
                .cuboid(-7.2F, 11.0F, -4.2F, 8.2F, 2.5F, 8.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(0, 23)
                .cuboid(0.0F, -2.0F, -3.0F, 6.0F, 12.0F, 6.0F),
                ModelTransform.pivot(7.2F, -1.0F, -1.0F));
        p_left_arm.addChild("left_fore", ModelPartBuilder.create().uv(24, 23)
                .cuboid(-0.6F, 9.0F, -3.8F, 7.4F, 10.0F, 7.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(56, 23)
                .cuboid(-3.0F, 0.0F, -3.0F, 6.0F, 12.0F, 6.0F),
                ModelTransform.pivot(-4.0F, 12.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(80, 23)
                .cuboid(-3.0F, 0.0F, -3.0F, 6.0F, 12.0F, 6.0F),
                ModelTransform.pivot(4.0F, 12.0F, 0.0F));
        return TexturedModelData.of(data, 128, 128);
    }
    public static TexturedModelData chief() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("hat", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(32, 0)
                .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(56, 0)
                .cuboid(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(72, 0)
                .cuboid(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(88, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(104, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(1.9F, 12.0F, 0.0F));
        p_body.addChild("mantle", ModelPartBuilder.create().uv(22, 16)
                .cuboid(-6.5F, -2.0F, -3.5F, 13.0F, 4.0F, 7.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("beard", ModelPartBuilder.create().uv(66, 32)
                .cuboid(-3.0F, -1.8F, -4.8F, 6.0F, 4.2F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("band", ModelPartBuilder.create().uv(62, 16)
                .cuboid(-4.4F, -7.2F, -4.4F, 8.8F, 1.8F, 8.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("chest_plate", ModelPartBuilder.create().uv(20, 32)
                .cuboid(-3.5F, 1.0F, -2.7F, 7.0F, 7.0F, 0.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("belt", ModelPartBuilder.create().uv(36, 32)
                .cuboid(-4.4F, 9.0F, -2.9F, 8.8F, 2.0F, 5.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("pauldron_r", ModelPartBuilder.create().uv(98, 16)
                .cuboid(-4.0F, -3.2F, -3.0F, 6.0F, 3.6F, 6.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("spike_r", ModelPartBuilder.create().uv(82, 32)
                .cuboid(-2.2F, -5.6F, -0.7F, 1.4F, 2.6F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_left_arm.addChild("bracer_l", ModelPartBuilder.create().uv(0, 32)
                .cuboid(-1.4F, 4.0F, -2.4F, 4.8F, 4.0F, 4.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("cape", ModelPartBuilder.create().uv(0, 16)
                .cuboid(-5.0F, 0.0F, 0.0F, 10.0F, 15.0F, 0.6F),
                ModelTransform.of(0.0F, 0.3F, 3.2F, 0.16F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 128, 128);
    }
    public static TexturedModelData golem() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-8.0F, -14.0F, -5.0F, 16.0F, 13.0F, 10.0F),
                ModelTransform.of(0.0F, 9.0F, 0.0F, 0.12F, 0.0F, 0.0F));
        p_body.addChild("crag_r", ModelPartBuilder.create().uv(62, 42)
                .cuboid(-9.0F, -17.0F, -2.0F, 6.0F, 5.0F, 7.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("crag_l", ModelPartBuilder.create().uv(88, 42)
                .cuboid(3.0F, -16.0F, -1.0F, 5.0F, 4.0F, 6.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("waist", ModelPartBuilder.create().uv(30, 42)
                .cuboid(-4.5F, -2.0F, -3.5F, 9.0F, 6.0F, 7.0F),
                ModelTransform.pivot(0.0F, 9.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 42)
                .cuboid(-4.0F, -6.0F, -5.0F, 8.0F, 7.0F, 7.0F),
                ModelTransform.pivot(0.0F, -4.0F, -4.0F));
        p_head.addChild("brow", ModelPartBuilder.create().uv(0, 56)
                .cuboid(-4.5F, -5.6F, -6.0F, 9.0F, 2.0F, 2.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(56, 23)
                .cuboid(-6.0F, -3.0F, -3.0F, 6.0F, 9.0F, 6.0F),
                ModelTransform.pivot(-9.0F, -1.0F, 0.0F));
        p_right_arm.addChild("right_fore", ModelPartBuilder.create().uv(52, 0)
                .cuboid(-7.5F, 6.0F, -4.0F, 8.0F, 12.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(80, 23)
                .cuboid(0.0F, -3.0F, -3.0F, 6.0F, 9.0F, 6.0F),
                ModelTransform.pivot(9.0F, -1.0F, 0.0F));
        p_left_arm.addChild("left_fore", ModelPartBuilder.create().uv(84, 0)
                .cuboid(-0.5F, 6.0F, -4.0F, 8.0F, 12.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(0, 23)
                .cuboid(-3.5F, 0.0F, -3.5F, 7.0F, 12.0F, 7.0F),
                ModelTransform.pivot(-4.5F, 12.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(28, 23)
                .cuboid(-3.5F, 0.0F, -3.5F, 7.0F, 12.0F, 7.0F),
                ModelTransform.pivot(4.5F, 12.0F, 0.0F));
        return TexturedModelData.of(data, 128, 128);
    }
    public static TexturedModelData mercenary() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("hat", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(32, 0)
                .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("right_arm", ModelPartBuilder.create().uv(56, 0)
                .cuboid(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(72, 0)
                .cuboid(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(88, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(104, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(1.9F, 12.0F, 0.0F));
        p_body.addChild("tabard", ModelPartBuilder.create().uv(0, 16)
                .cuboid(-3.5F, 0.0F, -0.4F, 7.0F, 13.0F, 0.8F),
                ModelTransform.pivot(0.0F, 0.4F, -2.3F));
        p_body.addChild("belt", ModelPartBuilder.create().uv(84, 16)
                .cuboid(-4.4F, 9.0F, -2.9F, 8.8F, 1.8F, 5.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_left_arm.addChild("pauldron_l", ModelPartBuilder.create().uv(60, 16)
                .cuboid(-2.0F, -3.0F, -3.0F, 6.0F, 3.6F, 6.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("helm", ModelPartBuilder.create().uv(16, 16)
                .cuboid(-4.4F, -9.0F, -4.4F, 8.8F, 3.4F, 8.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("scabbard", ModelPartBuilder.create().uv(52, 16)
                .cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 10.0F, 1.6F),
                ModelTransform.of(4.8F, 9.0F, 0.0F, 0.4F, 0.0F, -0.15F));
        return TexturedModelData.of(data, 128, 128);
    }
    public static TexturedModelData mercenaryArcher() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("hat", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(32, 0)
                .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("right_arm", ModelPartBuilder.create().uv(56, 0)
                .cuboid(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(72, 0)
                .cuboid(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(88, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(104, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(1.9F, 12.0F, 0.0F));
        p_head.addChild("headband", ModelPartBuilder.create().uv(14, 16)
                .cuboid(-4.4F, -7.0F, -4.4F, 8.8F, 1.6F, 8.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("tail", ModelPartBuilder.create().uv(100, 16)
                .cuboid(-1.2F, 0.0F, 0.0F, 2.4F, 6.0F, 1.6F),
                ModelTransform.of(0.0F, -5.0F, 4.0F, 0.25F, 0.0F, 0.0F));
        p_body.addChild("quiver", ModelPartBuilder.create().uv(0, 16)
                .cuboid(-2.0F, -5.0F, 0.0F, 4.0F, 10.0F, 3.0F),
                ModelTransform.of(-1.0F, 5.0F, 2.0F, 0.0F, 0.0F, -0.5F));
        p_body.addChild("arrows", ModelPartBuilder.create().uv(30, 29)
                .cuboid(-1.4F, -9.0F, 0.6F, 3.0F, 4.5F, 1.4F),
                ModelTransform.of(-1.0F, 5.0F, 2.0F, 0.0F, 0.0F, -0.5F));
        p_body.addChild("scarf", ModelPartBuilder.create().uv(70, 16)
                .cuboid(-4.5F, -0.6F, -2.7F, 9.0F, 2.2F, 5.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("belt", ModelPartBuilder.create().uv(0, 29)
                .cuboid(-4.4F, 9.0F, -2.9F, 8.8F, 1.8F, 5.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_left_arm.addChild("bracer", ModelPartBuilder.create().uv(50, 16)
                .cuboid(-1.4F, 3.6F, -2.4F, 4.8F, 4.2F, 4.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 128, 128);
    }
}
