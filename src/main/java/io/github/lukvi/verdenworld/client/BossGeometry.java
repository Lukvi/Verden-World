package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/maariz_chefe.py. Não edite à mão. */
final class BossGeometry {
    public static TexturedModelData oon() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(70, 0)
                .cuboid(-5.0F, -10.0F, -5.0F, 10.0F, 10.0F, 10.0F),
                ModelTransform.pivot(0.0F, -16.0F, 0.0F));
        p_head.addChild("crown_low", ModelPartBuilder.create().uv(320, 0)
                .cuboid(-5.75F, -3.25F, -5.75F, 11.5F, 3.25F, 11.5F),
                ModelTransform.pivot(0.0F, -10.0F, 0.0F));
        p_head.addChild("crown_tip", ModelPartBuilder.create().uv(194, 24)
                .cuboid(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 1.0F),
                ModelTransform.of(0.0F, -12.0F, -1.25F, 0.0F, 0.0F, 0.785F));
        p_head.addChild("hair_back", ModelPartBuilder.create().uv(38, 0)
                .cuboid(-6.25F, -7.5F, 3.75F, 12.5F, 20.0F, 2.5F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-5.625F, 0.0F, -3.125F, 11.25F, 16.25F, 6.25F),
                ModelTransform.pivot(0.0F, -16.0F, 0.0F));
        p_body.addChild("belt", ModelPartBuilder.create().uv(152, 24)
                .cuboid(-6.25F, 14.25F, -3.75F, 12.5F, 3.0F, 7.5F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("buckle", ModelPartBuilder.create().uv(244, 24)
                .cuboid(-2.5F, 15.0F, -4.5F, 5.0F, 4.5F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("cloth", ModelPartBuilder.create().uv(110, 0)
                .cuboid(-3.75F, 0.0F, -0.5F, 7.5F, 17.5F, 1.0F),
                ModelTransform.of(0.0F, 17.0F, -4.0F, -0.12F, 0.0F, 0.0F));
        p_body.addChild("soul0", ModelPartBuilder.create().uv(256, 24)
                .cuboid(-1.125F, -1.125F, -1.125F, 2.25F, 2.25F, 2.25F),
                ModelTransform.pivot(-4.0F, 1.75F, -3.5F));
        p_body.addChild("soul1", ModelPartBuilder.create().uv(268, 24)
                .cuboid(-1.125F, -1.125F, -1.125F, 2.25F, 2.25F, 2.25F),
                ModelTransform.pivot(0.0F, 1.75F, -3.5F));
        p_body.addChild("soul2", ModelPartBuilder.create().uv(280, 24)
                .cuboid(-1.125F, -1.125F, -1.125F, 2.25F, 2.25F, 2.25F),
                ModelTransform.pivot(4.0F, 1.75F, -3.5F));
        p_body.addChild("soul3", ModelPartBuilder.create().uv(292, 24)
                .cuboid(-1.125F, -1.125F, -1.125F, 2.25F, 2.25F, 2.25F),
                ModelTransform.pivot(-4.0F, 6.75F, -3.5F));
        p_body.addChild("soul4", ModelPartBuilder.create().uv(304, 24)
                .cuboid(-1.125F, -1.125F, -1.125F, 2.25F, 2.25F, 2.25F),
                ModelTransform.pivot(0.0F, 6.75F, -3.5F));
        p_body.addChild("soul5", ModelPartBuilder.create().uv(316, 24)
                .cuboid(-1.125F, -1.125F, -1.125F, 2.25F, 2.25F, 2.25F),
                ModelTransform.pivot(4.0F, 6.75F, -3.5F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(128, 0)
                .cuboid(-1.875F, -1.875F, -1.875F, 3.75F, 15.0F, 3.75F),
                ModelTransform.of(-7.5F, -13.5F, 0.0F, 0.0F, 0.0F, 1.35F));
        p_right_arm.addChild("right_hand", ModelPartBuilder.create().uv(212, 24)
                .cuboid(-2.25F, 0.0F, -1.5F, 4.5F, 5.0F, 3.0F),
                ModelTransform.pivot(0.0F, 13.0F, 0.0F));
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(144, 0)
                .cuboid(-1.875F, -1.875F, -1.875F, 3.75F, 15.0F, 3.75F),
                ModelTransform.of(7.5F, -13.5F, 0.0F, 0.0F, 0.0F, -1.35F));
        p_left_arm.addChild("left_hand", ModelPartBuilder.create().uv(228, 24)
                .cuboid(-2.25F, 0.0F, -1.5F, 4.5F, 5.0F, 3.0F),
                ModelTransform.pivot(0.0F, 13.0F, 0.0F));
        ModelPartData p_lock0 = root.addChild("lock0", ModelPartBuilder.create().uv(488, 0)
                .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 12.5F, 2.0F),
                ModelTransform.of(-5.5F, -23.5F, -2.5F, 0.0F, 0.0F, 0.5F));
        p_lock0.addChild("end0", ModelPartBuilder.create().uv(104, 24)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 10.0F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.0F, 0.0F, -0.8F));
        ModelPartData p_lock1 = root.addChild("lock1", ModelPartBuilder.create().uv(496, 0)
                .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 12.5F, 2.0F),
                ModelTransform.of(5.5F, -23.5F, -2.5F, 0.0F, 0.0F, -0.5F));
        p_lock1.addChild("end1", ModelPartBuilder.create().uv(112, 24)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 10.0F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.0F, 0.0F, 0.8F));
        ModelPartData p_lock2 = root.addChild("lock2", ModelPartBuilder.create().uv(504, 0)
                .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 12.5F, 2.0F),
                ModelTransform.of(-6.25F, -23.5F, 2.0F, 0.0F, 0.0F, 0.9F));
        p_lock2.addChild("end2", ModelPartBuilder.create().uv(120, 24)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 10.0F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.0F, 0.0F, -1.44F));
        ModelPartData p_lock3 = root.addChild("lock3", ModelPartBuilder.create().uv(0, 24)
                .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 12.5F, 2.0F),
                ModelTransform.of(6.25F, -23.5F, 2.0F, 0.0F, 0.0F, -0.9F));
        p_lock3.addChild("end3", ModelPartBuilder.create().uv(128, 24)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 10.0F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.0F, 0.0F, 1.44F));
        ModelPartData p_lock4 = root.addChild("lock4", ModelPartBuilder.create().uv(8, 24)
                .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 12.5F, 2.0F),
                ModelTransform.of(-3.75F, -23.5F, 5.0F, 0.0F, 0.0F, 0.3F));
        p_lock4.addChild("end4", ModelPartBuilder.create().uv(136, 24)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 10.0F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.0F, 0.0F, -0.48F));
        ModelPartData p_lock5 = root.addChild("lock5", ModelPartBuilder.create().uv(16, 24)
                .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 12.5F, 2.0F),
                ModelTransform.of(3.75F, -23.5F, 5.0F, 0.0F, 0.0F, -0.3F));
        p_lock5.addChild("end5", ModelPartBuilder.create().uv(144, 24)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 10.0F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.0F, 0.0F, 0.48F));
        ModelPartData p_t0 = root.addChild("t0", ModelPartBuilder.create().uv(160, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(0.0F, -0.375F, 2.75F, 0.35F, 0.0F, -0.0F));
        ModelPartData p_t0a = p_t0.addChild("t0a", ModelPartBuilder.create().uv(368, 0)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.25F, 0.0F, 0.0F));
        p_t0a.addChild("t0b", ModelPartBuilder.create().uv(24, 24)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.5F, 0.0F, -0.0F));
        ModelPartData p_t1 = root.addChild("t1", ModelPartBuilder.create().uv(176, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(2.498F, -0.375F, 3.438F, 0.2832F, 0.0F, -0.2057F));
        ModelPartData p_t1a = p_t1.addChild("t1a", ModelPartBuilder.create().uv(380, 0)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.2023F, 0.0F, 0.1469F));
        p_t1a.addChild("t1b", ModelPartBuilder.create().uv(32, 24)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.4045F, 0.0F, -0.2939F));
        ModelPartData p_t2 = root.addChild("t2", ModelPartBuilder.create().uv(192, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(2.615F, -0.375F, 0.8498F, 0.1082F, 0.0F, -0.3329F));
        ModelPartData p_t2a = p_t2.addChild("t2a", ModelPartBuilder.create().uv(392, 0)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.07725F, 0.0F, 0.2378F));
        p_t2a.addChild("t2b", ModelPartBuilder.create().uv(40, 24)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.1545F, 0.0F, -0.4755F));
        ModelPartData p_t3 = root.addChild("t3", ModelPartBuilder.create().uv(208, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(4.042F, -0.375F, -1.313F, -0.1082F, 0.0F, -0.3329F));
        ModelPartData p_t3a = p_t3.addChild("t3a", ModelPartBuilder.create().uv(404, 0)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.07725F, 0.0F, 0.2378F));
        p_t3a.addChild("t3b", ModelPartBuilder.create().uv(48, 24)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.1545F, 0.0F, -0.4755F));
        ModelPartData p_t4 = root.addChild("t4", ModelPartBuilder.create().uv(224, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(1.616F, -0.375F, -2.225F, -0.2832F, 0.0F, -0.2057F));
        ModelPartData p_t4a = p_t4.addChild("t4a", ModelPartBuilder.create().uv(416, 0)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.2023F, 0.0F, 0.1469F));
        p_t4a.addChild("t4b", ModelPartBuilder.create().uv(56, 24)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.4045F, 0.0F, -0.2939F));
        ModelPartData p_t5 = root.addChild("t5", ModelPartBuilder.create().uv(240, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(5.205e-16F, -0.375F, -4.25F, -0.35F, 0.0F, -4.286e-17F));
        ModelPartData p_t5a = p_t5.addChild("t5a", ModelPartBuilder.create().uv(428, 0)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.25F, 0.0F, 3.062e-17F));
        p_t5a.addChild("t5b", ModelPartBuilder.create().uv(64, 24)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.5F, 0.0F, -6.123e-17F));
        ModelPartData p_t6 = root.addChild("t6", ModelPartBuilder.create().uv(256, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(-1.616F, -0.375F, -2.225F, -0.2832F, 0.0F, 0.2057F));
        ModelPartData p_t6a = p_t6.addChild("t6a", ModelPartBuilder.create().uv(440, 0)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.2023F, 0.0F, -0.1469F));
        p_t6a.addChild("t6b", ModelPartBuilder.create().uv(72, 24)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.4045F, 0.0F, 0.2939F));
        ModelPartData p_t7 = root.addChild("t7", ModelPartBuilder.create().uv(272, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(-4.042F, -0.375F, -1.313F, -0.1082F, 0.0F, 0.3329F));
        ModelPartData p_t7a = p_t7.addChild("t7a", ModelPartBuilder.create().uv(452, 0)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.07725F, 0.0F, -0.2378F));
        p_t7a.addChild("t7b", ModelPartBuilder.create().uv(80, 24)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.1545F, 0.0F, 0.4755F));
        ModelPartData p_t8 = root.addChild("t8", ModelPartBuilder.create().uv(288, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(-2.615F, -0.375F, 0.8498F, 0.1082F, 0.0F, 0.3329F));
        ModelPartData p_t8a = p_t8.addChild("t8a", ModelPartBuilder.create().uv(464, 0)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.07725F, 0.0F, -0.2378F));
        p_t8a.addChild("t8b", ModelPartBuilder.create().uv(88, 24)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.1545F, 0.0F, 0.4755F));
        ModelPartData p_t9 = root.addChild("t9", ModelPartBuilder.create().uv(304, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(-2.498F, -0.375F, 3.438F, 0.2832F, 0.0F, 0.2057F));
        ModelPartData p_t9a = p_t9.addChild("t9a", ModelPartBuilder.create().uv(476, 0)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.2023F, 0.0F, -0.1469F));
        p_t9a.addChild("t9b", ModelPartBuilder.create().uv(96, 24)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.4045F, 0.0F, 0.2939F));
        return TexturedModelData.of(data, 512, 512);
    }
    public static TexturedModelData maroon() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(64, 0)
                .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(96, 0)
                .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("right_arm", ModelPartBuilder.create().uv(120, 0)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
        root.addChild("left_arm", ModelPartBuilder.create().uv(136, 0)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(152, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(168, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(1.9F, 12.0F, 0.0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(390, 0)
                .cuboid(-0.8F, -3.8F, -4.9F, 1.6F, 2.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_long", ModelPartBuilder.create().uv(248, 0)
                .cuboid(-4.4F, -7.0F, 3.2F, 8.8F, 11.0F, 1.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_sides", ModelPartBuilder.create().uv(270, 0)
                .cuboid(-4.5F, -8.4F, -3.8F, 9.0F, 3.0F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("coat_back", ModelPartBuilder.create().uv(306, 0)
                .cuboid(-4.6F, 11.0F, 1.4F, 9.2F, 10.0F, 1.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("coat_r", ModelPartBuilder.create().uv(330, 0)
                .cuboid(-4.6F, 11.0F, -2.6F, 3.0F, 9.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("coat_l", ModelPartBuilder.create().uv(338, 0)
                .cuboid(1.6F, 11.0F, -2.6F, 3.0F, 9.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("lapel_r", ModelPartBuilder.create().uv(346, 0)
                .cuboid(-4.5F, -0.2F, -2.8F, 2.4F, 9.0F, 0.7F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("lapel_l", ModelPartBuilder.create().uv(354, 0)
                .cuboid(2.1F, -0.2F, -2.8F, 2.4F, 9.0F, 0.7F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("collar_r", ModelPartBuilder.create().uv(362, 0)
                .cuboid(-0.8F, -3.6F, -2.6F, 1.4F, 4.0F, 4.6F),
                ModelTransform.of(-3.8F, 0.4F, 0.0F, 0.0F, 0.0F, -0.25F));
        p_body.addChild("collar_l", ModelPartBuilder.create().uv(376, 0)
                .cuboid(-0.6F, -3.6F, -2.6F, 1.4F, 4.0F, 4.6F),
                ModelTransform.of(3.8F, 0.4F, 0.0F, 0.0F, 0.0F, 0.25F));
        ModelPartData p_leg0 = root.addChild("leg0", ModelPartBuilder.create().uv(184, 0)
                .cuboid(-0.9F, -12.0F, -0.9F, 1.8F, 12.0F, 1.8F),
                ModelTransform.of(-2.4F, 5.0F, 2.4F, -0.216F, 0.0F, -1.0F));
        p_leg0.addChild("low0", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-0.7F, 0.0F, -0.7F, 1.4F, 22.0F, 1.4F),
                ModelTransform.of(0.0F, -11.6F, 0.0F, 0.0F, 0.0F, 1.4F));
        ModelPartData p_leg1 = root.addChild("leg1", ModelPartBuilder.create().uv(192, 0)
                .cuboid(-0.9F, -12.0F, -0.9F, 1.8F, 12.0F, 1.8F),
                ModelTransform.of(-2.4F, 5.0F, 2.4F, -0.072F, 0.0F, -1.13F));
        p_leg1.addChild("low1", ModelPartBuilder.create().uv(8, 0)
                .cuboid(-0.7F, 0.0F, -0.7F, 1.4F, 22.0F, 1.4F),
                ModelTransform.of(0.0F, -11.6F, 0.0F, 0.0F, 0.0F, 1.53F));
        ModelPartData p_leg2 = root.addChild("leg2", ModelPartBuilder.create().uv(200, 0)
                .cuboid(-0.9F, -12.0F, -0.9F, 1.8F, 12.0F, 1.8F),
                ModelTransform.of(-2.4F, 5.0F, 2.4F, 0.072F, 0.0F, -1.26F));
        p_leg2.addChild("low2", ModelPartBuilder.create().uv(16, 0)
                .cuboid(-0.7F, 0.0F, -0.7F, 1.4F, 22.0F, 1.4F),
                ModelTransform.of(0.0F, -11.6F, 0.0F, 0.0F, 0.0F, 1.66F));
        ModelPartData p_leg3 = root.addChild("leg3", ModelPartBuilder.create().uv(208, 0)
                .cuboid(-0.9F, -12.0F, -0.9F, 1.8F, 12.0F, 1.8F),
                ModelTransform.of(-2.4F, 5.0F, 2.4F, 0.216F, 0.0F, -1.39F));
        p_leg3.addChild("low3", ModelPartBuilder.create().uv(24, 0)
                .cuboid(-0.7F, 0.0F, -0.7F, 1.4F, 22.0F, 1.4F),
                ModelTransform.of(0.0F, -11.6F, 0.0F, 0.0F, 0.0F, 1.79F));
        ModelPartData p_leg4 = root.addChild("leg4", ModelPartBuilder.create().uv(216, 0)
                .cuboid(-0.9F, -12.0F, -0.9F, 1.8F, 12.0F, 1.8F),
                ModelTransform.of(2.4F, 5.0F, 2.4F, -0.216F, 0.0F, 1.0F));
        p_leg4.addChild("low4", ModelPartBuilder.create().uv(32, 0)
                .cuboid(-0.7F, 0.0F, -0.7F, 1.4F, 22.0F, 1.4F),
                ModelTransform.of(0.0F, -11.6F, 0.0F, 0.0F, 0.0F, -1.4F));
        ModelPartData p_leg5 = root.addChild("leg5", ModelPartBuilder.create().uv(224, 0)
                .cuboid(-0.9F, -12.0F, -0.9F, 1.8F, 12.0F, 1.8F),
                ModelTransform.of(2.4F, 5.0F, 2.4F, -0.072F, 0.0F, 1.13F));
        p_leg5.addChild("low5", ModelPartBuilder.create().uv(40, 0)
                .cuboid(-0.7F, 0.0F, -0.7F, 1.4F, 22.0F, 1.4F),
                ModelTransform.of(0.0F, -11.6F, 0.0F, 0.0F, 0.0F, -1.53F));
        ModelPartData p_leg6 = root.addChild("leg6", ModelPartBuilder.create().uv(232, 0)
                .cuboid(-0.9F, -12.0F, -0.9F, 1.8F, 12.0F, 1.8F),
                ModelTransform.of(2.4F, 5.0F, 2.4F, 0.072F, 0.0F, 1.26F));
        p_leg6.addChild("low6", ModelPartBuilder.create().uv(48, 0)
                .cuboid(-0.7F, 0.0F, -0.7F, 1.4F, 22.0F, 1.4F),
                ModelTransform.of(0.0F, -11.6F, 0.0F, 0.0F, 0.0F, -1.66F));
        ModelPartData p_leg7 = root.addChild("leg7", ModelPartBuilder.create().uv(240, 0)
                .cuboid(-0.9F, -12.0F, -0.9F, 1.8F, 12.0F, 1.8F),
                ModelTransform.of(2.4F, 5.0F, 2.4F, 0.216F, 0.0F, 1.39F));
        p_leg7.addChild("low7", ModelPartBuilder.create().uv(56, 0)
                .cuboid(-0.7F, 0.0F, -0.7F, 1.4F, 22.0F, 1.4F),
                ModelTransform.of(0.0F, -11.6F, 0.0F, 0.0F, 0.0F, -1.79F));
        return TexturedModelData.of(data, 512, 512);
    }
    public static TexturedModelData fused() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(122, 0)
                .cuboid(-5.0F, -10.0F, -5.0F, 10.0F, 10.0F, 10.0F),
                ModelTransform.pivot(0.0F, -16.0F, 0.0F));
        p_head.addChild("crown_low", ModelPartBuilder.create().uv(372, 0)
                .cuboid(-5.75F, -3.25F, -5.75F, 11.5F, 3.25F, 11.5F),
                ModelTransform.pivot(0.0F, -10.0F, 0.0F));
        p_head.addChild("crown_tip", ModelPartBuilder.create().uv(254, 30)
                .cuboid(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 1.0F),
                ModelTransform.of(0.0F, -12.0F, -1.25F, 0.0F, 0.0F, 0.785F));
        p_head.addChild("hair_back", ModelPartBuilder.create().uv(90, 0)
                .cuboid(-6.25F, -7.5F, 3.75F, 12.5F, 20.0F, 2.5F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(52, 0)
                .cuboid(-5.625F, 0.0F, -3.125F, 11.25F, 16.25F, 6.25F),
                ModelTransform.pivot(0.0F, -16.0F, 0.0F));
        p_body.addChild("belt", ModelPartBuilder.create().uv(212, 30)
                .cuboid(-6.25F, 14.25F, -3.75F, 12.5F, 3.0F, 7.5F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("buckle", ModelPartBuilder.create().uv(304, 30)
                .cuboid(-2.5F, 15.0F, -4.5F, 5.0F, 4.5F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("cloth", ModelPartBuilder.create().uv(162, 0)
                .cuboid(-3.75F, 0.0F, -0.5F, 7.5F, 17.5F, 1.0F),
                ModelTransform.of(0.0F, 17.0F, -4.0F, -0.12F, 0.0F, 0.0F));
        p_body.addChild("soul0", ModelPartBuilder.create().uv(316, 30)
                .cuboid(-1.125F, -1.125F, -1.125F, 2.25F, 2.25F, 2.25F),
                ModelTransform.pivot(-4.0F, 1.75F, -3.5F));
        p_body.addChild("soul1", ModelPartBuilder.create().uv(328, 30)
                .cuboid(-1.125F, -1.125F, -1.125F, 2.25F, 2.25F, 2.25F),
                ModelTransform.pivot(0.0F, 1.75F, -3.5F));
        p_body.addChild("soul2", ModelPartBuilder.create().uv(340, 30)
                .cuboid(-1.125F, -1.125F, -1.125F, 2.25F, 2.25F, 2.25F),
                ModelTransform.pivot(4.0F, 1.75F, -3.5F));
        p_body.addChild("soul3", ModelPartBuilder.create().uv(352, 30)
                .cuboid(-1.125F, -1.125F, -1.125F, 2.25F, 2.25F, 2.25F),
                ModelTransform.pivot(-4.0F, 6.75F, -3.5F));
        p_body.addChild("soul4", ModelPartBuilder.create().uv(364, 30)
                .cuboid(-1.125F, -1.125F, -1.125F, 2.25F, 2.25F, 2.25F),
                ModelTransform.pivot(0.0F, 6.75F, -3.5F));
        p_body.addChild("soul5", ModelPartBuilder.create().uv(376, 30)
                .cuboid(-1.125F, -1.125F, -1.125F, 2.25F, 2.25F, 2.25F),
                ModelTransform.pivot(4.0F, 6.75F, -3.5F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(180, 0)
                .cuboid(-1.875F, -1.875F, -1.875F, 3.75F, 15.0F, 3.75F),
                ModelTransform.of(-7.5F, -13.5F, 0.0F, 0.0F, 0.0F, 0.5F));
        p_right_arm.addChild("right_hand", ModelPartBuilder.create().uv(272, 30)
                .cuboid(-2.25F, 0.0F, -1.5F, 4.5F, 5.0F, 3.0F),
                ModelTransform.pivot(0.0F, 13.0F, 0.0F));
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(196, 0)
                .cuboid(-1.875F, -1.875F, -1.875F, 3.75F, 15.0F, 3.75F),
                ModelTransform.of(7.5F, -13.5F, 0.0F, 0.0F, 0.0F, -0.5F));
        p_left_arm.addChild("left_hand", ModelPartBuilder.create().uv(288, 30)
                .cuboid(-2.25F, 0.0F, -1.5F, 4.5F, 5.0F, 3.0F),
                ModelTransform.pivot(0.0F, 13.0F, 0.0F));
        ModelPartData p_lock0 = root.addChild("lock0", ModelPartBuilder.create().uv(36, 30)
                .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 12.5F, 2.0F),
                ModelTransform.of(-5.5F, -23.5F, -2.5F, 0.0F, 0.0F, 0.5F));
        p_lock0.addChild("end0", ModelPartBuilder.create().uv(164, 30)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 10.0F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.0F, 0.0F, -0.8F));
        ModelPartData p_lock1 = root.addChild("lock1", ModelPartBuilder.create().uv(44, 30)
                .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 12.5F, 2.0F),
                ModelTransform.of(5.5F, -23.5F, -2.5F, 0.0F, 0.0F, -0.5F));
        p_lock1.addChild("end1", ModelPartBuilder.create().uv(172, 30)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 10.0F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.0F, 0.0F, 0.8F));
        ModelPartData p_lock2 = root.addChild("lock2", ModelPartBuilder.create().uv(52, 30)
                .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 12.5F, 2.0F),
                ModelTransform.of(-6.25F, -23.5F, 2.0F, 0.0F, 0.0F, 0.9F));
        p_lock2.addChild("end2", ModelPartBuilder.create().uv(180, 30)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 10.0F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.0F, 0.0F, -1.44F));
        ModelPartData p_lock3 = root.addChild("lock3", ModelPartBuilder.create().uv(60, 30)
                .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 12.5F, 2.0F),
                ModelTransform.of(6.25F, -23.5F, 2.0F, 0.0F, 0.0F, -0.9F));
        p_lock3.addChild("end3", ModelPartBuilder.create().uv(188, 30)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 10.0F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.0F, 0.0F, 1.44F));
        ModelPartData p_lock4 = root.addChild("lock4", ModelPartBuilder.create().uv(68, 30)
                .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 12.5F, 2.0F),
                ModelTransform.of(-3.75F, -23.5F, 5.0F, 0.0F, 0.0F, 0.3F));
        p_lock4.addChild("end4", ModelPartBuilder.create().uv(196, 30)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 10.0F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.0F, 0.0F, -0.48F));
        ModelPartData p_lock5 = root.addChild("lock5", ModelPartBuilder.create().uv(76, 30)
                .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 12.5F, 2.0F),
                ModelTransform.of(3.75F, -23.5F, 5.0F, 0.0F, 0.0F, -0.3F));
        p_lock5.addChild("end5", ModelPartBuilder.create().uv(204, 30)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 10.0F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.0F, 0.0F, 0.48F));
        ModelPartData p_t0 = root.addChild("t0", ModelPartBuilder.create().uv(212, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(0.0F, -0.375F, 2.75F, 0.35F, 0.0F, -0.0F));
        ModelPartData p_t0a = p_t0.addChild("t0a", ModelPartBuilder.create().uv(420, 0)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.25F, 0.0F, 0.0F));
        p_t0a.addChild("t0b", ModelPartBuilder.create().uv(84, 30)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.5F, 0.0F, -0.0F));
        ModelPartData p_t1 = root.addChild("t1", ModelPartBuilder.create().uv(228, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(2.498F, -0.375F, 3.438F, 0.2832F, 0.0F, -0.2057F));
        ModelPartData p_t1a = p_t1.addChild("t1a", ModelPartBuilder.create().uv(432, 0)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.2023F, 0.0F, 0.1469F));
        p_t1a.addChild("t1b", ModelPartBuilder.create().uv(92, 30)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.4045F, 0.0F, -0.2939F));
        ModelPartData p_t2 = root.addChild("t2", ModelPartBuilder.create().uv(244, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(2.615F, -0.375F, 0.8498F, 0.1082F, 0.0F, -0.3329F));
        ModelPartData p_t2a = p_t2.addChild("t2a", ModelPartBuilder.create().uv(444, 0)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.07725F, 0.0F, 0.2378F));
        p_t2a.addChild("t2b", ModelPartBuilder.create().uv(100, 30)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.1545F, 0.0F, -0.4755F));
        ModelPartData p_t3 = root.addChild("t3", ModelPartBuilder.create().uv(260, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(4.042F, -0.375F, -1.313F, -0.1082F, 0.0F, -0.3329F));
        ModelPartData p_t3a = p_t3.addChild("t3a", ModelPartBuilder.create().uv(456, 0)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.07725F, 0.0F, 0.2378F));
        p_t3a.addChild("t3b", ModelPartBuilder.create().uv(108, 30)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.1545F, 0.0F, -0.4755F));
        ModelPartData p_t4 = root.addChild("t4", ModelPartBuilder.create().uv(276, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(1.616F, -0.375F, -2.225F, -0.2832F, 0.0F, -0.2057F));
        ModelPartData p_t4a = p_t4.addChild("t4a", ModelPartBuilder.create().uv(468, 0)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.2023F, 0.0F, 0.1469F));
        p_t4a.addChild("t4b", ModelPartBuilder.create().uv(116, 30)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.4045F, 0.0F, -0.2939F));
        ModelPartData p_t5 = root.addChild("t5", ModelPartBuilder.create().uv(292, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(5.205e-16F, -0.375F, -4.25F, -0.35F, 0.0F, -4.286e-17F));
        ModelPartData p_t5a = p_t5.addChild("t5a", ModelPartBuilder.create().uv(480, 0)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.25F, 0.0F, 3.062e-17F));
        p_t5a.addChild("t5b", ModelPartBuilder.create().uv(124, 30)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.5F, 0.0F, -6.123e-17F));
        ModelPartData p_t6 = root.addChild("t6", ModelPartBuilder.create().uv(308, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(-1.616F, -0.375F, -2.225F, -0.2832F, 0.0F, 0.2057F));
        ModelPartData p_t6a = p_t6.addChild("t6a", ModelPartBuilder.create().uv(492, 0)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.2023F, 0.0F, -0.1469F));
        p_t6a.addChild("t6b", ModelPartBuilder.create().uv(132, 30)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.4045F, 0.0F, 0.2939F));
        ModelPartData p_t7 = root.addChild("t7", ModelPartBuilder.create().uv(324, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(-4.042F, -0.375F, -1.313F, -0.1082F, 0.0F, 0.3329F));
        ModelPartData p_t7a = p_t7.addChild("t7a", ModelPartBuilder.create().uv(0, 30)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.07725F, 0.0F, -0.2378F));
        p_t7a.addChild("t7b", ModelPartBuilder.create().uv(140, 30)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.1545F, 0.0F, 0.4755F));
        ModelPartData p_t8 = root.addChild("t8", ModelPartBuilder.create().uv(340, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(-2.615F, -0.375F, 0.8498F, 0.1082F, 0.0F, 0.3329F));
        ModelPartData p_t8a = p_t8.addChild("t8a", ModelPartBuilder.create().uv(12, 30)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.07725F, 0.0F, -0.2378F));
        p_t8a.addChild("t8b", ModelPartBuilder.create().uv(148, 30)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.1545F, 0.0F, 0.4755F));
        ModelPartData p_t9 = root.addChild("t9", ModelPartBuilder.create().uv(356, 0)
                .cuboid(-1.625F, 0.0F, -1.625F, 3.25F, 12.5F, 3.25F),
                ModelTransform.of(-2.498F, -0.375F, 3.438F, 0.2832F, 0.0F, 0.2057F));
        ModelPartData p_t9a = p_t9.addChild("t9a", ModelPartBuilder.create().uv(24, 30)
                .cuboid(-1.25F, 0.0F, -1.25F, 2.5F, 12.5F, 2.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, -0.2023F, 0.0F, -0.1469F));
        p_t9a.addChild("t9b", ModelPartBuilder.create().uv(156, 30)
                .cuboid(-0.75F, 0.0F, -0.75F, 1.5F, 11.25F, 1.5F),
                ModelTransform.of(0.0F, 11.75F, 0.0F, 0.4045F, 0.0F, 0.2939F));
        p_right_arm.addChild("sword", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-0.875F, 12.5F, -25.0F, 1.75F, 5.75F, 23.75F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("spike0", ModelPartBuilder.create().uv(388, 30)
                .cuboid(-0.625F, -3.75F, -0.875F, 1.25F, 3.75F, 1.75F),
                ModelTransform.of(0.0F, 12.5F, -6.25F, -0.5F, 0.0F, 0.0F));
        p_right_arm.addChild("spike1", ModelPartBuilder.create().uv(396, 30)
                .cuboid(-0.625F, -3.75F, -0.875F, 1.25F, 3.75F, 1.75F),
                ModelTransform.of(0.0F, 12.5F, -11.75F, -0.5F, 0.0F, 0.0F));
        p_right_arm.addChild("spike2", ModelPartBuilder.create().uv(404, 30)
                .cuboid(-0.625F, -3.75F, -0.875F, 1.25F, 3.75F, 1.75F),
                ModelTransform.of(0.0F, 12.5F, -17.25F, -0.5F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 512, 512);
    }
}
