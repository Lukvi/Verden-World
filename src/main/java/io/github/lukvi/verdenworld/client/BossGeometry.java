package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/maariz_chefe.py. Não edite à mão. */
final class BossGeometry {
    public static TexturedModelData oon() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-6.0F, -14.0F, -6.0F, 12.0F, 14.0F, 12.0F),
                ModelTransform.pivot(0.0F, -49.0F, 0.0F));
        p_head.addChild("nariz", ModelPartBuilder.create().uv(396, 39)
                .cuboid(-1.0F, -8.0F, -7.2F, 2.0F, 5.0F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("aba", ModelPartBuilder.create().uv(300, 0)
                .cuboid(-7.2F, -17.0F, -7.2F, 14.4F, 4.0F, 14.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("copa", ModelPartBuilder.create().uv(360, 0)
                .cuboid(-5.4F, -19.6F, -5.4F, 10.8F, 2.8F, 10.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("cume", ModelPartBuilder.create().uv(48, 39)
                .cuboid(-3.4F, -21.6F, -3.4F, 6.8F, 2.2F, 6.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("bico", ModelPartBuilder.create().uv(76, 39)
                .cuboid(-4.2F, -4.2F, -0.5F, 8.4F, 8.4F, 1.0F),
                ModelTransform.of(0.0F, -16.0F, -7.6F, 0.0F, 0.0F, 0.785F));
        root.addChild("neck", ModelPartBuilder.create().uv(96, 39)
                .cuboid(-2.6F, -50.0F, -2.4F, 5.2F, 5.0F, 4.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("body", ModelPartBuilder.create().uv(68, 0)
                .cuboid(-10.0F, -46.0F, -5.0F, 20.0F, 13.0F, 10.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("ventre", ModelPartBuilder.create().uv(188, 0)
                .cuboid(-7.0F, -33.4F, -3.8F, 14.0F, 13.0F, 7.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("cinto", ModelPartBuilder.create().uv(404, 0)
                .cuboid(-8.6F, -22.4F, -5.0F, 17.2F, 3.6F, 10.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("fivela", ModelPartBuilder.create().uv(230, 39)
                .cuboid(-3.4F, -3.4F, -0.6F, 6.8F, 6.8F, 1.2F),
                ModelTransform.of(0.0F, -20.4F, -5.4F, 0.0F, 0.0F, 0.785F));
        ModelPartData p_gente0 = root.addChild("gente0", ModelPartBuilder.create().uv(492, 39)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(-6.4F, -43.0F, -5.6F, 0.0F, 0.0F, -0.12F));
        p_gente0.addChild("gente0c", ModelPartBuilder.create().uv(502, 39)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente0.addChild("gente0a", ModelPartBuilder.create().uv(832, 39)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.65F));
        p_gente0.addChild("gente0b", ModelPartBuilder.create().uv(836, 39)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 0.55F));
        p_gente0.addChild("gente0p", ModelPartBuilder.create().uv(840, 39)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.35F));
        p_gente0.addChild("gente0q", ModelPartBuilder.create().uv(848, 39)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente1 = root.addChild("gente1", ModelPartBuilder.create().uv(514, 39)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(0.0F, -43.0F, -5.6F, 0.0F, 0.0F, 0.22F));
        p_gente1.addChild("gente1c", ModelPartBuilder.create().uv(524, 39)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente1.addChild("gente1a", ModelPartBuilder.create().uv(856, 39)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.9F));
        p_gente1.addChild("gente1b", ModelPartBuilder.create().uv(860, 39)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 0.85F));
        p_gente1.addChild("gente1p", ModelPartBuilder.create().uv(864, 39)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, 0.35F));
        p_gente1.addChild("gente1q", ModelPartBuilder.create().uv(872, 39)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente2 = root.addChild("gente2", ModelPartBuilder.create().uv(536, 39)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(6.4F, -43.0F, -5.6F, 0.0F, 0.0F, -0.32F));
        p_gente2.addChild("gente2c", ModelPartBuilder.create().uv(546, 39)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente2.addChild("gente2a", ModelPartBuilder.create().uv(880, 39)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.65F));
        p_gente2.addChild("gente2b", ModelPartBuilder.create().uv(884, 39)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 1.15F));
        p_gente2.addChild("gente2p", ModelPartBuilder.create().uv(888, 39)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.35F));
        p_gente2.addChild("gente2q", ModelPartBuilder.create().uv(896, 39)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente3 = root.addChild("gente3", ModelPartBuilder.create().uv(558, 39)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(-3.4F, -37.0F, -5.8F, 0.0F, 0.0F, -0.22F));
        p_gente3.addChild("gente3c", ModelPartBuilder.create().uv(568, 39)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente3.addChild("gente3a", ModelPartBuilder.create().uv(904, 39)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.65F));
        p_gente3.addChild("gente3b", ModelPartBuilder.create().uv(908, 39)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 0.85F));
        p_gente3.addChild("gente3p", ModelPartBuilder.create().uv(912, 39)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.35F));
        p_gente3.addChild("gente3q", ModelPartBuilder.create().uv(920, 39)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente4 = root.addChild("gente4", ModelPartBuilder.create().uv(580, 39)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(3.4F, -37.0F, -5.8F, 0.0F, 0.0F, 0.32F));
        p_gente4.addChild("gente4c", ModelPartBuilder.create().uv(590, 39)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente4.addChild("gente4a", ModelPartBuilder.create().uv(928, 39)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.9F));
        p_gente4.addChild("gente4b", ModelPartBuilder.create().uv(932, 39)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 1.15F));
        p_gente4.addChild("gente4p", ModelPartBuilder.create().uv(936, 39)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, 0.35F));
        p_gente4.addChild("gente4q", ModelPartBuilder.create().uv(944, 39)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente5 = root.addChild("gente5", ModelPartBuilder.create().uv(602, 39)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(-4.4F, -31.0F, -4.6F, 0.0F, 0.0F, 0.22F));
        p_gente5.addChild("gente5c", ModelPartBuilder.create().uv(612, 39)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente5.addChild("gente5a", ModelPartBuilder.create().uv(952, 39)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.9F));
        p_gente5.addChild("gente5b", ModelPartBuilder.create().uv(956, 39)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 0.85F));
        p_gente5.addChild("gente5p", ModelPartBuilder.create().uv(960, 39)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, 0.35F));
        p_gente5.addChild("gente5q", ModelPartBuilder.create().uv(968, 39)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente6 = root.addChild("gente6", ModelPartBuilder.create().uv(624, 39)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(0.2F, -31.0F, -4.6F, 0.0F, 0.0F, -0.32F));
        p_gente6.addChild("gente6c", ModelPartBuilder.create().uv(634, 39)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente6.addChild("gente6a", ModelPartBuilder.create().uv(976, 39)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.65F));
        p_gente6.addChild("gente6b", ModelPartBuilder.create().uv(980, 39)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 1.15F));
        p_gente6.addChild("gente6p", ModelPartBuilder.create().uv(984, 39)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.35F));
        p_gente6.addChild("gente6q", ModelPartBuilder.create().uv(992, 39)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente7 = root.addChild("gente7", ModelPartBuilder.create().uv(646, 39)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(4.6F, -31.0F, -4.6F, 0.0F, 0.0F, 0.12F));
        p_gente7.addChild("gente7c", ModelPartBuilder.create().uv(656, 39)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente7.addChild("gente7a", ModelPartBuilder.create().uv(1000, 39)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.9F));
        p_gente7.addChild("gente7b", ModelPartBuilder.create().uv(1004, 39)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 0.55F));
        p_gente7.addChild("gente7p", ModelPartBuilder.create().uv(1008, 39)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, 0.35F));
        p_gente7.addChild("gente7q", ModelPartBuilder.create().uv(1016, 39)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente8 = root.addChild("gente8", ModelPartBuilder.create().uv(668, 39)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(-2.4F, -25.6F, -4.4F, 0.0F, 0.0F, 0.32F));
        p_gente8.addChild("gente8c", ModelPartBuilder.create().uv(678, 39)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente8.addChild("gente8a", ModelPartBuilder.create().uv(0, 50)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.9F));
        p_gente8.addChild("gente8b", ModelPartBuilder.create().uv(4, 50)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 1.15F));
        p_gente8.addChild("gente8p", ModelPartBuilder.create().uv(8, 50)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, 0.35F));
        p_gente8.addChild("gente8q", ModelPartBuilder.create().uv(16, 50)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente9 = root.addChild("gente9", ModelPartBuilder.create().uv(690, 39)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(2.4F, -25.6F, -4.4F, 0.0F, 0.0F, -0.12F));
        p_gente9.addChild("gente9c", ModelPartBuilder.create().uv(700, 39)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente9.addChild("gente9a", ModelPartBuilder.create().uv(24, 50)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.65F));
        p_gente9.addChild("gente9b", ModelPartBuilder.create().uv(28, 50)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 0.55F));
        p_gente9.addChild("gente9p", ModelPartBuilder.create().uv(32, 50)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.35F));
        p_gente9.addChild("gente9q", ModelPartBuilder.create().uv(40, 50)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(128, 0)
                .cuboid(-2.8F, -2.0F, -2.8F, 5.6F, 17.0F, 5.6F),
                ModelTransform.of(-11.5F, -43.0F, 0.0F, 0.0F, 0.0F, 1.38F));
        p_right_arm.addChild("right_ombro", ModelPartBuilder.create().uv(460, 0)
                .cuboid(-3.8F, -3.0F, -3.6F, 7.6F, 6.0F, 7.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_right_ante = p_right_arm.addChild("right_ante", ModelPartBuilder.create().uv(246, 0)
                .cuboid(-2.2F, 0.0F, -2.2F, 4.4F, 15.0F, 4.4F),
                ModelTransform.pivot(0.0F, 14.6F, 0.0F));
        ModelPartData p_right_mao = p_right_ante.addChild("right_mao", ModelPartBuilder.create().uv(360, 39)
                .cuboid(-2.6F, 0.0F, -1.4F, 5.2F, 4.6F, 2.8F),
                ModelTransform.pivot(0.0F, 14.6F, 0.0F));
        p_right_mao.addChild("right_dedo0", ModelPartBuilder.create().uv(712, 39)
                .cuboid(-0.55F, 0.0F, -0.55F, 1.1F, 3.5F, 1.1F),
                ModelTransform.of(-1.9F, 4.2F, 0.0F, 0.0F, 0.0F, -0.24F));
        p_right_mao.addChild("right_dedo1", ModelPartBuilder.create().uv(404, 39)
                .cuboid(-0.55F, 0.0F, -0.55F, 1.1F, 4.5F, 1.1F),
                ModelTransform.of(-0.63F, 4.2F, 0.0F, 0.0F, 0.0F, -0.08F));
        p_right_mao.addChild("right_dedo2", ModelPartBuilder.create().uv(412, 39)
                .cuboid(-0.55F, 0.0F, -0.55F, 1.1F, 4.5F, 1.1F),
                ModelTransform.of(0.64F, 4.2F, 0.0F, 0.0F, 0.0F, 0.08F));
        p_right_mao.addChild("right_dedo3", ModelPartBuilder.create().uv(720, 39)
                .cuboid(-0.55F, 0.0F, -0.55F, 1.1F, 3.5F, 1.1F),
                ModelTransform.of(1.91F, 4.2F, 0.0F, 0.0F, 0.0F, 0.24F));
        ModelPartData p_gente10 = p_right_arm.addChild("gente10", ModelPartBuilder.create().uv(728, 39)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(0.0F, 3.0F, -3.4F, 0.0F, 0.0F, -0.22F));
        p_gente10.addChild("gente10c", ModelPartBuilder.create().uv(738, 39)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente10.addChild("gente10a", ModelPartBuilder.create().uv(48, 50)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.65F));
        p_gente10.addChild("gente10b", ModelPartBuilder.create().uv(52, 50)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 0.85F));
        p_gente10.addChild("gente10p", ModelPartBuilder.create().uv(56, 50)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.35F));
        p_gente10.addChild("gente10q", ModelPartBuilder.create().uv(64, 50)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente11 = p_right_arm.addChild("gente11", ModelPartBuilder.create().uv(750, 39)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(0.0F, 10.4F, -3.4F, 0.0F, 0.0F, 0.32F));
        p_gente11.addChild("gente11c", ModelPartBuilder.create().uv(760, 39)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente11.addChild("gente11a", ModelPartBuilder.create().uv(72, 50)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.9F));
        p_gente11.addChild("gente11b", ModelPartBuilder.create().uv(76, 50)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 1.15F));
        p_gente11.addChild("gente11p", ModelPartBuilder.create().uv(80, 50)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, 0.35F));
        p_gente11.addChild("gente11q", ModelPartBuilder.create().uv(88, 50)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(152, 0)
                .cuboid(-2.8F, -2.0F, -2.8F, 5.6F, 17.0F, 5.6F),
                ModelTransform.of(11.5F, -43.0F, 0.0F, 0.0F, 0.0F, -1.38F));
        p_left_arm.addChild("left_ombro", ModelPartBuilder.create().uv(492, 0)
                .cuboid(-3.8F, -3.0F, -3.6F, 7.6F, 6.0F, 7.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_left_ante = p_left_arm.addChild("left_ante", ModelPartBuilder.create().uv(266, 0)
                .cuboid(-2.2F, 0.0F, -2.2F, 4.4F, 15.0F, 4.4F),
                ModelTransform.pivot(0.0F, 14.6F, 0.0F));
        ModelPartData p_left_mao = p_left_ante.addChild("left_mao", ModelPartBuilder.create().uv(378, 39)
                .cuboid(-2.6F, 0.0F, -1.4F, 5.2F, 4.6F, 2.8F),
                ModelTransform.pivot(0.0F, 14.6F, 0.0F));
        p_left_mao.addChild("left_dedo0", ModelPartBuilder.create().uv(772, 39)
                .cuboid(-0.55F, 0.0F, -0.55F, 1.1F, 3.5F, 1.1F),
                ModelTransform.of(-1.9F, 4.2F, 0.0F, 0.0F, 0.0F, -0.24F));
        p_left_mao.addChild("left_dedo1", ModelPartBuilder.create().uv(420, 39)
                .cuboid(-0.55F, 0.0F, -0.55F, 1.1F, 4.5F, 1.1F),
                ModelTransform.of(-0.63F, 4.2F, 0.0F, 0.0F, 0.0F, -0.08F));
        p_left_mao.addChild("left_dedo2", ModelPartBuilder.create().uv(428, 39)
                .cuboid(-0.55F, 0.0F, -0.55F, 1.1F, 4.5F, 1.1F),
                ModelTransform.of(0.64F, 4.2F, 0.0F, 0.0F, 0.0F, 0.08F));
        p_left_mao.addChild("left_dedo3", ModelPartBuilder.create().uv(780, 39)
                .cuboid(-0.55F, 0.0F, -0.55F, 1.1F, 3.5F, 1.1F),
                ModelTransform.of(1.91F, 4.2F, 0.0F, 0.0F, 0.0F, 0.24F));
        ModelPartData p_gente12 = p_left_arm.addChild("gente12", ModelPartBuilder.create().uv(788, 39)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(0.0F, 3.0F, -3.4F, 0.0F, 0.0F, -0.12F));
        p_gente12.addChild("gente12c", ModelPartBuilder.create().uv(798, 39)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente12.addChild("gente12a", ModelPartBuilder.create().uv(96, 50)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.65F));
        p_gente12.addChild("gente12b", ModelPartBuilder.create().uv(100, 50)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 0.55F));
        p_gente12.addChild("gente12p", ModelPartBuilder.create().uv(104, 50)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.35F));
        p_gente12.addChild("gente12q", ModelPartBuilder.create().uv(112, 50)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente13 = p_left_arm.addChild("gente13", ModelPartBuilder.create().uv(810, 39)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(0.0F, 10.4F, -3.4F, 0.0F, 0.0F, 0.22F));
        p_gente13.addChild("gente13c", ModelPartBuilder.create().uv(820, 39)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente13.addChild("gente13a", ModelPartBuilder.create().uv(120, 50)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.9F));
        p_gente13.addChild("gente13b", ModelPartBuilder.create().uv(124, 50)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 0.85F));
        p_gente13.addChild("gente13p", ModelPartBuilder.create().uv(128, 50)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, 0.35F));
        p_gente13.addChild("gente13q", ModelPartBuilder.create().uv(136, 50)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        root.addChild("pano0", ModelPartBuilder.create().uv(48, 0)
                .cuboid(-4.5F, 0.0F, -0.4F, 9.0F, 24.0F, 0.8F),
                ModelTransform.of(0.0F, -19.0F, -5.2F, -0.16F, 0.0F, 0.0F));
        root.addChild("pano1", ModelPartBuilder.create().uv(286, 0)
                .cuboid(-3.0F, 0.0F, -0.4F, 6.0F, 19.0F, 0.8F),
                ModelTransform.of(-6.0F, -19.0F, -4.0F, -0.2F, 0.0F, 0.22F));
        root.addChild("pano2", ModelPartBuilder.create().uv(232, 0)
                .cuboid(-3.0F, 0.0F, -0.4F, 6.0F, 20.0F, 0.8F),
                ModelTransform.of(6.0F, -19.0F, -4.0F, -0.2F, 0.0F, -0.22F));
        root.addChild("pano3", ModelPartBuilder.create().uv(176, 0)
                .cuboid(-1.0F, 0.0F, -0.4F, 2.0F, 22.0F, 0.8F),
                ModelTransform.of(-7.6F, -19.0F, 1.0F, 0.0F, 0.0F, 0.3F));
        root.addChild("pano4", ModelPartBuilder.create().uv(182, 0)
                .cuboid(-1.0F, 0.0F, -0.4F, 2.0F, 22.0F, 0.8F),
                ModelTransform.of(7.6F, -19.0F, 1.0F, 0.0F, 0.0F, -0.3F));
        ModelPartData p_h0_0 = root.addChild("h0_0", ModelPartBuilder.create().uv(572, 26)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(5.4F, -60.0F, 1.6F, 0.08F, 0.0F, -1.05F));
        ModelPartData p_h0_1 = p_h0_0.addChild("h0_1", ModelPartBuilder.create().uv(684, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, 0.62F));
        ModelPartData p_h0_2 = p_h0_1.addChild("h0_2", ModelPartBuilder.create().uv(696, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        ModelPartData p_h0_3 = p_h0_2.addChild("h0_3", ModelPartBuilder.create().uv(524, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h0_4 = p_h0_3.addChild("h0_4", ModelPartBuilder.create().uv(706, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        p_h0_4.addChild("h0_5", ModelPartBuilder.create().uv(712, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h1_0 = root.addChild("h1_0", ModelPartBuilder.create().uv(584, 26)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(-5.4F, -60.0F, 1.6F, 0.08F, 0.0F, 1.05F));
        ModelPartData p_h1_1 = p_h1_0.addChild("h1_1", ModelPartBuilder.create().uv(716, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, -0.62F));
        ModelPartData p_h1_2 = p_h1_1.addChild("h1_2", ModelPartBuilder.create().uv(728, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        ModelPartData p_h1_3 = p_h1_2.addChild("h1_3", ModelPartBuilder.create().uv(534, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h1_4 = p_h1_3.addChild("h1_4", ModelPartBuilder.create().uv(738, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        p_h1_4.addChild("h1_5", ModelPartBuilder.create().uv(744, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h2_0 = root.addChild("h2_0", ModelPartBuilder.create().uv(596, 26)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(4.85F, -59.65F, 2.25F, 0.1F, 0.0F, -0.92F));
        ModelPartData p_h2_1 = p_h2_0.addChild("h2_1", ModelPartBuilder.create().uv(748, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, 0.62F));
        ModelPartData p_h2_2 = p_h2_1.addChild("h2_2", ModelPartBuilder.create().uv(760, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        ModelPartData p_h2_3 = p_h2_2.addChild("h2_3", ModelPartBuilder.create().uv(544, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h2_4 = p_h2_3.addChild("h2_4", ModelPartBuilder.create().uv(770, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        p_h2_4.addChild("h2_5", ModelPartBuilder.create().uv(776, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h3_0 = root.addChild("h3_0", ModelPartBuilder.create().uv(608, 26)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(-4.85F, -59.65F, 2.25F, 0.1F, 0.0F, 0.92F));
        ModelPartData p_h3_1 = p_h3_0.addChild("h3_1", ModelPartBuilder.create().uv(780, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, -0.62F));
        ModelPartData p_h3_2 = p_h3_1.addChild("h3_2", ModelPartBuilder.create().uv(792, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        ModelPartData p_h3_3 = p_h3_2.addChild("h3_3", ModelPartBuilder.create().uv(554, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h3_4 = p_h3_3.addChild("h3_4", ModelPartBuilder.create().uv(802, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        p_h3_4.addChild("h3_5", ModelPartBuilder.create().uv(808, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h4_0 = root.addChild("h4_0", ModelPartBuilder.create().uv(620, 26)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(4.3F, -59.3F, 2.9F, 0.12F, 0.0F, -0.79F));
        ModelPartData p_h4_1 = p_h4_0.addChild("h4_1", ModelPartBuilder.create().uv(812, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, 0.62F));
        ModelPartData p_h4_2 = p_h4_1.addChild("h4_2", ModelPartBuilder.create().uv(824, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        ModelPartData p_h4_3 = p_h4_2.addChild("h4_3", ModelPartBuilder.create().uv(564, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h4_4 = p_h4_3.addChild("h4_4", ModelPartBuilder.create().uv(834, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        p_h4_4.addChild("h4_5", ModelPartBuilder.create().uv(840, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h5_0 = root.addChild("h5_0", ModelPartBuilder.create().uv(632, 26)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(-4.3F, -59.3F, 2.9F, 0.12F, 0.0F, 0.79F));
        ModelPartData p_h5_1 = p_h5_0.addChild("h5_1", ModelPartBuilder.create().uv(844, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, -0.62F));
        ModelPartData p_h5_2 = p_h5_1.addChild("h5_2", ModelPartBuilder.create().uv(856, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        ModelPartData p_h5_3 = p_h5_2.addChild("h5_3", ModelPartBuilder.create().uv(574, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h5_4 = p_h5_3.addChild("h5_4", ModelPartBuilder.create().uv(866, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        p_h5_4.addChild("h5_5", ModelPartBuilder.create().uv(872, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h6_0 = root.addChild("h6_0", ModelPartBuilder.create().uv(644, 26)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(3.75F, -58.95F, 3.55F, 0.14F, 0.0F, -0.66F));
        ModelPartData p_h6_1 = p_h6_0.addChild("h6_1", ModelPartBuilder.create().uv(876, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, 0.62F));
        ModelPartData p_h6_2 = p_h6_1.addChild("h6_2", ModelPartBuilder.create().uv(888, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        ModelPartData p_h6_3 = p_h6_2.addChild("h6_3", ModelPartBuilder.create().uv(584, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h6_4 = p_h6_3.addChild("h6_4", ModelPartBuilder.create().uv(898, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        p_h6_4.addChild("h6_5", ModelPartBuilder.create().uv(904, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h7_0 = root.addChild("h7_0", ModelPartBuilder.create().uv(656, 26)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(-3.75F, -58.95F, 3.55F, 0.14F, 0.0F, 0.66F));
        ModelPartData p_h7_1 = p_h7_0.addChild("h7_1", ModelPartBuilder.create().uv(908, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, -0.62F));
        ModelPartData p_h7_2 = p_h7_1.addChild("h7_2", ModelPartBuilder.create().uv(920, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        ModelPartData p_h7_3 = p_h7_2.addChild("h7_3", ModelPartBuilder.create().uv(594, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h7_4 = p_h7_3.addChild("h7_4", ModelPartBuilder.create().uv(930, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        p_h7_4.addChild("h7_5", ModelPartBuilder.create().uv(936, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h8_0 = root.addChild("h8_0", ModelPartBuilder.create().uv(668, 26)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(3.2F, -58.6F, 4.2F, 0.16F, 0.0F, -0.53F));
        ModelPartData p_h8_1 = p_h8_0.addChild("h8_1", ModelPartBuilder.create().uv(940, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, 0.62F));
        ModelPartData p_h8_2 = p_h8_1.addChild("h8_2", ModelPartBuilder.create().uv(952, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        ModelPartData p_h8_3 = p_h8_2.addChild("h8_3", ModelPartBuilder.create().uv(604, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h8_4 = p_h8_3.addChild("h8_4", ModelPartBuilder.create().uv(962, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        p_h8_4.addChild("h8_5", ModelPartBuilder.create().uv(968, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h9_0 = root.addChild("h9_0", ModelPartBuilder.create().uv(680, 26)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(-3.2F, -58.6F, 4.2F, 0.16F, 0.0F, 0.53F));
        ModelPartData p_h9_1 = p_h9_0.addChild("h9_1", ModelPartBuilder.create().uv(972, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, -0.62F));
        ModelPartData p_h9_2 = p_h9_1.addChild("h9_2", ModelPartBuilder.create().uv(984, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        ModelPartData p_h9_3 = p_h9_2.addChild("h9_3", ModelPartBuilder.create().uv(614, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h9_4 = p_h9_3.addChild("h9_4", ModelPartBuilder.create().uv(994, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        p_h9_4.addChild("h9_5", ModelPartBuilder.create().uv(1000, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h10_0 = root.addChild("h10_0", ModelPartBuilder.create().uv(692, 26)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(2.65F, -58.25F, 4.85F, 0.18F, 0.0F, -0.4F));
        ModelPartData p_h10_1 = p_h10_0.addChild("h10_1", ModelPartBuilder.create().uv(1004, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, 0.62F));
        ModelPartData p_h10_2 = p_h10_1.addChild("h10_2", ModelPartBuilder.create().uv(0, 26)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        ModelPartData p_h10_3 = p_h10_2.addChild("h10_3", ModelPartBuilder.create().uv(624, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h10_4 = p_h10_3.addChild("h10_4", ModelPartBuilder.create().uv(10, 26)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        p_h10_4.addChild("h10_5", ModelPartBuilder.create().uv(16, 26)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h11_0 = root.addChild("h11_0", ModelPartBuilder.create().uv(704, 26)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(-2.65F, -58.25F, 4.85F, 0.18F, 0.0F, 0.4F));
        ModelPartData p_h11_1 = p_h11_0.addChild("h11_1", ModelPartBuilder.create().uv(20, 26)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, -0.62F));
        ModelPartData p_h11_2 = p_h11_1.addChild("h11_2", ModelPartBuilder.create().uv(32, 26)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        ModelPartData p_h11_3 = p_h11_2.addChild("h11_3", ModelPartBuilder.create().uv(634, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h11_4 = p_h11_3.addChild("h11_4", ModelPartBuilder.create().uv(42, 26)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        p_h11_4.addChild("h11_5", ModelPartBuilder.create().uv(48, 26)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h12_0 = root.addChild("h12_0", ModelPartBuilder.create().uv(716, 26)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(2.1F, -57.9F, 5.5F, 0.2F, 0.0F, -0.27F));
        ModelPartData p_h12_1 = p_h12_0.addChild("h12_1", ModelPartBuilder.create().uv(52, 26)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, 0.62F));
        ModelPartData p_h12_2 = p_h12_1.addChild("h12_2", ModelPartBuilder.create().uv(64, 26)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        ModelPartData p_h12_3 = p_h12_2.addChild("h12_3", ModelPartBuilder.create().uv(644, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h12_4 = p_h12_3.addChild("h12_4", ModelPartBuilder.create().uv(74, 26)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        p_h12_4.addChild("h12_5", ModelPartBuilder.create().uv(80, 26)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h13_0 = root.addChild("h13_0", ModelPartBuilder.create().uv(728, 26)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(-2.1F, -57.9F, 5.5F, 0.2F, 0.0F, 0.27F));
        ModelPartData p_h13_1 = p_h13_0.addChild("h13_1", ModelPartBuilder.create().uv(84, 26)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, -0.62F));
        ModelPartData p_h13_2 = p_h13_1.addChild("h13_2", ModelPartBuilder.create().uv(96, 26)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        ModelPartData p_h13_3 = p_h13_2.addChild("h13_3", ModelPartBuilder.create().uv(654, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h13_4 = p_h13_3.addChild("h13_4", ModelPartBuilder.create().uv(106, 26)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        p_h13_4.addChild("h13_5", ModelPartBuilder.create().uv(112, 26)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h14_0 = root.addChild("h14_0", ModelPartBuilder.create().uv(740, 26)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(1.55F, -57.55F, 6.15F, 0.22F, 0.0F, -0.14F));
        ModelPartData p_h14_1 = p_h14_0.addChild("h14_1", ModelPartBuilder.create().uv(116, 26)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, 0.62F));
        ModelPartData p_h14_2 = p_h14_1.addChild("h14_2", ModelPartBuilder.create().uv(128, 26)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        ModelPartData p_h14_3 = p_h14_2.addChild("h14_3", ModelPartBuilder.create().uv(664, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h14_4 = p_h14_3.addChild("h14_4", ModelPartBuilder.create().uv(138, 26)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        p_h14_4.addChild("h14_5", ModelPartBuilder.create().uv(144, 26)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h15_0 = root.addChild("h15_0", ModelPartBuilder.create().uv(752, 26)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(-1.55F, -57.55F, 6.15F, 0.22F, 0.0F, 0.14F));
        ModelPartData p_h15_1 = p_h15_0.addChild("h15_1", ModelPartBuilder.create().uv(148, 26)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, -0.62F));
        ModelPartData p_h15_2 = p_h15_1.addChild("h15_2", ModelPartBuilder.create().uv(160, 26)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        ModelPartData p_h15_3 = p_h15_2.addChild("h15_3", ModelPartBuilder.create().uv(674, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h15_4 = p_h15_3.addChild("h15_4", ModelPartBuilder.create().uv(170, 26)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        p_h15_4.addChild("h15_5", ModelPartBuilder.create().uv(176, 26)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_t0_0 = root.addChild("t0_0", ModelPartBuilder.create().uv(764, 26)
                .cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 8.8F, 3.0F),
                ModelTransform.of(0.0F, -20.0F, 3.4F, 0.6F, 0.0F, -0.12F));
        ModelPartData p_t0_1 = p_t0_0.addChild("t0_1", ModelPartBuilder.create().uv(776, 26)
                .cuboid(-1.317F, -0.4F, -1.317F, 2.633F, 8.8F, 2.633F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t0_2 = p_t0_1.addChild("t0_2", ModelPartBuilder.create().uv(180, 26)
                .cuboid(-1.133F, -0.4F, -1.133F, 2.267F, 9.8F, 2.267F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t0_3 = p_t0_2.addChild("t0_3", ModelPartBuilder.create().uv(1016, 26)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 8.8F, 1.9F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t0_4 = p_t0_3.addChild("t0_4", ModelPartBuilder.create().uv(118, 39)
                .cuboid(-0.7667F, -0.4F, -0.7667F, 1.533F, 7.8F, 1.533F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t0_5 = p_t0_4.addChild("t0_5", ModelPartBuilder.create().uv(248, 39)
                .cuboid(-0.5833F, -0.4F, -0.5833F, 1.167F, 6.8F, 1.167F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t0_5.addChild("t0_6", ModelPartBuilder.create().uv(436, 39)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t1_0 = root.addChild("t1_0", ModelPartBuilder.create().uv(192, 26)
                .cuboid(-1.9F, -0.4F, -1.9F, 3.8F, 8.8F, 3.8F),
                ModelTransform.of(2.169F, -20.0F, 3.063F, 0.732F, 0.4488F, -0.12F));
        ModelPartData p_t1_1 = p_t1_0.addChild("t1_1", ModelPartBuilder.create().uv(208, 26)
                .cuboid(-1.65F, -0.4F, -1.65F, 3.3F, 8.8F, 3.3F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t1_2 = p_t1_1.addChild("t1_2", ModelPartBuilder.create().uv(224, 26)
                .cuboid(-1.4F, -0.4F, -1.4F, 2.8F, 9.8F, 2.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t1_3 = p_t1_2.addChild("t1_3", ModelPartBuilder.create().uv(788, 26)
                .cuboid(-1.15F, -0.4F, -1.15F, 2.3F, 8.8F, 2.3F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t1_4 = p_t1_3.addChild("t1_4", ModelPartBuilder.create().uv(126, 39)
                .cuboid(-0.9F, -0.4F, -0.9F, 1.8F, 7.8F, 1.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t1_5 = p_t1_4.addChild("t1_5", ModelPartBuilder.create().uv(256, 39)
                .cuboid(-0.65F, -0.4F, -0.65F, 1.3F, 6.8F, 1.3F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t1_5.addChild("t1_6", ModelPartBuilder.create().uv(440, 39)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t2_0 = root.addChild("t2_0", ModelPartBuilder.create().uv(800, 26)
                .cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 8.8F, 3.0F),
                ModelTransform.of(3.909F, -20.0F, 2.12F, 0.864F, 0.8976F, -0.12F));
        ModelPartData p_t2_1 = p_t2_0.addChild("t2_1", ModelPartBuilder.create().uv(812, 26)
                .cuboid(-1.317F, -0.4F, -1.317F, 2.633F, 8.8F, 2.633F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t2_2 = p_t2_1.addChild("t2_2", ModelPartBuilder.create().uv(236, 26)
                .cuboid(-1.133F, -0.4F, -1.133F, 2.267F, 9.8F, 2.267F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t2_3 = p_t2_2.addChild("t2_3", ModelPartBuilder.create().uv(0, 39)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 8.8F, 1.9F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t2_4 = p_t2_3.addChild("t2_4", ModelPartBuilder.create().uv(134, 39)
                .cuboid(-0.7667F, -0.4F, -0.7667F, 1.533F, 7.8F, 1.533F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t2_5 = p_t2_4.addChild("t2_5", ModelPartBuilder.create().uv(264, 39)
                .cuboid(-0.5833F, -0.4F, -0.5833F, 1.167F, 6.8F, 1.167F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t2_5.addChild("t2_6", ModelPartBuilder.create().uv(444, 39)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t3_0 = root.addChild("t3_0", ModelPartBuilder.create().uv(248, 26)
                .cuboid(-1.9F, -0.4F, -1.9F, 3.8F, 8.8F, 3.8F),
                ModelTransform.of(4.875F, -20.0F, 0.7566F, 0.6F, 1.346F, -0.12F));
        ModelPartData p_t3_1 = p_t3_0.addChild("t3_1", ModelPartBuilder.create().uv(264, 26)
                .cuboid(-1.65F, -0.4F, -1.65F, 3.3F, 8.8F, 3.3F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t3_2 = p_t3_1.addChild("t3_2", ModelPartBuilder.create().uv(280, 26)
                .cuboid(-1.4F, -0.4F, -1.4F, 2.8F, 9.8F, 2.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t3_3 = p_t3_2.addChild("t3_3", ModelPartBuilder.create().uv(824, 26)
                .cuboid(-1.15F, -0.4F, -1.15F, 2.3F, 8.8F, 2.3F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t3_4 = p_t3_3.addChild("t3_4", ModelPartBuilder.create().uv(142, 39)
                .cuboid(-0.9F, -0.4F, -0.9F, 1.8F, 7.8F, 1.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t3_5 = p_t3_4.addChild("t3_5", ModelPartBuilder.create().uv(272, 39)
                .cuboid(-0.65F, -0.4F, -0.65F, 1.3F, 6.8F, 1.3F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t3_5.addChild("t3_6", ModelPartBuilder.create().uv(448, 39)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t4_0 = root.addChild("t4_0", ModelPartBuilder.create().uv(836, 26)
                .cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 8.8F, 3.0F),
                ModelTransform.of(4.875F, -20.0F, -0.7566F, 0.732F, 1.795F, -0.12F));
        ModelPartData p_t4_1 = p_t4_0.addChild("t4_1", ModelPartBuilder.create().uv(848, 26)
                .cuboid(-1.317F, -0.4F, -1.317F, 2.633F, 8.8F, 2.633F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t4_2 = p_t4_1.addChild("t4_2", ModelPartBuilder.create().uv(292, 26)
                .cuboid(-1.133F, -0.4F, -1.133F, 2.267F, 9.8F, 2.267F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t4_3 = p_t4_2.addChild("t4_3", ModelPartBuilder.create().uv(8, 39)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 8.8F, 1.9F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t4_4 = p_t4_3.addChild("t4_4", ModelPartBuilder.create().uv(150, 39)
                .cuboid(-0.7667F, -0.4F, -0.7667F, 1.533F, 7.8F, 1.533F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t4_5 = p_t4_4.addChild("t4_5", ModelPartBuilder.create().uv(280, 39)
                .cuboid(-0.5833F, -0.4F, -0.5833F, 1.167F, 6.8F, 1.167F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t4_5.addChild("t4_6", ModelPartBuilder.create().uv(452, 39)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t5_0 = root.addChild("t5_0", ModelPartBuilder.create().uv(304, 26)
                .cuboid(-1.9F, -0.4F, -1.9F, 3.8F, 8.8F, 3.8F),
                ModelTransform.of(3.909F, -20.0F, -2.12F, 0.864F, 2.244F, -0.12F));
        ModelPartData p_t5_1 = p_t5_0.addChild("t5_1", ModelPartBuilder.create().uv(320, 26)
                .cuboid(-1.65F, -0.4F, -1.65F, 3.3F, 8.8F, 3.3F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t5_2 = p_t5_1.addChild("t5_2", ModelPartBuilder.create().uv(336, 26)
                .cuboid(-1.4F, -0.4F, -1.4F, 2.8F, 9.8F, 2.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t5_3 = p_t5_2.addChild("t5_3", ModelPartBuilder.create().uv(860, 26)
                .cuboid(-1.15F, -0.4F, -1.15F, 2.3F, 8.8F, 2.3F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t5_4 = p_t5_3.addChild("t5_4", ModelPartBuilder.create().uv(158, 39)
                .cuboid(-0.9F, -0.4F, -0.9F, 1.8F, 7.8F, 1.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t5_5 = p_t5_4.addChild("t5_5", ModelPartBuilder.create().uv(288, 39)
                .cuboid(-0.65F, -0.4F, -0.65F, 1.3F, 6.8F, 1.3F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t5_5.addChild("t5_6", ModelPartBuilder.create().uv(456, 39)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t6_0 = root.addChild("t6_0", ModelPartBuilder.create().uv(872, 26)
                .cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 8.8F, 3.0F),
                ModelTransform.of(2.169F, -20.0F, -3.063F, 0.6F, 2.693F, -0.12F));
        ModelPartData p_t6_1 = p_t6_0.addChild("t6_1", ModelPartBuilder.create().uv(884, 26)
                .cuboid(-1.317F, -0.4F, -1.317F, 2.633F, 8.8F, 2.633F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t6_2 = p_t6_1.addChild("t6_2", ModelPartBuilder.create().uv(348, 26)
                .cuboid(-1.133F, -0.4F, -1.133F, 2.267F, 9.8F, 2.267F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t6_3 = p_t6_2.addChild("t6_3", ModelPartBuilder.create().uv(16, 39)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 8.8F, 1.9F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t6_4 = p_t6_3.addChild("t6_4", ModelPartBuilder.create().uv(166, 39)
                .cuboid(-0.7667F, -0.4F, -0.7667F, 1.533F, 7.8F, 1.533F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t6_5 = p_t6_4.addChild("t6_5", ModelPartBuilder.create().uv(296, 39)
                .cuboid(-0.5833F, -0.4F, -0.5833F, 1.167F, 6.8F, 1.167F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t6_5.addChild("t6_6", ModelPartBuilder.create().uv(460, 39)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t7_0 = root.addChild("t7_0", ModelPartBuilder.create().uv(360, 26)
                .cuboid(-1.9F, -0.4F, -1.9F, 3.8F, 8.8F, 3.8F),
                ModelTransform.of(6.123e-16F, -20.0F, -3.4F, 0.732F, 3.142F, -0.12F));
        ModelPartData p_t7_1 = p_t7_0.addChild("t7_1", ModelPartBuilder.create().uv(376, 26)
                .cuboid(-1.65F, -0.4F, -1.65F, 3.3F, 8.8F, 3.3F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t7_2 = p_t7_1.addChild("t7_2", ModelPartBuilder.create().uv(392, 26)
                .cuboid(-1.4F, -0.4F, -1.4F, 2.8F, 9.8F, 2.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t7_3 = p_t7_2.addChild("t7_3", ModelPartBuilder.create().uv(896, 26)
                .cuboid(-1.15F, -0.4F, -1.15F, 2.3F, 8.8F, 2.3F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t7_4 = p_t7_3.addChild("t7_4", ModelPartBuilder.create().uv(174, 39)
                .cuboid(-0.9F, -0.4F, -0.9F, 1.8F, 7.8F, 1.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t7_5 = p_t7_4.addChild("t7_5", ModelPartBuilder.create().uv(304, 39)
                .cuboid(-0.65F, -0.4F, -0.65F, 1.3F, 6.8F, 1.3F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t7_5.addChild("t7_6", ModelPartBuilder.create().uv(464, 39)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t8_0 = root.addChild("t8_0", ModelPartBuilder.create().uv(908, 26)
                .cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 8.8F, 3.0F),
                ModelTransform.of(-2.169F, -20.0F, -3.063F, 0.864F, 3.59F, -0.12F));
        ModelPartData p_t8_1 = p_t8_0.addChild("t8_1", ModelPartBuilder.create().uv(920, 26)
                .cuboid(-1.317F, -0.4F, -1.317F, 2.633F, 8.8F, 2.633F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t8_2 = p_t8_1.addChild("t8_2", ModelPartBuilder.create().uv(404, 26)
                .cuboid(-1.133F, -0.4F, -1.133F, 2.267F, 9.8F, 2.267F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t8_3 = p_t8_2.addChild("t8_3", ModelPartBuilder.create().uv(24, 39)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 8.8F, 1.9F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t8_4 = p_t8_3.addChild("t8_4", ModelPartBuilder.create().uv(182, 39)
                .cuboid(-0.7667F, -0.4F, -0.7667F, 1.533F, 7.8F, 1.533F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t8_5 = p_t8_4.addChild("t8_5", ModelPartBuilder.create().uv(312, 39)
                .cuboid(-0.5833F, -0.4F, -0.5833F, 1.167F, 6.8F, 1.167F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t8_5.addChild("t8_6", ModelPartBuilder.create().uv(468, 39)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t9_0 = root.addChild("t9_0", ModelPartBuilder.create().uv(416, 26)
                .cuboid(-1.9F, -0.4F, -1.9F, 3.8F, 8.8F, 3.8F),
                ModelTransform.of(-3.909F, -20.0F, -2.12F, 0.6F, 4.039F, -0.12F));
        ModelPartData p_t9_1 = p_t9_0.addChild("t9_1", ModelPartBuilder.create().uv(432, 26)
                .cuboid(-1.65F, -0.4F, -1.65F, 3.3F, 8.8F, 3.3F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t9_2 = p_t9_1.addChild("t9_2", ModelPartBuilder.create().uv(448, 26)
                .cuboid(-1.4F, -0.4F, -1.4F, 2.8F, 9.8F, 2.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t9_3 = p_t9_2.addChild("t9_3", ModelPartBuilder.create().uv(932, 26)
                .cuboid(-1.15F, -0.4F, -1.15F, 2.3F, 8.8F, 2.3F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t9_4 = p_t9_3.addChild("t9_4", ModelPartBuilder.create().uv(190, 39)
                .cuboid(-0.9F, -0.4F, -0.9F, 1.8F, 7.8F, 1.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t9_5 = p_t9_4.addChild("t9_5", ModelPartBuilder.create().uv(320, 39)
                .cuboid(-0.65F, -0.4F, -0.65F, 1.3F, 6.8F, 1.3F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t9_5.addChild("t9_6", ModelPartBuilder.create().uv(472, 39)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t10_0 = root.addChild("t10_0", ModelPartBuilder.create().uv(944, 26)
                .cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 8.8F, 3.0F),
                ModelTransform.of(-4.875F, -20.0F, -0.7566F, 0.732F, 4.488F, -0.12F));
        ModelPartData p_t10_1 = p_t10_0.addChild("t10_1", ModelPartBuilder.create().uv(956, 26)
                .cuboid(-1.317F, -0.4F, -1.317F, 2.633F, 8.8F, 2.633F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t10_2 = p_t10_1.addChild("t10_2", ModelPartBuilder.create().uv(460, 26)
                .cuboid(-1.133F, -0.4F, -1.133F, 2.267F, 9.8F, 2.267F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t10_3 = p_t10_2.addChild("t10_3", ModelPartBuilder.create().uv(32, 39)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 8.8F, 1.9F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t10_4 = p_t10_3.addChild("t10_4", ModelPartBuilder.create().uv(198, 39)
                .cuboid(-0.7667F, -0.4F, -0.7667F, 1.533F, 7.8F, 1.533F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t10_5 = p_t10_4.addChild("t10_5", ModelPartBuilder.create().uv(328, 39)
                .cuboid(-0.5833F, -0.4F, -0.5833F, 1.167F, 6.8F, 1.167F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t10_5.addChild("t10_6", ModelPartBuilder.create().uv(476, 39)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t11_0 = root.addChild("t11_0", ModelPartBuilder.create().uv(472, 26)
                .cuboid(-1.9F, -0.4F, -1.9F, 3.8F, 8.8F, 3.8F),
                ModelTransform.of(-4.875F, -20.0F, 0.7566F, 0.864F, 4.937F, -0.12F));
        ModelPartData p_t11_1 = p_t11_0.addChild("t11_1", ModelPartBuilder.create().uv(488, 26)
                .cuboid(-1.65F, -0.4F, -1.65F, 3.3F, 8.8F, 3.3F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t11_2 = p_t11_1.addChild("t11_2", ModelPartBuilder.create().uv(504, 26)
                .cuboid(-1.4F, -0.4F, -1.4F, 2.8F, 9.8F, 2.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t11_3 = p_t11_2.addChild("t11_3", ModelPartBuilder.create().uv(968, 26)
                .cuboid(-1.15F, -0.4F, -1.15F, 2.3F, 8.8F, 2.3F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t11_4 = p_t11_3.addChild("t11_4", ModelPartBuilder.create().uv(206, 39)
                .cuboid(-0.9F, -0.4F, -0.9F, 1.8F, 7.8F, 1.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t11_5 = p_t11_4.addChild("t11_5", ModelPartBuilder.create().uv(336, 39)
                .cuboid(-0.65F, -0.4F, -0.65F, 1.3F, 6.8F, 1.3F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t11_5.addChild("t11_6", ModelPartBuilder.create().uv(480, 39)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t12_0 = root.addChild("t12_0", ModelPartBuilder.create().uv(980, 26)
                .cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 8.8F, 3.0F),
                ModelTransform.of(-3.909F, -20.0F, 2.12F, 0.6F, 5.386F, -0.12F));
        ModelPartData p_t12_1 = p_t12_0.addChild("t12_1", ModelPartBuilder.create().uv(992, 26)
                .cuboid(-1.317F, -0.4F, -1.317F, 2.633F, 8.8F, 2.633F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t12_2 = p_t12_1.addChild("t12_2", ModelPartBuilder.create().uv(516, 26)
                .cuboid(-1.133F, -0.4F, -1.133F, 2.267F, 9.8F, 2.267F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t12_3 = p_t12_2.addChild("t12_3", ModelPartBuilder.create().uv(40, 39)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 8.8F, 1.9F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t12_4 = p_t12_3.addChild("t12_4", ModelPartBuilder.create().uv(214, 39)
                .cuboid(-0.7667F, -0.4F, -0.7667F, 1.533F, 7.8F, 1.533F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t12_5 = p_t12_4.addChild("t12_5", ModelPartBuilder.create().uv(344, 39)
                .cuboid(-0.5833F, -0.4F, -0.5833F, 1.167F, 6.8F, 1.167F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t12_5.addChild("t12_6", ModelPartBuilder.create().uv(484, 39)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t13_0 = root.addChild("t13_0", ModelPartBuilder.create().uv(528, 26)
                .cuboid(-1.9F, -0.4F, -1.9F, 3.8F, 8.8F, 3.8F),
                ModelTransform.of(-2.169F, -20.0F, 3.063F, 0.732F, 5.834F, -0.12F));
        ModelPartData p_t13_1 = p_t13_0.addChild("t13_1", ModelPartBuilder.create().uv(544, 26)
                .cuboid(-1.65F, -0.4F, -1.65F, 3.3F, 8.8F, 3.3F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t13_2 = p_t13_1.addChild("t13_2", ModelPartBuilder.create().uv(560, 26)
                .cuboid(-1.4F, -0.4F, -1.4F, 2.8F, 9.8F, 2.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t13_3 = p_t13_2.addChild("t13_3", ModelPartBuilder.create().uv(1004, 26)
                .cuboid(-1.15F, -0.4F, -1.15F, 2.3F, 8.8F, 2.3F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t13_4 = p_t13_3.addChild("t13_4", ModelPartBuilder.create().uv(222, 39)
                .cuboid(-0.9F, -0.4F, -0.9F, 1.8F, 7.8F, 1.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t13_5 = p_t13_4.addChild("t13_5", ModelPartBuilder.create().uv(352, 39)
                .cuboid(-0.65F, -0.4F, -0.65F, 1.3F, 6.8F, 1.3F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t13_5.addChild("t13_6", ModelPartBuilder.create().uv(488, 39)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        return TexturedModelData.of(data, 1024, 1024);
    }
    public static TexturedModelData maroon() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(280, 0)
                .cuboid(-6.0F, -13.0F, -6.0F, 12.0F, 13.0F, 12.0F),
                ModelTransform.pivot(0.0F, -24.0F, 0.0F));
        p_head.addChild("nariz", ModelPartBuilder.create().uv(538, 44)
                .cuboid(-1.0F, -7.6F, -7.2F, 2.0F, 4.6F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("topete", ModelPartBuilder.create().uv(852, 0)
                .cuboid(-6.4F, -14.6F, -6.4F, 12.8F, 2.4F, 12.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("body", ModelPartBuilder.create().uv(88, 0)
                .cuboid(-8.0F, -24.0F, -4.0F, 16.0F, 24.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("cinto", ModelPartBuilder.create().uv(66, 44)
                .cuboid(-8.4F, -8.6F, -4.5F, 16.8F, 3.6F, 9.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("fivela", ModelPartBuilder.create().uv(610, 44)
                .cuboid(-2.6F, -9.0F, -5.2F, 5.2F, 4.4F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("faixa", ModelPartBuilder.create().uv(924, 0)
                .cuboid(1.6F, -5.4F, -4.8F, 3.4F, 13.0F, 0.7F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("colete0", ModelPartBuilder.create().uv(720, 44)
                .cuboid(-0.7F, -20.0F, -4.7F, 1.4F, 1.4F, 0.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("colete1", ModelPartBuilder.create().uv(726, 44)
                .cuboid(-0.7F, -17.4F, -4.7F, 1.4F, 1.4F, 0.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("colete2", ModelPartBuilder.create().uv(732, 44)
                .cuboid(-0.7F, -14.8F, -4.7F, 1.4F, 1.4F, 0.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("colete3", ModelPartBuilder.create().uv(738, 44)
                .cuboid(-0.7F, -12.2F, -4.7F, 1.4F, 1.4F, 0.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("colete4", ModelPartBuilder.create().uv(744, 44)
                .cuboid(-0.7F, -9.6F, -4.7F, 1.4F, 1.4F, 0.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(168, 0)
                .cuboid(-3.2F, -2.0F, -3.2F, 6.4F, 20.0F, 6.4F),
                ModelTransform.of(-11.0F, -22.0F, 0.0F, 0.0F, 0.0F, 0.06F));
        p_right_arm.addChild("right_dragona", ModelPartBuilder.create().uv(118, 44)
                .cuboid(-3.8F, -3.0F, -3.8F, 7.6F, 2.2F, 7.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("right_punho", ModelPartBuilder.create().uv(934, 0)
                .cuboid(-3.8F, 14.0F, -3.8F, 7.6F, 6.0F, 7.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("right_mao", ModelPartBuilder.create().uv(150, 44)
                .cuboid(-2.4F, 20.0F, -2.4F, 4.8F, 5.4F, 4.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_right_leg = root.addChild("right_leg", ModelPartBuilder.create().uv(196, 0)
                .cuboid(-3.4F, 0.0F, -3.4F, 6.8F, 20.0F, 6.8F),
                ModelTransform.pivot(-3.8F, 0.0F, 0.0F));
        p_right_leg.addChild("right_bota", ModelPartBuilder.create().uv(966, 0)
                .cuboid(-3.8F, 19.0F, -4.4F, 7.6F, 5.0F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("aba_right", ModelPartBuilder.create().uv(136, 0)
                .cuboid(-2.8F, 0.0F, -0.6F, 5.6F, 30.0F, 1.2F),
                ModelTransform.of(-5.8F, -24.0F, -4.8F, -0.02F, 0.0F, 0.04F));
        root.addChild("flanco_right", ModelPartBuilder.create().uv(40, 0)
                .cuboid(-0.6F, 0.0F, -4.4F, 1.2F, 30.0F, 9.4F),
                ModelTransform.of(-8.6F, -10.0F, 0.0F, 0.0F, 0.0F, 0.08F));
        root.addChild("lapela_right", ModelPartBuilder.create().uv(904, 0)
                .cuboid(-2.0F, 0.0F, -0.5F, 4.0F, 14.0F, 1.0F),
                ModelTransform.of(-5.4F, -24.4F, -5.3F, 0.0F, 0.0F, -0.22F));
        root.addChild("gola_right", ModelPartBuilder.create().uv(808, 0)
                .cuboid(-0.8F, -7.0F, -4.0F, 1.6F, 8.0F, 8.4F),
                ModelTransform.of(-7.2F, -23.0F, 0.6F, 0.0F, 0.0F, -0.28F));
        root.addChild("botao_right0", ModelPartBuilder.create().uv(624, 44)
                .cuboid(-1.0F, -1.0F, -0.7F, 2.0F, 2.0F, 1.4F),
                ModelTransform.pivot(-6.2F, -20.0F, -5.9F));
        root.addChild("botao_right1", ModelPartBuilder.create().uv(632, 44)
                .cuboid(-1.0F, -1.0F, -0.7F, 2.0F, 2.0F, 1.4F),
                ModelTransform.pivot(-6.2F, -15.8F, -5.9F));
        root.addChild("botao_right2", ModelPartBuilder.create().uv(640, 44)
                .cuboid(-1.0F, -1.0F, -0.7F, 2.0F, 2.0F, 1.4F),
                ModelTransform.pivot(-6.2F, -11.6F, -5.9F));
        root.addChild("botao_right3", ModelPartBuilder.create().uv(648, 44)
                .cuboid(-1.0F, -1.0F, -0.7F, 2.0F, 2.0F, 1.4F),
                ModelTransform.pivot(-6.2F, -7.4F, -5.9F));
        root.addChild("botao_right4", ModelPartBuilder.create().uv(656, 44)
                .cuboid(-1.0F, -1.0F, -0.7F, 2.0F, 2.0F, 1.4F),
                ModelTransform.pivot(-6.2F, -3.2F, -5.9F));
        root.addChild("botao_right5", ModelPartBuilder.create().uv(664, 44)
                .cuboid(-1.0F, -1.0F, -0.7F, 2.0F, 2.0F, 1.4F),
                ModelTransform.pivot(-6.2F, 1.0F, -5.9F));
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(224, 0)
                .cuboid(-3.2F, -2.0F, -3.2F, 6.4F, 20.0F, 6.4F),
                ModelTransform.of(11.0F, -22.0F, 0.0F, 0.0F, 0.0F, -0.06F));
        p_left_arm.addChild("left_dragona", ModelPartBuilder.create().uv(170, 44)
                .cuboid(-3.8F, -3.0F, -3.8F, 7.6F, 2.2F, 7.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_left_arm.addChild("left_punho", ModelPartBuilder.create().uv(0, 44)
                .cuboid(-3.8F, 14.0F, -3.8F, 7.6F, 6.0F, 7.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_left_arm.addChild("left_mao", ModelPartBuilder.create().uv(202, 44)
                .cuboid(-2.4F, 20.0F, -2.4F, 4.8F, 5.4F, 4.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_left_leg = root.addChild("left_leg", ModelPartBuilder.create().uv(252, 0)
                .cuboid(-3.4F, 0.0F, -3.4F, 6.8F, 20.0F, 6.8F),
                ModelTransform.pivot(3.8F, 0.0F, 0.0F));
        p_left_leg.addChild("left_bota", ModelPartBuilder.create().uv(32, 44)
                .cuboid(-3.8F, 19.0F, -4.4F, 7.6F, 5.0F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("aba_left", ModelPartBuilder.create().uv(152, 0)
                .cuboid(-2.8F, 0.0F, -0.6F, 5.6F, 30.0F, 1.2F),
                ModelTransform.of(5.8F, -24.0F, -4.8F, -0.02F, 0.0F, -0.04F));
        root.addChild("flanco_left", ModelPartBuilder.create().uv(64, 0)
                .cuboid(-0.6F, 0.0F, -4.4F, 1.2F, 30.0F, 9.4F),
                ModelTransform.of(8.6F, -10.0F, 0.0F, 0.0F, 0.0F, -0.08F));
        root.addChild("lapela_left", ModelPartBuilder.create().uv(914, 0)
                .cuboid(-2.0F, 0.0F, -0.5F, 4.0F, 14.0F, 1.0F),
                ModelTransform.of(5.4F, -24.4F, -5.3F, 0.0F, 0.0F, 0.22F));
        root.addChild("gola_left", ModelPartBuilder.create().uv(830, 0)
                .cuboid(-0.8F, -7.0F, -4.0F, 1.6F, 8.0F, 8.4F),
                ModelTransform.of(7.2F, -23.0F, 0.6F, 0.0F, 0.0F, 0.28F));
        root.addChild("botao_left0", ModelPartBuilder.create().uv(672, 44)
                .cuboid(-1.0F, -1.0F, -0.7F, 2.0F, 2.0F, 1.4F),
                ModelTransform.pivot(6.2F, -20.0F, -5.9F));
        root.addChild("botao_left1", ModelPartBuilder.create().uv(680, 44)
                .cuboid(-1.0F, -1.0F, -0.7F, 2.0F, 2.0F, 1.4F),
                ModelTransform.pivot(6.2F, -15.8F, -5.9F));
        root.addChild("botao_left2", ModelPartBuilder.create().uv(688, 44)
                .cuboid(-1.0F, -1.0F, -0.7F, 2.0F, 2.0F, 1.4F),
                ModelTransform.pivot(6.2F, -11.6F, -5.9F));
        root.addChild("botao_left3", ModelPartBuilder.create().uv(696, 44)
                .cuboid(-1.0F, -1.0F, -0.7F, 2.0F, 2.0F, 1.4F),
                ModelTransform.pivot(6.2F, -7.4F, -5.9F));
        root.addChild("botao_left4", ModelPartBuilder.create().uv(704, 44)
                .cuboid(-1.0F, -1.0F, -0.7F, 2.0F, 2.0F, 1.4F),
                ModelTransform.pivot(6.2F, -3.2F, -5.9F));
        root.addChild("botao_left5", ModelPartBuilder.create().uv(712, 44)
                .cuboid(-1.0F, -1.0F, -0.7F, 2.0F, 2.0F, 1.4F),
                ModelTransform.pivot(6.2F, 1.0F, -5.9F));
        root.addChild("costas", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-9.0F, -23.0F, 4.0F, 18.0F, 42.0F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_h0_0 = root.addChild("h0_0", ModelPartBuilder.create().uv(238, 44)
                .cuboid(-1.1F, -0.4F, -0.66F, 2.2F, 7.8F, 1.32F),
                ModelTransform.of(-6.75F, -34.5F, 2.0F, 0.1F, 0.0F, 0.17F));
        ModelPartData p_h0_1 = p_h0_0.addChild("h0_1", ModelPartBuilder.create().uv(358, 44)
                .cuboid(-0.8167F, -0.4F, -0.49F, 1.633F, 7.8F, 0.98F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.03F, 0.0F, -0.2F));
        ModelPartData p_h0_2 = p_h0_1.addChild("h0_2", ModelPartBuilder.create().uv(458, 44)
                .cuboid(-0.5333F, -0.4F, -0.32F, 1.067F, 6.8F, 0.64F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, -0.04F, 0.0F, 0.17F));
        p_h0_2.addChild("h0_3", ModelPartBuilder.create().uv(546, 44)
                .cuboid(-0.25F, -0.4F, -0.15F, 0.5F, 5.8F, 0.3F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.02F, 0.0F, -0.2F));
        ModelPartData p_h1_0 = root.addChild("h1_0", ModelPartBuilder.create().uv(248, 44)
                .cuboid(-1.1F, -0.4F, -0.66F, 2.2F, 7.8F, 1.32F),
                ModelTransform.of(-5.712F, -34.73F, 2.454F, 0.1F, 0.0F, 0.1438F));
        ModelPartData p_h1_1 = p_h1_0.addChild("h1_1", ModelPartBuilder.create().uv(364, 44)
                .cuboid(-0.8167F, -0.4F, -0.49F, 1.633F, 7.8F, 0.98F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.03F, 0.0F, 0.2F));
        ModelPartData p_h1_2 = p_h1_1.addChild("h1_2", ModelPartBuilder.create().uv(464, 44)
                .cuboid(-0.5333F, -0.4F, -0.32F, 1.067F, 6.8F, 0.64F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, -0.04F, 0.0F, -0.17F));
        p_h1_2.addChild("h1_3", ModelPartBuilder.create().uv(550, 44)
                .cuboid(-0.25F, -0.4F, -0.15F, 0.5F, 5.8F, 0.3F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.02F, 0.0F, 0.2F));
        ModelPartData p_h2_0 = root.addChild("h2_0", ModelPartBuilder.create().uv(370, 44)
                .cuboid(-0.4F, -0.4F, -0.24F, 0.8F, 7.8F, 0.48F),
                ModelTransform.of(-4.673F, -34.96F, 5.433F, 0.1F, 0.0F, 0.1177F));
        ModelPartData p_h2_1 = p_h2_0.addChild("h2_1", ModelPartBuilder.create().uv(374, 44)
                .cuboid(-0.35F, -0.4F, -0.21F, 0.7F, 7.8F, 0.42F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.03F, 0.0F, -0.2F));
        ModelPartData p_h2_2 = p_h2_1.addChild("h2_2", ModelPartBuilder.create().uv(470, 44)
                .cuboid(-0.3F, -0.4F, -0.18F, 0.6F, 6.8F, 0.36F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, -0.04F, 0.0F, 0.17F));
        p_h2_2.addChild("h2_3", ModelPartBuilder.create().uv(554, 44)
                .cuboid(-0.25F, -0.4F, -0.15F, 0.5F, 5.8F, 0.3F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.02F, 0.0F, -0.2F));
        ModelPartData p_h3_0 = root.addChild("h3_0", ModelPartBuilder.create().uv(258, 44)
                .cuboid(-1.1F, -0.4F, -0.66F, 2.2F, 7.8F, 1.32F),
                ModelTransform.of(-3.635F, -35.19F, 5.736F, 0.1F, 0.0F, 0.09154F));
        ModelPartData p_h3_1 = p_h3_0.addChild("h3_1", ModelPartBuilder.create().uv(378, 44)
                .cuboid(-0.8167F, -0.4F, -0.49F, 1.633F, 7.8F, 0.98F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.03F, 0.0F, 0.2F));
        ModelPartData p_h3_2 = p_h3_1.addChild("h3_2", ModelPartBuilder.create().uv(474, 44)
                .cuboid(-0.5333F, -0.4F, -0.32F, 1.067F, 6.8F, 0.64F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, -0.04F, 0.0F, -0.17F));
        p_h3_2.addChild("h3_3", ModelPartBuilder.create().uv(558, 44)
                .cuboid(-0.25F, -0.4F, -0.15F, 0.5F, 5.8F, 0.3F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.02F, 0.0F, 0.2F));
        ModelPartData p_h4_0 = root.addChild("h4_0", ModelPartBuilder.create().uv(268, 44)
                .cuboid(-1.1F, -0.4F, -0.66F, 2.2F, 7.8F, 1.32F),
                ModelTransform.of(-2.596F, -35.42F, 5.963F, 0.1F, 0.0F, 0.06538F));
        ModelPartData p_h4_1 = p_h4_0.addChild("h4_1", ModelPartBuilder.create().uv(384, 44)
                .cuboid(-0.8167F, -0.4F, -0.49F, 1.633F, 7.8F, 0.98F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.03F, 0.0F, -0.2F));
        ModelPartData p_h4_2 = p_h4_1.addChild("h4_2", ModelPartBuilder.create().uv(480, 44)
                .cuboid(-0.5333F, -0.4F, -0.32F, 1.067F, 6.8F, 0.64F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, -0.04F, 0.0F, 0.17F));
        p_h4_2.addChild("h4_3", ModelPartBuilder.create().uv(562, 44)
                .cuboid(-0.25F, -0.4F, -0.15F, 0.5F, 5.8F, 0.3F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.02F, 0.0F, -0.2F));
        ModelPartData p_h5_0 = root.addChild("h5_0", ModelPartBuilder.create().uv(278, 44)
                .cuboid(-1.1F, -0.4F, -0.66F, 2.2F, 7.8F, 1.32F),
                ModelTransform.of(-1.558F, -35.65F, 6.115F, 0.1F, 0.0F, 0.03923F));
        ModelPartData p_h5_1 = p_h5_0.addChild("h5_1", ModelPartBuilder.create().uv(390, 44)
                .cuboid(-0.8167F, -0.4F, -0.49F, 1.633F, 7.8F, 0.98F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.03F, 0.0F, 0.2F));
        ModelPartData p_h5_2 = p_h5_1.addChild("h5_2", ModelPartBuilder.create().uv(486, 44)
                .cuboid(-0.5333F, -0.4F, -0.32F, 1.067F, 6.8F, 0.64F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, -0.04F, 0.0F, -0.17F));
        p_h5_2.addChild("h5_3", ModelPartBuilder.create().uv(566, 44)
                .cuboid(-0.25F, -0.4F, -0.15F, 0.5F, 5.8F, 0.3F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.02F, 0.0F, 0.2F));
        ModelPartData p_h6_0 = root.addChild("h6_0", ModelPartBuilder.create().uv(288, 44)
                .cuboid(-1.1F, -0.4F, -0.66F, 2.2F, 7.8F, 1.32F),
                ModelTransform.of(-0.5192F, -35.88F, 6.191F, 0.1F, 0.0F, 0.01308F));
        ModelPartData p_h6_1 = p_h6_0.addChild("h6_1", ModelPartBuilder.create().uv(396, 44)
                .cuboid(-0.8167F, -0.4F, -0.49F, 1.633F, 7.8F, 0.98F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.03F, 0.0F, -0.2F));
        ModelPartData p_h6_2 = p_h6_1.addChild("h6_2", ModelPartBuilder.create().uv(492, 44)
                .cuboid(-0.5333F, -0.4F, -0.32F, 1.067F, 6.8F, 0.64F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, -0.04F, 0.0F, 0.17F));
        p_h6_2.addChild("h6_3", ModelPartBuilder.create().uv(570, 44)
                .cuboid(-0.25F, -0.4F, -0.15F, 0.5F, 5.8F, 0.3F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.02F, 0.0F, -0.2F));
        ModelPartData p_h7_0 = root.addChild("h7_0", ModelPartBuilder.create().uv(298, 44)
                .cuboid(-1.1F, -0.4F, -0.66F, 2.2F, 7.8F, 1.32F),
                ModelTransform.of(0.5192F, -35.88F, 6.191F, 0.1F, 0.0F, -0.01308F));
        ModelPartData p_h7_1 = p_h7_0.addChild("h7_1", ModelPartBuilder.create().uv(402, 44)
                .cuboid(-0.8167F, -0.4F, -0.49F, 1.633F, 7.8F, 0.98F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.03F, 0.0F, 0.2F));
        ModelPartData p_h7_2 = p_h7_1.addChild("h7_2", ModelPartBuilder.create().uv(498, 44)
                .cuboid(-0.5333F, -0.4F, -0.32F, 1.067F, 6.8F, 0.64F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, -0.04F, 0.0F, -0.17F));
        p_h7_2.addChild("h7_3", ModelPartBuilder.create().uv(574, 44)
                .cuboid(-0.25F, -0.4F, -0.15F, 0.5F, 5.8F, 0.3F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.02F, 0.0F, 0.2F));
        ModelPartData p_h8_0 = root.addChild("h8_0", ModelPartBuilder.create().uv(308, 44)
                .cuboid(-1.1F, -0.4F, -0.66F, 2.2F, 7.8F, 1.32F),
                ModelTransform.of(1.558F, -35.65F, 6.115F, 0.1F, 0.0F, -0.03923F));
        ModelPartData p_h8_1 = p_h8_0.addChild("h8_1", ModelPartBuilder.create().uv(408, 44)
                .cuboid(-0.8167F, -0.4F, -0.49F, 1.633F, 7.8F, 0.98F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.03F, 0.0F, -0.2F));
        ModelPartData p_h8_2 = p_h8_1.addChild("h8_2", ModelPartBuilder.create().uv(504, 44)
                .cuboid(-0.5333F, -0.4F, -0.32F, 1.067F, 6.8F, 0.64F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, -0.04F, 0.0F, 0.17F));
        p_h8_2.addChild("h8_3", ModelPartBuilder.create().uv(578, 44)
                .cuboid(-0.25F, -0.4F, -0.15F, 0.5F, 5.8F, 0.3F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.02F, 0.0F, -0.2F));
        ModelPartData p_h9_0 = root.addChild("h9_0", ModelPartBuilder.create().uv(318, 44)
                .cuboid(-1.1F, -0.4F, -0.66F, 2.2F, 7.8F, 1.32F),
                ModelTransform.of(2.596F, -35.42F, 5.963F, 0.1F, 0.0F, -0.06538F));
        ModelPartData p_h9_1 = p_h9_0.addChild("h9_1", ModelPartBuilder.create().uv(414, 44)
                .cuboid(-0.8167F, -0.4F, -0.49F, 1.633F, 7.8F, 0.98F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.03F, 0.0F, 0.2F));
        ModelPartData p_h9_2 = p_h9_1.addChild("h9_2", ModelPartBuilder.create().uv(510, 44)
                .cuboid(-0.5333F, -0.4F, -0.32F, 1.067F, 6.8F, 0.64F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, -0.04F, 0.0F, -0.17F));
        p_h9_2.addChild("h9_3", ModelPartBuilder.create().uv(582, 44)
                .cuboid(-0.25F, -0.4F, -0.15F, 0.5F, 5.8F, 0.3F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.02F, 0.0F, 0.2F));
        ModelPartData p_h10_0 = root.addChild("h10_0", ModelPartBuilder.create().uv(328, 44)
                .cuboid(-1.1F, -0.4F, -0.66F, 2.2F, 7.8F, 1.32F),
                ModelTransform.of(3.635F, -35.19F, 5.736F, 0.1F, 0.0F, -0.09154F));
        ModelPartData p_h10_1 = p_h10_0.addChild("h10_1", ModelPartBuilder.create().uv(420, 44)
                .cuboid(-0.8167F, -0.4F, -0.49F, 1.633F, 7.8F, 0.98F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.03F, 0.0F, -0.2F));
        ModelPartData p_h10_2 = p_h10_1.addChild("h10_2", ModelPartBuilder.create().uv(516, 44)
                .cuboid(-0.5333F, -0.4F, -0.32F, 1.067F, 6.8F, 0.64F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, -0.04F, 0.0F, 0.17F));
        p_h10_2.addChild("h10_3", ModelPartBuilder.create().uv(586, 44)
                .cuboid(-0.25F, -0.4F, -0.15F, 0.5F, 5.8F, 0.3F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.02F, 0.0F, -0.2F));
        ModelPartData p_h11_0 = root.addChild("h11_0", ModelPartBuilder.create().uv(426, 44)
                .cuboid(-0.4F, -0.4F, -0.24F, 0.8F, 7.8F, 0.48F),
                ModelTransform.of(4.673F, -34.96F, 5.433F, 0.1F, 0.0F, -0.1177F));
        ModelPartData p_h11_1 = p_h11_0.addChild("h11_1", ModelPartBuilder.create().uv(430, 44)
                .cuboid(-0.35F, -0.4F, -0.21F, 0.7F, 7.8F, 0.42F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.03F, 0.0F, 0.2F));
        ModelPartData p_h11_2 = p_h11_1.addChild("h11_2", ModelPartBuilder.create().uv(522, 44)
                .cuboid(-0.3F, -0.4F, -0.18F, 0.6F, 6.8F, 0.36F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, -0.04F, 0.0F, -0.17F));
        p_h11_2.addChild("h11_3", ModelPartBuilder.create().uv(590, 44)
                .cuboid(-0.25F, -0.4F, -0.15F, 0.5F, 5.8F, 0.3F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.02F, 0.0F, 0.2F));
        ModelPartData p_h12_0 = root.addChild("h12_0", ModelPartBuilder.create().uv(338, 44)
                .cuboid(-1.1F, -0.4F, -0.66F, 2.2F, 7.8F, 1.32F),
                ModelTransform.of(5.712F, -34.73F, 2.454F, 0.1F, 0.0F, -0.1438F));
        ModelPartData p_h12_1 = p_h12_0.addChild("h12_1", ModelPartBuilder.create().uv(434, 44)
                .cuboid(-0.8167F, -0.4F, -0.49F, 1.633F, 7.8F, 0.98F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.03F, 0.0F, -0.2F));
        ModelPartData p_h12_2 = p_h12_1.addChild("h12_2", ModelPartBuilder.create().uv(526, 44)
                .cuboid(-0.5333F, -0.4F, -0.32F, 1.067F, 6.8F, 0.64F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, -0.04F, 0.0F, 0.17F));
        p_h12_2.addChild("h12_3", ModelPartBuilder.create().uv(594, 44)
                .cuboid(-0.25F, -0.4F, -0.15F, 0.5F, 5.8F, 0.3F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.02F, 0.0F, -0.2F));
        ModelPartData p_h13_0 = root.addChild("h13_0", ModelPartBuilder.create().uv(348, 44)
                .cuboid(-1.1F, -0.4F, -0.66F, 2.2F, 7.8F, 1.32F),
                ModelTransform.of(6.75F, -34.5F, 2.0F, 0.1F, 0.0F, -0.17F));
        ModelPartData p_h13_1 = p_h13_0.addChild("h13_1", ModelPartBuilder.create().uv(440, 44)
                .cuboid(-0.8167F, -0.4F, -0.49F, 1.633F, 7.8F, 0.98F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.03F, 0.0F, 0.2F));
        ModelPartData p_h13_2 = p_h13_1.addChild("h13_2", ModelPartBuilder.create().uv(532, 44)
                .cuboid(-0.5333F, -0.4F, -0.32F, 1.067F, 6.8F, 0.64F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, -0.04F, 0.0F, -0.17F));
        p_h13_2.addChild("h13_3", ModelPartBuilder.create().uv(598, 44)
                .cuboid(-0.25F, -0.4F, -0.15F, 0.5F, 5.8F, 0.3F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.02F, 0.0F, 0.2F));
        ModelPartData p_franja0_0 = root.addChild("franja0_0", ModelPartBuilder.create().uv(222, 44)
                .cuboid(-0.95F, -0.4F, -0.76F, 1.9F, 8.8F, 1.52F),
                ModelTransform.of(-6.6F, -35.0F, -3.0F, 0.05F, 0.0F, -0.0F));
        ModelPartData p_franja0_1 = p_franja0_0.addChild("franja0_1", ModelPartBuilder.create().uv(446, 44)
                .cuboid(-0.625F, -0.4F, -0.5F, 1.25F, 7.8F, 1.0F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.02F, 0.0F, 0.0F));
        p_franja0_1.addChild("franja0_2", ModelPartBuilder.create().uv(602, 44)
                .cuboid(-0.3F, -0.4F, -0.24F, 0.6F, 5.8F, 0.48F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, -0.03F, 0.0F, -0.0F));
        ModelPartData p_franja1_0 = root.addChild("franja1_0", ModelPartBuilder.create().uv(230, 44)
                .cuboid(-0.95F, -0.4F, -0.76F, 1.9F, 8.8F, 1.52F),
                ModelTransform.of(6.6F, -35.0F, -3.0F, 0.05F, 0.0F, -0.0F));
        ModelPartData p_franja1_1 = p_franja1_0.addChild("franja1_1", ModelPartBuilder.create().uv(452, 44)
                .cuboid(-0.625F, -0.4F, -0.5F, 1.25F, 7.8F, 1.0F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.02F, 0.0F, 0.0F));
        p_franja1_1.addChild("franja1_2", ModelPartBuilder.create().uv(606, 44)
                .cuboid(-0.3F, -0.4F, -0.24F, 0.6F, 5.8F, 0.48F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, -0.03F, 0.0F, -0.0F));
        ModelPartData p_leg0_0 = root.addChild("leg0_0", ModelPartBuilder.create().uv(584, 0)
                .cuboid(-1.7F, -0.4F, -1.7F, 3.4F, 14.8F, 3.4F),
                ModelTransform.of(-3.4F, -14.0F, 4.4F, 2.25F, -0.75F, -0.1F));
        ModelPartData p_leg0_1 = p_leg0_0.addChild("leg0_1", ModelPartBuilder.create().uv(712, 0)
                .cuboid(-1.45F, -0.4F, -1.45F, 2.9F, 14.8F, 2.9F),
                ModelTransform.of(0.0F, 13.8F, 0.0F, -0.36F, 0.0F, 0.1F));
        ModelPartData p_leg0_2 = p_leg0_1.addChild("leg0_2", ModelPartBuilder.create().uv(488, 0)
                .cuboid(-1.2F, -0.4F, -1.2F, 2.4F, 16.8F, 2.4F),
                ModelTransform.of(0.0F, 13.8F, 0.0F, -0.52F, 0.0F, -0.1F));
        ModelPartData p_leg0_3 = p_leg0_2.addChild("leg0_3", ModelPartBuilder.create().uv(424, 0)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 18.8F, 1.9F),
                ModelTransform.of(0.0F, 15.8F, 0.0F, -0.52F, 0.0F, 0.1F));
        ModelPartData p_leg0_4 = p_leg0_3.addChild("leg0_4", ModelPartBuilder.create().uv(328, 0)
                .cuboid(-0.7F, -0.4F, -0.7F, 1.4F, 21.8F, 1.4F),
                ModelTransform.of(0.0F, 17.8F, 0.0F, -0.46F, 0.0F, -0.1F));
        p_leg0_4.addChild("leg0_5", ModelPartBuilder.create().uv(336, 0)
                .cuboid(-0.45F, -0.4F, -0.45F, 0.9F, 22.8F, 0.9F),
                ModelTransform.of(0.0F, 20.8F, 0.0F, -0.3F, 0.0F, 0.1F));
        ModelPartData p_leg1_0 = root.addChild("leg1_0", ModelPartBuilder.create().uv(600, 0)
                .cuboid(-1.7F, -0.4F, -1.7F, 3.4F, 14.8F, 3.4F),
                ModelTransform.of(-3.4F, -12.4F, 4.4F, 2.25F, -1.43F, -0.1F));
        ModelPartData p_leg1_1 = p_leg1_0.addChild("leg1_1", ModelPartBuilder.create().uv(724, 0)
                .cuboid(-1.45F, -0.4F, -1.45F, 2.9F, 14.8F, 2.9F),
                ModelTransform.of(0.0F, 13.8F, 0.0F, -0.36F, 0.0F, 0.1F));
        ModelPartData p_leg1_2 = p_leg1_1.addChild("leg1_2", ModelPartBuilder.create().uv(500, 0)
                .cuboid(-1.2F, -0.4F, -1.2F, 2.4F, 16.8F, 2.4F),
                ModelTransform.of(0.0F, 13.8F, 0.0F, -0.52F, 0.0F, -0.1F));
        ModelPartData p_leg1_3 = p_leg1_2.addChild("leg1_3", ModelPartBuilder.create().uv(432, 0)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 18.8F, 1.9F),
                ModelTransform.of(0.0F, 15.8F, 0.0F, -0.52F, 0.0F, 0.1F));
        ModelPartData p_leg1_4 = p_leg1_3.addChild("leg1_4", ModelPartBuilder.create().uv(340, 0)
                .cuboid(-0.7F, -0.4F, -0.7F, 1.4F, 21.8F, 1.4F),
                ModelTransform.of(0.0F, 17.8F, 0.0F, -0.46F, 0.0F, -0.1F));
        p_leg1_4.addChild("leg1_5", ModelPartBuilder.create().uv(348, 0)
                .cuboid(-0.45F, -0.4F, -0.45F, 0.9F, 22.8F, 0.9F),
                ModelTransform.of(0.0F, 20.8F, 0.0F, -0.3F, 0.0F, 0.1F));
        ModelPartData p_leg2_0 = root.addChild("leg2_0", ModelPartBuilder.create().uv(616, 0)
                .cuboid(-1.7F, -0.4F, -1.7F, 3.4F, 14.8F, 3.4F),
                ModelTransform.of(-3.4F, -10.8F, 4.4F, 2.25F, -2.11F, -0.1F));
        ModelPartData p_leg2_1 = p_leg2_0.addChild("leg2_1", ModelPartBuilder.create().uv(736, 0)
                .cuboid(-1.45F, -0.4F, -1.45F, 2.9F, 14.8F, 2.9F),
                ModelTransform.of(0.0F, 13.8F, 0.0F, -0.36F, 0.0F, 0.1F));
        ModelPartData p_leg2_2 = p_leg2_1.addChild("leg2_2", ModelPartBuilder.create().uv(512, 0)
                .cuboid(-1.2F, -0.4F, -1.2F, 2.4F, 16.8F, 2.4F),
                ModelTransform.of(0.0F, 13.8F, 0.0F, -0.52F, 0.0F, -0.1F));
        ModelPartData p_leg2_3 = p_leg2_2.addChild("leg2_3", ModelPartBuilder.create().uv(440, 0)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 18.8F, 1.9F),
                ModelTransform.of(0.0F, 15.8F, 0.0F, -0.52F, 0.0F, 0.1F));
        ModelPartData p_leg2_4 = p_leg2_3.addChild("leg2_4", ModelPartBuilder.create().uv(352, 0)
                .cuboid(-0.7F, -0.4F, -0.7F, 1.4F, 21.8F, 1.4F),
                ModelTransform.of(0.0F, 17.8F, 0.0F, -0.46F, 0.0F, -0.1F));
        p_leg2_4.addChild("leg2_5", ModelPartBuilder.create().uv(360, 0)
                .cuboid(-0.45F, -0.4F, -0.45F, 0.9F, 22.8F, 0.9F),
                ModelTransform.of(0.0F, 20.8F, 0.0F, -0.3F, 0.0F, 0.1F));
        ModelPartData p_leg3_0 = root.addChild("leg3_0", ModelPartBuilder.create().uv(632, 0)
                .cuboid(-1.7F, -0.4F, -1.7F, 3.4F, 14.8F, 3.4F),
                ModelTransform.of(-3.4F, -9.2F, 4.4F, 2.25F, -2.79F, -0.1F));
        ModelPartData p_leg3_1 = p_leg3_0.addChild("leg3_1", ModelPartBuilder.create().uv(748, 0)
                .cuboid(-1.45F, -0.4F, -1.45F, 2.9F, 14.8F, 2.9F),
                ModelTransform.of(0.0F, 13.8F, 0.0F, -0.36F, 0.0F, 0.1F));
        ModelPartData p_leg3_2 = p_leg3_1.addChild("leg3_2", ModelPartBuilder.create().uv(524, 0)
                .cuboid(-1.2F, -0.4F, -1.2F, 2.4F, 16.8F, 2.4F),
                ModelTransform.of(0.0F, 13.8F, 0.0F, -0.52F, 0.0F, -0.1F));
        ModelPartData p_leg3_3 = p_leg3_2.addChild("leg3_3", ModelPartBuilder.create().uv(448, 0)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 18.8F, 1.9F),
                ModelTransform.of(0.0F, 15.8F, 0.0F, -0.52F, 0.0F, 0.1F));
        ModelPartData p_leg3_4 = p_leg3_3.addChild("leg3_4", ModelPartBuilder.create().uv(364, 0)
                .cuboid(-0.7F, -0.4F, -0.7F, 1.4F, 21.8F, 1.4F),
                ModelTransform.of(0.0F, 17.8F, 0.0F, -0.46F, 0.0F, -0.1F));
        p_leg3_4.addChild("leg3_5", ModelPartBuilder.create().uv(372, 0)
                .cuboid(-0.45F, -0.4F, -0.45F, 0.9F, 22.8F, 0.9F),
                ModelTransform.of(0.0F, 20.8F, 0.0F, -0.3F, 0.0F, 0.1F));
        ModelPartData p_leg4_0 = root.addChild("leg4_0", ModelPartBuilder.create().uv(648, 0)
                .cuboid(-1.7F, -0.4F, -1.7F, 3.4F, 14.8F, 3.4F),
                ModelTransform.of(3.4F, -14.0F, 4.4F, 2.25F, 0.75F, -0.1F));
        ModelPartData p_leg4_1 = p_leg4_0.addChild("leg4_1", ModelPartBuilder.create().uv(760, 0)
                .cuboid(-1.45F, -0.4F, -1.45F, 2.9F, 14.8F, 2.9F),
                ModelTransform.of(0.0F, 13.8F, 0.0F, -0.36F, 0.0F, 0.1F));
        ModelPartData p_leg4_2 = p_leg4_1.addChild("leg4_2", ModelPartBuilder.create().uv(536, 0)
                .cuboid(-1.2F, -0.4F, -1.2F, 2.4F, 16.8F, 2.4F),
                ModelTransform.of(0.0F, 13.8F, 0.0F, -0.52F, 0.0F, -0.1F));
        ModelPartData p_leg4_3 = p_leg4_2.addChild("leg4_3", ModelPartBuilder.create().uv(456, 0)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 18.8F, 1.9F),
                ModelTransform.of(0.0F, 15.8F, 0.0F, -0.52F, 0.0F, 0.1F));
        ModelPartData p_leg4_4 = p_leg4_3.addChild("leg4_4", ModelPartBuilder.create().uv(376, 0)
                .cuboid(-0.7F, -0.4F, -0.7F, 1.4F, 21.8F, 1.4F),
                ModelTransform.of(0.0F, 17.8F, 0.0F, -0.46F, 0.0F, -0.1F));
        p_leg4_4.addChild("leg4_5", ModelPartBuilder.create().uv(384, 0)
                .cuboid(-0.45F, -0.4F, -0.45F, 0.9F, 22.8F, 0.9F),
                ModelTransform.of(0.0F, 20.8F, 0.0F, -0.3F, 0.0F, 0.1F));
        ModelPartData p_leg5_0 = root.addChild("leg5_0", ModelPartBuilder.create().uv(664, 0)
                .cuboid(-1.7F, -0.4F, -1.7F, 3.4F, 14.8F, 3.4F),
                ModelTransform.of(3.4F, -12.4F, 4.4F, 2.25F, 1.43F, -0.1F));
        ModelPartData p_leg5_1 = p_leg5_0.addChild("leg5_1", ModelPartBuilder.create().uv(772, 0)
                .cuboid(-1.45F, -0.4F, -1.45F, 2.9F, 14.8F, 2.9F),
                ModelTransform.of(0.0F, 13.8F, 0.0F, -0.36F, 0.0F, 0.1F));
        ModelPartData p_leg5_2 = p_leg5_1.addChild("leg5_2", ModelPartBuilder.create().uv(548, 0)
                .cuboid(-1.2F, -0.4F, -1.2F, 2.4F, 16.8F, 2.4F),
                ModelTransform.of(0.0F, 13.8F, 0.0F, -0.52F, 0.0F, -0.1F));
        ModelPartData p_leg5_3 = p_leg5_2.addChild("leg5_3", ModelPartBuilder.create().uv(464, 0)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 18.8F, 1.9F),
                ModelTransform.of(0.0F, 15.8F, 0.0F, -0.52F, 0.0F, 0.1F));
        ModelPartData p_leg5_4 = p_leg5_3.addChild("leg5_4", ModelPartBuilder.create().uv(388, 0)
                .cuboid(-0.7F, -0.4F, -0.7F, 1.4F, 21.8F, 1.4F),
                ModelTransform.of(0.0F, 17.8F, 0.0F, -0.46F, 0.0F, -0.1F));
        p_leg5_4.addChild("leg5_5", ModelPartBuilder.create().uv(396, 0)
                .cuboid(-0.45F, -0.4F, -0.45F, 0.9F, 22.8F, 0.9F),
                ModelTransform.of(0.0F, 20.8F, 0.0F, -0.3F, 0.0F, 0.1F));
        ModelPartData p_leg6_0 = root.addChild("leg6_0", ModelPartBuilder.create().uv(680, 0)
                .cuboid(-1.7F, -0.4F, -1.7F, 3.4F, 14.8F, 3.4F),
                ModelTransform.of(3.4F, -10.8F, 4.4F, 2.25F, 2.11F, -0.1F));
        ModelPartData p_leg6_1 = p_leg6_0.addChild("leg6_1", ModelPartBuilder.create().uv(784, 0)
                .cuboid(-1.45F, -0.4F, -1.45F, 2.9F, 14.8F, 2.9F),
                ModelTransform.of(0.0F, 13.8F, 0.0F, -0.36F, 0.0F, 0.1F));
        ModelPartData p_leg6_2 = p_leg6_1.addChild("leg6_2", ModelPartBuilder.create().uv(560, 0)
                .cuboid(-1.2F, -0.4F, -1.2F, 2.4F, 16.8F, 2.4F),
                ModelTransform.of(0.0F, 13.8F, 0.0F, -0.52F, 0.0F, -0.1F));
        ModelPartData p_leg6_3 = p_leg6_2.addChild("leg6_3", ModelPartBuilder.create().uv(472, 0)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 18.8F, 1.9F),
                ModelTransform.of(0.0F, 15.8F, 0.0F, -0.52F, 0.0F, 0.1F));
        ModelPartData p_leg6_4 = p_leg6_3.addChild("leg6_4", ModelPartBuilder.create().uv(400, 0)
                .cuboid(-0.7F, -0.4F, -0.7F, 1.4F, 21.8F, 1.4F),
                ModelTransform.of(0.0F, 17.8F, 0.0F, -0.46F, 0.0F, -0.1F));
        p_leg6_4.addChild("leg6_5", ModelPartBuilder.create().uv(408, 0)
                .cuboid(-0.45F, -0.4F, -0.45F, 0.9F, 22.8F, 0.9F),
                ModelTransform.of(0.0F, 20.8F, 0.0F, -0.3F, 0.0F, 0.1F));
        ModelPartData p_leg7_0 = root.addChild("leg7_0", ModelPartBuilder.create().uv(696, 0)
                .cuboid(-1.7F, -0.4F, -1.7F, 3.4F, 14.8F, 3.4F),
                ModelTransform.of(3.4F, -9.2F, 4.4F, 2.25F, 2.79F, -0.1F));
        ModelPartData p_leg7_1 = p_leg7_0.addChild("leg7_1", ModelPartBuilder.create().uv(796, 0)
                .cuboid(-1.45F, -0.4F, -1.45F, 2.9F, 14.8F, 2.9F),
                ModelTransform.of(0.0F, 13.8F, 0.0F, -0.36F, 0.0F, 0.1F));
        ModelPartData p_leg7_2 = p_leg7_1.addChild("leg7_2", ModelPartBuilder.create().uv(572, 0)
                .cuboid(-1.2F, -0.4F, -1.2F, 2.4F, 16.8F, 2.4F),
                ModelTransform.of(0.0F, 13.8F, 0.0F, -0.52F, 0.0F, -0.1F));
        ModelPartData p_leg7_3 = p_leg7_2.addChild("leg7_3", ModelPartBuilder.create().uv(480, 0)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 18.8F, 1.9F),
                ModelTransform.of(0.0F, 15.8F, 0.0F, -0.52F, 0.0F, 0.1F));
        ModelPartData p_leg7_4 = p_leg7_3.addChild("leg7_4", ModelPartBuilder.create().uv(412, 0)
                .cuboid(-0.7F, -0.4F, -0.7F, 1.4F, 21.8F, 1.4F),
                ModelTransform.of(0.0F, 17.8F, 0.0F, -0.46F, 0.0F, -0.1F));
        p_leg7_4.addChild("leg7_5", ModelPartBuilder.create().uv(420, 0)
                .cuboid(-0.45F, -0.4F, -0.45F, 0.9F, 22.8F, 0.9F),
                ModelTransform.of(0.0F, 20.8F, 0.0F, -0.3F, 0.0F, 0.1F));
        return TexturedModelData.of(data, 1024, 1024);
    }
    public static TexturedModelData fused() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(20, 0)
                .cuboid(-6.0F, -14.0F, -6.0F, 12.0F, 14.0F, 12.0F),
                ModelTransform.pivot(0.0F, -49.0F, 0.0F));
        p_head.addChild("nariz", ModelPartBuilder.create().uv(432, 51)
                .cuboid(-1.0F, -8.0F, -7.2F, 2.0F, 5.0F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("aba", ModelPartBuilder.create().uv(320, 0)
                .cuboid(-7.2F, -17.0F, -7.2F, 14.4F, 4.0F, 14.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("copa", ModelPartBuilder.create().uv(380, 0)
                .cuboid(-5.4F, -19.6F, -5.4F, 10.8F, 2.8F, 10.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("cume", ModelPartBuilder.create().uv(84, 51)
                .cuboid(-3.4F, -21.6F, -3.4F, 6.8F, 2.2F, 6.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("bico", ModelPartBuilder.create().uv(112, 51)
                .cuboid(-4.2F, -4.2F, -0.5F, 8.4F, 8.4F, 1.0F),
                ModelTransform.of(0.0F, -16.0F, -7.6F, 0.0F, 0.0F, 0.785F));
        root.addChild("neck", ModelPartBuilder.create().uv(132, 51)
                .cuboid(-2.6F, -50.0F, -2.4F, 5.2F, 5.0F, 4.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("body", ModelPartBuilder.create().uv(88, 0)
                .cuboid(-10.0F, -46.0F, -5.0F, 20.0F, 13.0F, 10.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("ventre", ModelPartBuilder.create().uv(208, 0)
                .cuboid(-7.0F, -33.4F, -3.8F, 14.0F, 13.0F, 7.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("cinto", ModelPartBuilder.create().uv(424, 0)
                .cuboid(-8.6F, -22.4F, -5.0F, 17.2F, 3.6F, 10.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("fivela", ModelPartBuilder.create().uv(266, 51)
                .cuboid(-3.4F, -3.4F, -0.6F, 6.8F, 6.8F, 1.2F),
                ModelTransform.of(0.0F, -20.4F, -5.4F, 0.0F, 0.0F, 0.785F));
        ModelPartData p_gente0 = root.addChild("gente0", ModelPartBuilder.create().uv(598, 51)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(-6.4F, -43.0F, -5.6F, 0.0F, 0.0F, -0.12F));
        p_gente0.addChild("gente0c", ModelPartBuilder.create().uv(608, 51)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente0.addChild("gente0a", ModelPartBuilder.create().uv(938, 51)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.65F));
        p_gente0.addChild("gente0b", ModelPartBuilder.create().uv(942, 51)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 0.55F));
        p_gente0.addChild("gente0p", ModelPartBuilder.create().uv(946, 51)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.35F));
        p_gente0.addChild("gente0q", ModelPartBuilder.create().uv(954, 51)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente1 = root.addChild("gente1", ModelPartBuilder.create().uv(620, 51)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(0.0F, -43.0F, -5.6F, 0.0F, 0.0F, 0.22F));
        p_gente1.addChild("gente1c", ModelPartBuilder.create().uv(630, 51)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente1.addChild("gente1a", ModelPartBuilder.create().uv(962, 51)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.9F));
        p_gente1.addChild("gente1b", ModelPartBuilder.create().uv(966, 51)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 0.85F));
        p_gente1.addChild("gente1p", ModelPartBuilder.create().uv(970, 51)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, 0.35F));
        p_gente1.addChild("gente1q", ModelPartBuilder.create().uv(978, 51)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente2 = root.addChild("gente2", ModelPartBuilder.create().uv(642, 51)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(6.4F, -43.0F, -5.6F, 0.0F, 0.0F, -0.32F));
        p_gente2.addChild("gente2c", ModelPartBuilder.create().uv(652, 51)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente2.addChild("gente2a", ModelPartBuilder.create().uv(986, 51)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.65F));
        p_gente2.addChild("gente2b", ModelPartBuilder.create().uv(990, 51)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 1.15F));
        p_gente2.addChild("gente2p", ModelPartBuilder.create().uv(994, 51)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.35F));
        p_gente2.addChild("gente2q", ModelPartBuilder.create().uv(1002, 51)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente3 = root.addChild("gente3", ModelPartBuilder.create().uv(664, 51)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(-3.4F, -37.0F, -5.8F, 0.0F, 0.0F, -0.22F));
        p_gente3.addChild("gente3c", ModelPartBuilder.create().uv(674, 51)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente3.addChild("gente3a", ModelPartBuilder.create().uv(1010, 51)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.65F));
        p_gente3.addChild("gente3b", ModelPartBuilder.create().uv(1014, 51)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 0.85F));
        p_gente3.addChild("gente3p", ModelPartBuilder.create().uv(0, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.35F));
        p_gente3.addChild("gente3q", ModelPartBuilder.create().uv(8, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente4 = root.addChild("gente4", ModelPartBuilder.create().uv(686, 51)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(3.4F, -37.0F, -5.8F, 0.0F, 0.0F, 0.32F));
        p_gente4.addChild("gente4c", ModelPartBuilder.create().uv(696, 51)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente4.addChild("gente4a", ModelPartBuilder.create().uv(16, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.9F));
        p_gente4.addChild("gente4b", ModelPartBuilder.create().uv(20, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 1.15F));
        p_gente4.addChild("gente4p", ModelPartBuilder.create().uv(24, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, 0.35F));
        p_gente4.addChild("gente4q", ModelPartBuilder.create().uv(32, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente5 = root.addChild("gente5", ModelPartBuilder.create().uv(708, 51)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(-4.4F, -31.0F, -4.6F, 0.0F, 0.0F, 0.22F));
        p_gente5.addChild("gente5c", ModelPartBuilder.create().uv(718, 51)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente5.addChild("gente5a", ModelPartBuilder.create().uv(40, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.9F));
        p_gente5.addChild("gente5b", ModelPartBuilder.create().uv(44, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 0.85F));
        p_gente5.addChild("gente5p", ModelPartBuilder.create().uv(48, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, 0.35F));
        p_gente5.addChild("gente5q", ModelPartBuilder.create().uv(56, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente6 = root.addChild("gente6", ModelPartBuilder.create().uv(730, 51)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(0.2F, -31.0F, -4.6F, 0.0F, 0.0F, -0.32F));
        p_gente6.addChild("gente6c", ModelPartBuilder.create().uv(740, 51)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente6.addChild("gente6a", ModelPartBuilder.create().uv(64, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.65F));
        p_gente6.addChild("gente6b", ModelPartBuilder.create().uv(68, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 1.15F));
        p_gente6.addChild("gente6p", ModelPartBuilder.create().uv(72, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.35F));
        p_gente6.addChild("gente6q", ModelPartBuilder.create().uv(80, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente7 = root.addChild("gente7", ModelPartBuilder.create().uv(752, 51)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(4.6F, -31.0F, -4.6F, 0.0F, 0.0F, 0.12F));
        p_gente7.addChild("gente7c", ModelPartBuilder.create().uv(762, 51)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente7.addChild("gente7a", ModelPartBuilder.create().uv(88, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.9F));
        p_gente7.addChild("gente7b", ModelPartBuilder.create().uv(92, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 0.55F));
        p_gente7.addChild("gente7p", ModelPartBuilder.create().uv(96, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, 0.35F));
        p_gente7.addChild("gente7q", ModelPartBuilder.create().uv(104, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente8 = root.addChild("gente8", ModelPartBuilder.create().uv(774, 51)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(-2.4F, -25.6F, -4.4F, 0.0F, 0.0F, 0.32F));
        p_gente8.addChild("gente8c", ModelPartBuilder.create().uv(784, 51)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente8.addChild("gente8a", ModelPartBuilder.create().uv(112, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.9F));
        p_gente8.addChild("gente8b", ModelPartBuilder.create().uv(116, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 1.15F));
        p_gente8.addChild("gente8p", ModelPartBuilder.create().uv(120, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, 0.35F));
        p_gente8.addChild("gente8q", ModelPartBuilder.create().uv(128, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente9 = root.addChild("gente9", ModelPartBuilder.create().uv(796, 51)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(2.4F, -25.6F, -4.4F, 0.0F, 0.0F, -0.12F));
        p_gente9.addChild("gente9c", ModelPartBuilder.create().uv(806, 51)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente9.addChild("gente9a", ModelPartBuilder.create().uv(136, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.65F));
        p_gente9.addChild("gente9b", ModelPartBuilder.create().uv(140, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 0.55F));
        p_gente9.addChild("gente9p", ModelPartBuilder.create().uv(144, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.35F));
        p_gente9.addChild("gente9q", ModelPartBuilder.create().uv(152, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(148, 0)
                .cuboid(-2.8F, -2.0F, -2.8F, 5.6F, 17.0F, 5.6F),
                ModelTransform.of(-11.5F, -43.0F, 0.0F, 0.0F, 0.0F, 0.55F));
        p_right_arm.addChild("right_ombro", ModelPartBuilder.create().uv(480, 0)
                .cuboid(-3.8F, -3.0F, -3.6F, 7.6F, 6.0F, 7.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_right_ante = p_right_arm.addChild("right_ante", ModelPartBuilder.create().uv(266, 0)
                .cuboid(-2.2F, 0.0F, -2.2F, 4.4F, 15.0F, 4.4F),
                ModelTransform.pivot(0.0F, 14.6F, 0.0F));
        ModelPartData p_right_mao = p_right_ante.addChild("right_mao", ModelPartBuilder.create().uv(396, 51)
                .cuboid(-2.6F, 0.0F, -1.4F, 5.2F, 4.6F, 2.8F),
                ModelTransform.pivot(0.0F, 14.6F, 0.0F));
        p_right_mao.addChild("right_dedo0", ModelPartBuilder.create().uv(818, 51)
                .cuboid(-0.55F, 0.0F, -0.55F, 1.1F, 3.5F, 1.1F),
                ModelTransform.of(-1.9F, 4.2F, 0.0F, 0.0F, 0.0F, -0.24F));
        p_right_mao.addChild("right_dedo1", ModelPartBuilder.create().uv(440, 51)
                .cuboid(-0.55F, 0.0F, -0.55F, 1.1F, 4.5F, 1.1F),
                ModelTransform.of(-0.63F, 4.2F, 0.0F, 0.0F, 0.0F, -0.08F));
        p_right_mao.addChild("right_dedo2", ModelPartBuilder.create().uv(448, 51)
                .cuboid(-0.55F, 0.0F, -0.55F, 1.1F, 4.5F, 1.1F),
                ModelTransform.of(0.64F, 4.2F, 0.0F, 0.0F, 0.0F, 0.08F));
        p_right_mao.addChild("right_dedo3", ModelPartBuilder.create().uv(826, 51)
                .cuboid(-0.55F, 0.0F, -0.55F, 1.1F, 3.5F, 1.1F),
                ModelTransform.of(1.91F, 4.2F, 0.0F, 0.0F, 0.0F, 0.24F));
        ModelPartData p_gente10 = p_right_arm.addChild("gente10", ModelPartBuilder.create().uv(834, 51)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(0.0F, 3.0F, -3.4F, 0.0F, 0.0F, -0.22F));
        p_gente10.addChild("gente10c", ModelPartBuilder.create().uv(844, 51)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente10.addChild("gente10a", ModelPartBuilder.create().uv(160, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.65F));
        p_gente10.addChild("gente10b", ModelPartBuilder.create().uv(164, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 0.85F));
        p_gente10.addChild("gente10p", ModelPartBuilder.create().uv(168, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.35F));
        p_gente10.addChild("gente10q", ModelPartBuilder.create().uv(176, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente11 = p_right_arm.addChild("gente11", ModelPartBuilder.create().uv(856, 51)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(0.0F, 10.4F, -3.4F, 0.0F, 0.0F, 0.32F));
        p_gente11.addChild("gente11c", ModelPartBuilder.create().uv(866, 51)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente11.addChild("gente11a", ModelPartBuilder.create().uv(184, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.9F));
        p_gente11.addChild("gente11b", ModelPartBuilder.create().uv(188, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 1.15F));
        p_gente11.addChild("gente11p", ModelPartBuilder.create().uv(192, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, 0.35F));
        p_gente11.addChild("gente11q", ModelPartBuilder.create().uv(200, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(172, 0)
                .cuboid(-2.8F, -2.0F, -2.8F, 5.6F, 17.0F, 5.6F),
                ModelTransform.of(11.5F, -43.0F, 0.0F, 0.0F, 0.0F, -0.55F));
        p_left_arm.addChild("left_ombro", ModelPartBuilder.create().uv(512, 0)
                .cuboid(-3.8F, -3.0F, -3.6F, 7.6F, 6.0F, 7.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_left_ante = p_left_arm.addChild("left_ante", ModelPartBuilder.create().uv(286, 0)
                .cuboid(-2.2F, 0.0F, -2.2F, 4.4F, 15.0F, 4.4F),
                ModelTransform.pivot(0.0F, 14.6F, 0.0F));
        ModelPartData p_left_mao = p_left_ante.addChild("left_mao", ModelPartBuilder.create().uv(414, 51)
                .cuboid(-2.6F, 0.0F, -1.4F, 5.2F, 4.6F, 2.8F),
                ModelTransform.pivot(0.0F, 14.6F, 0.0F));
        p_left_mao.addChild("left_dedo0", ModelPartBuilder.create().uv(878, 51)
                .cuboid(-0.55F, 0.0F, -0.55F, 1.1F, 3.5F, 1.1F),
                ModelTransform.of(-1.9F, 4.2F, 0.0F, 0.0F, 0.0F, -0.24F));
        p_left_mao.addChild("left_dedo1", ModelPartBuilder.create().uv(456, 51)
                .cuboid(-0.55F, 0.0F, -0.55F, 1.1F, 4.5F, 1.1F),
                ModelTransform.of(-0.63F, 4.2F, 0.0F, 0.0F, 0.0F, -0.08F));
        p_left_mao.addChild("left_dedo2", ModelPartBuilder.create().uv(464, 51)
                .cuboid(-0.55F, 0.0F, -0.55F, 1.1F, 4.5F, 1.1F),
                ModelTransform.of(0.64F, 4.2F, 0.0F, 0.0F, 0.0F, 0.08F));
        p_left_mao.addChild("left_dedo3", ModelPartBuilder.create().uv(886, 51)
                .cuboid(-0.55F, 0.0F, -0.55F, 1.1F, 3.5F, 1.1F),
                ModelTransform.of(1.91F, 4.2F, 0.0F, 0.0F, 0.0F, 0.24F));
        ModelPartData p_gente12 = p_left_arm.addChild("gente12", ModelPartBuilder.create().uv(894, 51)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(0.0F, 3.0F, -3.4F, 0.0F, 0.0F, -0.12F));
        p_gente12.addChild("gente12c", ModelPartBuilder.create().uv(904, 51)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente12.addChild("gente12a", ModelPartBuilder.create().uv(208, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.65F));
        p_gente12.addChild("gente12b", ModelPartBuilder.create().uv(212, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 0.55F));
        p_gente12.addChild("gente12p", ModelPartBuilder.create().uv(216, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.35F));
        p_gente12.addChild("gente12q", ModelPartBuilder.create().uv(224, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        ModelPartData p_gente13 = p_left_arm.addChild("gente13", ModelPartBuilder.create().uv(916, 51)
                .cuboid(-1.2F, 0.0F, -0.8F, 2.4F, 3.8F, 1.6F),
                ModelTransform.of(0.0F, 10.4F, -3.4F, 0.0F, 0.0F, 0.22F));
        p_gente13.addChild("gente13c", ModelPartBuilder.create().uv(926, 51)
                .cuboid(-1.5F, -2.9F, -1.5F, 3.0F, 2.9F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_gente13.addChild("gente13a", ModelPartBuilder.create().uv(232, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(-1.4F, 0.9F, 0.0F, 0.0F, 0.0F, -0.9F));
        p_gente13.addChild("gente13b", ModelPartBuilder.create().uv(236, 63)
                .cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.2F, 1.0F),
                ModelTransform.of(1.4F, 0.9F, 0.0F, 0.0F, 0.0F, 0.85F));
        p_gente13.addChild("gente13p", ModelPartBuilder.create().uv(240, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(-0.7F, 3.6F, 0.0F, -0.3F, 0.0F, 0.35F));
        p_gente13.addChild("gente13q", ModelPartBuilder.create().uv(248, 63)
                .cuboid(-0.6F, 0.0F, -0.6F, 1.2F, 2.8F, 1.2F),
                ModelTransform.of(0.7F, 3.6F, 0.0F, -0.3F, 0.0F, -0.25F));
        root.addChild("pano0", ModelPartBuilder.create().uv(68, 0)
                .cuboid(-4.5F, 0.0F, -0.4F, 9.0F, 24.0F, 0.8F),
                ModelTransform.of(0.0F, -19.0F, -5.2F, -0.16F, 0.0F, 0.0F));
        root.addChild("pano1", ModelPartBuilder.create().uv(306, 0)
                .cuboid(-3.0F, 0.0F, -0.4F, 6.0F, 19.0F, 0.8F),
                ModelTransform.of(-6.0F, -19.0F, -4.0F, -0.2F, 0.0F, 0.22F));
        root.addChild("pano2", ModelPartBuilder.create().uv(252, 0)
                .cuboid(-3.0F, 0.0F, -0.4F, 6.0F, 20.0F, 0.8F),
                ModelTransform.of(6.0F, -19.0F, -4.0F, -0.2F, 0.0F, -0.22F));
        root.addChild("pano3", ModelPartBuilder.create().uv(196, 0)
                .cuboid(-1.0F, 0.0F, -0.4F, 2.0F, 22.0F, 0.8F),
                ModelTransform.of(-7.6F, -19.0F, 1.0F, 0.0F, 0.0F, 0.3F));
        root.addChild("pano4", ModelPartBuilder.create().uv(202, 0)
                .cuboid(-1.0F, 0.0F, -0.4F, 2.0F, 22.0F, 0.8F),
                ModelTransform.of(7.6F, -19.0F, 1.0F, 0.0F, 0.0F, -0.3F));
        ModelPartData p_h0_0 = root.addChild("h0_0", ModelPartBuilder.create().uv(584, 38)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(5.4F, -60.0F, 1.6F, 0.08F, 0.0F, -1.05F));
        ModelPartData p_h0_1 = p_h0_0.addChild("h0_1", ModelPartBuilder.create().uv(704, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, 0.62F));
        ModelPartData p_h0_2 = p_h0_1.addChild("h0_2", ModelPartBuilder.create().uv(716, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        ModelPartData p_h0_3 = p_h0_2.addChild("h0_3", ModelPartBuilder.create().uv(544, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h0_4 = p_h0_3.addChild("h0_4", ModelPartBuilder.create().uv(726, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        p_h0_4.addChild("h0_5", ModelPartBuilder.create().uv(732, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h1_0 = root.addChild("h1_0", ModelPartBuilder.create().uv(596, 38)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(-5.4F, -60.0F, 1.6F, 0.08F, 0.0F, 1.05F));
        ModelPartData p_h1_1 = p_h1_0.addChild("h1_1", ModelPartBuilder.create().uv(736, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, -0.62F));
        ModelPartData p_h1_2 = p_h1_1.addChild("h1_2", ModelPartBuilder.create().uv(748, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        ModelPartData p_h1_3 = p_h1_2.addChild("h1_3", ModelPartBuilder.create().uv(554, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h1_4 = p_h1_3.addChild("h1_4", ModelPartBuilder.create().uv(758, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        p_h1_4.addChild("h1_5", ModelPartBuilder.create().uv(764, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h2_0 = root.addChild("h2_0", ModelPartBuilder.create().uv(608, 38)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(4.85F, -59.65F, 2.25F, 0.1F, 0.0F, -0.92F));
        ModelPartData p_h2_1 = p_h2_0.addChild("h2_1", ModelPartBuilder.create().uv(768, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, 0.62F));
        ModelPartData p_h2_2 = p_h2_1.addChild("h2_2", ModelPartBuilder.create().uv(780, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        ModelPartData p_h2_3 = p_h2_2.addChild("h2_3", ModelPartBuilder.create().uv(564, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h2_4 = p_h2_3.addChild("h2_4", ModelPartBuilder.create().uv(790, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        p_h2_4.addChild("h2_5", ModelPartBuilder.create().uv(796, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h3_0 = root.addChild("h3_0", ModelPartBuilder.create().uv(620, 38)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(-4.85F, -59.65F, 2.25F, 0.1F, 0.0F, 0.92F));
        ModelPartData p_h3_1 = p_h3_0.addChild("h3_1", ModelPartBuilder.create().uv(800, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, -0.62F));
        ModelPartData p_h3_2 = p_h3_1.addChild("h3_2", ModelPartBuilder.create().uv(812, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        ModelPartData p_h3_3 = p_h3_2.addChild("h3_3", ModelPartBuilder.create().uv(574, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h3_4 = p_h3_3.addChild("h3_4", ModelPartBuilder.create().uv(822, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        p_h3_4.addChild("h3_5", ModelPartBuilder.create().uv(828, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h4_0 = root.addChild("h4_0", ModelPartBuilder.create().uv(632, 38)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(4.3F, -59.3F, 2.9F, 0.12F, 0.0F, -0.79F));
        ModelPartData p_h4_1 = p_h4_0.addChild("h4_1", ModelPartBuilder.create().uv(832, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, 0.62F));
        ModelPartData p_h4_2 = p_h4_1.addChild("h4_2", ModelPartBuilder.create().uv(844, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        ModelPartData p_h4_3 = p_h4_2.addChild("h4_3", ModelPartBuilder.create().uv(584, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h4_4 = p_h4_3.addChild("h4_4", ModelPartBuilder.create().uv(854, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        p_h4_4.addChild("h4_5", ModelPartBuilder.create().uv(860, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h5_0 = root.addChild("h5_0", ModelPartBuilder.create().uv(644, 38)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(-4.3F, -59.3F, 2.9F, 0.12F, 0.0F, 0.79F));
        ModelPartData p_h5_1 = p_h5_0.addChild("h5_1", ModelPartBuilder.create().uv(864, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, -0.62F));
        ModelPartData p_h5_2 = p_h5_1.addChild("h5_2", ModelPartBuilder.create().uv(876, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        ModelPartData p_h5_3 = p_h5_2.addChild("h5_3", ModelPartBuilder.create().uv(594, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h5_4 = p_h5_3.addChild("h5_4", ModelPartBuilder.create().uv(886, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        p_h5_4.addChild("h5_5", ModelPartBuilder.create().uv(892, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h6_0 = root.addChild("h6_0", ModelPartBuilder.create().uv(656, 38)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(3.75F, -58.95F, 3.55F, 0.14F, 0.0F, -0.66F));
        ModelPartData p_h6_1 = p_h6_0.addChild("h6_1", ModelPartBuilder.create().uv(896, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, 0.62F));
        ModelPartData p_h6_2 = p_h6_1.addChild("h6_2", ModelPartBuilder.create().uv(908, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        ModelPartData p_h6_3 = p_h6_2.addChild("h6_3", ModelPartBuilder.create().uv(604, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h6_4 = p_h6_3.addChild("h6_4", ModelPartBuilder.create().uv(918, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        p_h6_4.addChild("h6_5", ModelPartBuilder.create().uv(924, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h7_0 = root.addChild("h7_0", ModelPartBuilder.create().uv(668, 38)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(-3.75F, -58.95F, 3.55F, 0.14F, 0.0F, 0.66F));
        ModelPartData p_h7_1 = p_h7_0.addChild("h7_1", ModelPartBuilder.create().uv(928, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, -0.62F));
        ModelPartData p_h7_2 = p_h7_1.addChild("h7_2", ModelPartBuilder.create().uv(940, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        ModelPartData p_h7_3 = p_h7_2.addChild("h7_3", ModelPartBuilder.create().uv(614, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h7_4 = p_h7_3.addChild("h7_4", ModelPartBuilder.create().uv(950, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        p_h7_4.addChild("h7_5", ModelPartBuilder.create().uv(956, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h8_0 = root.addChild("h8_0", ModelPartBuilder.create().uv(680, 38)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(3.2F, -58.6F, 4.2F, 0.16F, 0.0F, -0.53F));
        ModelPartData p_h8_1 = p_h8_0.addChild("h8_1", ModelPartBuilder.create().uv(960, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, 0.62F));
        ModelPartData p_h8_2 = p_h8_1.addChild("h8_2", ModelPartBuilder.create().uv(972, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        ModelPartData p_h8_3 = p_h8_2.addChild("h8_3", ModelPartBuilder.create().uv(624, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h8_4 = p_h8_3.addChild("h8_4", ModelPartBuilder.create().uv(982, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        p_h8_4.addChild("h8_5", ModelPartBuilder.create().uv(988, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h9_0 = root.addChild("h9_0", ModelPartBuilder.create().uv(692, 38)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(-3.2F, -58.6F, 4.2F, 0.16F, 0.0F, 0.53F));
        ModelPartData p_h9_1 = p_h9_0.addChild("h9_1", ModelPartBuilder.create().uv(992, 0)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, -0.62F));
        ModelPartData p_h9_2 = p_h9_1.addChild("h9_2", ModelPartBuilder.create().uv(1004, 0)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        ModelPartData p_h9_3 = p_h9_2.addChild("h9_3", ModelPartBuilder.create().uv(634, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h9_4 = p_h9_3.addChild("h9_4", ModelPartBuilder.create().uv(1014, 0)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        p_h9_4.addChild("h9_5", ModelPartBuilder.create().uv(1020, 0)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h10_0 = root.addChild("h10_0", ModelPartBuilder.create().uv(704, 38)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(2.65F, -58.25F, 4.85F, 0.18F, 0.0F, -0.4F));
        ModelPartData p_h10_1 = p_h10_0.addChild("h10_1", ModelPartBuilder.create().uv(0, 38)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, 0.62F));
        ModelPartData p_h10_2 = p_h10_1.addChild("h10_2", ModelPartBuilder.create().uv(12, 38)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        ModelPartData p_h10_3 = p_h10_2.addChild("h10_3", ModelPartBuilder.create().uv(644, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h10_4 = p_h10_3.addChild("h10_4", ModelPartBuilder.create().uv(22, 38)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        p_h10_4.addChild("h10_5", ModelPartBuilder.create().uv(28, 38)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h11_0 = root.addChild("h11_0", ModelPartBuilder.create().uv(716, 38)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(-2.65F, -58.25F, 4.85F, 0.18F, 0.0F, 0.4F));
        ModelPartData p_h11_1 = p_h11_0.addChild("h11_1", ModelPartBuilder.create().uv(32, 38)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, -0.62F));
        ModelPartData p_h11_2 = p_h11_1.addChild("h11_2", ModelPartBuilder.create().uv(44, 38)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        ModelPartData p_h11_3 = p_h11_2.addChild("h11_3", ModelPartBuilder.create().uv(654, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h11_4 = p_h11_3.addChild("h11_4", ModelPartBuilder.create().uv(54, 38)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        p_h11_4.addChild("h11_5", ModelPartBuilder.create().uv(60, 38)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h12_0 = root.addChild("h12_0", ModelPartBuilder.create().uv(728, 38)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(2.1F, -57.9F, 5.5F, 0.2F, 0.0F, -0.27F));
        ModelPartData p_h12_1 = p_h12_0.addChild("h12_1", ModelPartBuilder.create().uv(64, 38)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, 0.62F));
        ModelPartData p_h12_2 = p_h12_1.addChild("h12_2", ModelPartBuilder.create().uv(76, 38)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        ModelPartData p_h12_3 = p_h12_2.addChild("h12_3", ModelPartBuilder.create().uv(664, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h12_4 = p_h12_3.addChild("h12_4", ModelPartBuilder.create().uv(86, 38)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        p_h12_4.addChild("h12_5", ModelPartBuilder.create().uv(92, 38)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h13_0 = root.addChild("h13_0", ModelPartBuilder.create().uv(740, 38)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(-2.1F, -57.9F, 5.5F, 0.2F, 0.0F, 0.27F));
        ModelPartData p_h13_1 = p_h13_0.addChild("h13_1", ModelPartBuilder.create().uv(96, 38)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, -0.62F));
        ModelPartData p_h13_2 = p_h13_1.addChild("h13_2", ModelPartBuilder.create().uv(108, 38)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        ModelPartData p_h13_3 = p_h13_2.addChild("h13_3", ModelPartBuilder.create().uv(674, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h13_4 = p_h13_3.addChild("h13_4", ModelPartBuilder.create().uv(118, 38)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        p_h13_4.addChild("h13_5", ModelPartBuilder.create().uv(124, 38)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h14_0 = root.addChild("h14_0", ModelPartBuilder.create().uv(752, 38)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(1.55F, -57.55F, 6.15F, 0.22F, 0.0F, -0.14F));
        ModelPartData p_h14_1 = p_h14_0.addChild("h14_1", ModelPartBuilder.create().uv(128, 38)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, 0.62F));
        ModelPartData p_h14_2 = p_h14_1.addChild("h14_2", ModelPartBuilder.create().uv(140, 38)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        ModelPartData p_h14_3 = p_h14_2.addChild("h14_3", ModelPartBuilder.create().uv(684, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h14_4 = p_h14_3.addChild("h14_4", ModelPartBuilder.create().uv(150, 38)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.48F));
        p_h14_4.addChild("h14_5", ModelPartBuilder.create().uv(156, 38)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.62F));
        ModelPartData p_h15_0 = root.addChild("h15_0", ModelPartBuilder.create().uv(764, 38)
                .cuboid(-1.8F, -0.4F, -0.99F, 3.6F, 9.8F, 1.98F),
                ModelTransform.of(-1.55F, -57.55F, 6.15F, 0.22F, 0.0F, 0.14F));
        ModelPartData p_h15_1 = p_h15_0.addChild("h15_1", ModelPartBuilder.create().uv(160, 38)
                .cuboid(-1.54F, -0.4F, -0.847F, 3.08F, 10.8F, 1.694F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, 0.02F, 0.0F, -0.62F));
        ModelPartData p_h15_2 = p_h15_1.addChild("h15_2", ModelPartBuilder.create().uv(172, 38)
                .cuboid(-1.28F, -0.4F, -0.704F, 2.56F, 10.8F, 1.408F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        ModelPartData p_h15_3 = p_h15_2.addChild("h15_3", ModelPartBuilder.create().uv(694, 0)
                .cuboid(-1.02F, -0.4F, -0.561F, 2.04F, 11.8F, 1.122F),
                ModelTransform.of(0.0F, 9.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_h15_4 = p_h15_3.addChild("h15_4", ModelPartBuilder.create().uv(182, 38)
                .cuboid(-0.76F, -0.4F, -0.418F, 1.52F, 11.8F, 0.836F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, 0.48F));
        p_h15_4.addChild("h15_5", ModelPartBuilder.create().uv(188, 38)
                .cuboid(-0.5F, -0.4F, -0.275F, 1.0F, 11.8F, 0.55F),
                ModelTransform.of(0.0F, 10.8F, 0.0F, 0.04F, 0.0F, -0.62F));
        ModelPartData p_t0_0 = root.addChild("t0_0", ModelPartBuilder.create().uv(776, 38)
                .cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 8.8F, 3.0F),
                ModelTransform.of(0.0F, -20.0F, 3.4F, 0.6F, 0.0F, -0.12F));
        ModelPartData p_t0_1 = p_t0_0.addChild("t0_1", ModelPartBuilder.create().uv(788, 38)
                .cuboid(-1.317F, -0.4F, -1.317F, 2.633F, 8.8F, 2.633F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t0_2 = p_t0_1.addChild("t0_2", ModelPartBuilder.create().uv(192, 38)
                .cuboid(-1.133F, -0.4F, -1.133F, 2.267F, 9.8F, 2.267F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t0_3 = p_t0_2.addChild("t0_3", ModelPartBuilder.create().uv(28, 51)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 8.8F, 1.9F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t0_4 = p_t0_3.addChild("t0_4", ModelPartBuilder.create().uv(154, 51)
                .cuboid(-0.7667F, -0.4F, -0.7667F, 1.533F, 7.8F, 1.533F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t0_5 = p_t0_4.addChild("t0_5", ModelPartBuilder.create().uv(284, 51)
                .cuboid(-0.5833F, -0.4F, -0.5833F, 1.167F, 6.8F, 1.167F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t0_5.addChild("t0_6", ModelPartBuilder.create().uv(472, 51)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t1_0 = root.addChild("t1_0", ModelPartBuilder.create().uv(204, 38)
                .cuboid(-1.9F, -0.4F, -1.9F, 3.8F, 8.8F, 3.8F),
                ModelTransform.of(2.169F, -20.0F, 3.063F, 0.732F, 0.4488F, -0.12F));
        ModelPartData p_t1_1 = p_t1_0.addChild("t1_1", ModelPartBuilder.create().uv(220, 38)
                .cuboid(-1.65F, -0.4F, -1.65F, 3.3F, 8.8F, 3.3F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t1_2 = p_t1_1.addChild("t1_2", ModelPartBuilder.create().uv(236, 38)
                .cuboid(-1.4F, -0.4F, -1.4F, 2.8F, 9.8F, 2.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t1_3 = p_t1_2.addChild("t1_3", ModelPartBuilder.create().uv(800, 38)
                .cuboid(-1.15F, -0.4F, -1.15F, 2.3F, 8.8F, 2.3F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t1_4 = p_t1_3.addChild("t1_4", ModelPartBuilder.create().uv(162, 51)
                .cuboid(-0.9F, -0.4F, -0.9F, 1.8F, 7.8F, 1.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t1_5 = p_t1_4.addChild("t1_5", ModelPartBuilder.create().uv(292, 51)
                .cuboid(-0.65F, -0.4F, -0.65F, 1.3F, 6.8F, 1.3F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t1_5.addChild("t1_6", ModelPartBuilder.create().uv(476, 51)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t2_0 = root.addChild("t2_0", ModelPartBuilder.create().uv(812, 38)
                .cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 8.8F, 3.0F),
                ModelTransform.of(3.909F, -20.0F, 2.12F, 0.864F, 0.8976F, -0.12F));
        ModelPartData p_t2_1 = p_t2_0.addChild("t2_1", ModelPartBuilder.create().uv(824, 38)
                .cuboid(-1.317F, -0.4F, -1.317F, 2.633F, 8.8F, 2.633F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t2_2 = p_t2_1.addChild("t2_2", ModelPartBuilder.create().uv(248, 38)
                .cuboid(-1.133F, -0.4F, -1.133F, 2.267F, 9.8F, 2.267F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t2_3 = p_t2_2.addChild("t2_3", ModelPartBuilder.create().uv(36, 51)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 8.8F, 1.9F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t2_4 = p_t2_3.addChild("t2_4", ModelPartBuilder.create().uv(170, 51)
                .cuboid(-0.7667F, -0.4F, -0.7667F, 1.533F, 7.8F, 1.533F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t2_5 = p_t2_4.addChild("t2_5", ModelPartBuilder.create().uv(300, 51)
                .cuboid(-0.5833F, -0.4F, -0.5833F, 1.167F, 6.8F, 1.167F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t2_5.addChild("t2_6", ModelPartBuilder.create().uv(480, 51)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t3_0 = root.addChild("t3_0", ModelPartBuilder.create().uv(260, 38)
                .cuboid(-1.9F, -0.4F, -1.9F, 3.8F, 8.8F, 3.8F),
                ModelTransform.of(4.875F, -20.0F, 0.7566F, 0.6F, 1.346F, -0.12F));
        ModelPartData p_t3_1 = p_t3_0.addChild("t3_1", ModelPartBuilder.create().uv(276, 38)
                .cuboid(-1.65F, -0.4F, -1.65F, 3.3F, 8.8F, 3.3F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t3_2 = p_t3_1.addChild("t3_2", ModelPartBuilder.create().uv(292, 38)
                .cuboid(-1.4F, -0.4F, -1.4F, 2.8F, 9.8F, 2.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t3_3 = p_t3_2.addChild("t3_3", ModelPartBuilder.create().uv(836, 38)
                .cuboid(-1.15F, -0.4F, -1.15F, 2.3F, 8.8F, 2.3F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t3_4 = p_t3_3.addChild("t3_4", ModelPartBuilder.create().uv(178, 51)
                .cuboid(-0.9F, -0.4F, -0.9F, 1.8F, 7.8F, 1.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t3_5 = p_t3_4.addChild("t3_5", ModelPartBuilder.create().uv(308, 51)
                .cuboid(-0.65F, -0.4F, -0.65F, 1.3F, 6.8F, 1.3F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t3_5.addChild("t3_6", ModelPartBuilder.create().uv(484, 51)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t4_0 = root.addChild("t4_0", ModelPartBuilder.create().uv(848, 38)
                .cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 8.8F, 3.0F),
                ModelTransform.of(4.875F, -20.0F, -0.7566F, 0.732F, 1.795F, -0.12F));
        ModelPartData p_t4_1 = p_t4_0.addChild("t4_1", ModelPartBuilder.create().uv(860, 38)
                .cuboid(-1.317F, -0.4F, -1.317F, 2.633F, 8.8F, 2.633F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t4_2 = p_t4_1.addChild("t4_2", ModelPartBuilder.create().uv(304, 38)
                .cuboid(-1.133F, -0.4F, -1.133F, 2.267F, 9.8F, 2.267F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t4_3 = p_t4_2.addChild("t4_3", ModelPartBuilder.create().uv(44, 51)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 8.8F, 1.9F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t4_4 = p_t4_3.addChild("t4_4", ModelPartBuilder.create().uv(186, 51)
                .cuboid(-0.7667F, -0.4F, -0.7667F, 1.533F, 7.8F, 1.533F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t4_5 = p_t4_4.addChild("t4_5", ModelPartBuilder.create().uv(316, 51)
                .cuboid(-0.5833F, -0.4F, -0.5833F, 1.167F, 6.8F, 1.167F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t4_5.addChild("t4_6", ModelPartBuilder.create().uv(488, 51)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t5_0 = root.addChild("t5_0", ModelPartBuilder.create().uv(316, 38)
                .cuboid(-1.9F, -0.4F, -1.9F, 3.8F, 8.8F, 3.8F),
                ModelTransform.of(3.909F, -20.0F, -2.12F, 0.864F, 2.244F, -0.12F));
        ModelPartData p_t5_1 = p_t5_0.addChild("t5_1", ModelPartBuilder.create().uv(332, 38)
                .cuboid(-1.65F, -0.4F, -1.65F, 3.3F, 8.8F, 3.3F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t5_2 = p_t5_1.addChild("t5_2", ModelPartBuilder.create().uv(348, 38)
                .cuboid(-1.4F, -0.4F, -1.4F, 2.8F, 9.8F, 2.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t5_3 = p_t5_2.addChild("t5_3", ModelPartBuilder.create().uv(872, 38)
                .cuboid(-1.15F, -0.4F, -1.15F, 2.3F, 8.8F, 2.3F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t5_4 = p_t5_3.addChild("t5_4", ModelPartBuilder.create().uv(194, 51)
                .cuboid(-0.9F, -0.4F, -0.9F, 1.8F, 7.8F, 1.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t5_5 = p_t5_4.addChild("t5_5", ModelPartBuilder.create().uv(324, 51)
                .cuboid(-0.65F, -0.4F, -0.65F, 1.3F, 6.8F, 1.3F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t5_5.addChild("t5_6", ModelPartBuilder.create().uv(492, 51)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t6_0 = root.addChild("t6_0", ModelPartBuilder.create().uv(884, 38)
                .cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 8.8F, 3.0F),
                ModelTransform.of(2.169F, -20.0F, -3.063F, 0.6F, 2.693F, -0.12F));
        ModelPartData p_t6_1 = p_t6_0.addChild("t6_1", ModelPartBuilder.create().uv(896, 38)
                .cuboid(-1.317F, -0.4F, -1.317F, 2.633F, 8.8F, 2.633F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t6_2 = p_t6_1.addChild("t6_2", ModelPartBuilder.create().uv(360, 38)
                .cuboid(-1.133F, -0.4F, -1.133F, 2.267F, 9.8F, 2.267F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t6_3 = p_t6_2.addChild("t6_3", ModelPartBuilder.create().uv(52, 51)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 8.8F, 1.9F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t6_4 = p_t6_3.addChild("t6_4", ModelPartBuilder.create().uv(202, 51)
                .cuboid(-0.7667F, -0.4F, -0.7667F, 1.533F, 7.8F, 1.533F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t6_5 = p_t6_4.addChild("t6_5", ModelPartBuilder.create().uv(332, 51)
                .cuboid(-0.5833F, -0.4F, -0.5833F, 1.167F, 6.8F, 1.167F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t6_5.addChild("t6_6", ModelPartBuilder.create().uv(496, 51)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t7_0 = root.addChild("t7_0", ModelPartBuilder.create().uv(372, 38)
                .cuboid(-1.9F, -0.4F, -1.9F, 3.8F, 8.8F, 3.8F),
                ModelTransform.of(6.123e-16F, -20.0F, -3.4F, 0.732F, 3.142F, -0.12F));
        ModelPartData p_t7_1 = p_t7_0.addChild("t7_1", ModelPartBuilder.create().uv(388, 38)
                .cuboid(-1.65F, -0.4F, -1.65F, 3.3F, 8.8F, 3.3F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t7_2 = p_t7_1.addChild("t7_2", ModelPartBuilder.create().uv(404, 38)
                .cuboid(-1.4F, -0.4F, -1.4F, 2.8F, 9.8F, 2.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t7_3 = p_t7_2.addChild("t7_3", ModelPartBuilder.create().uv(908, 38)
                .cuboid(-1.15F, -0.4F, -1.15F, 2.3F, 8.8F, 2.3F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t7_4 = p_t7_3.addChild("t7_4", ModelPartBuilder.create().uv(210, 51)
                .cuboid(-0.9F, -0.4F, -0.9F, 1.8F, 7.8F, 1.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t7_5 = p_t7_4.addChild("t7_5", ModelPartBuilder.create().uv(340, 51)
                .cuboid(-0.65F, -0.4F, -0.65F, 1.3F, 6.8F, 1.3F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t7_5.addChild("t7_6", ModelPartBuilder.create().uv(500, 51)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t8_0 = root.addChild("t8_0", ModelPartBuilder.create().uv(920, 38)
                .cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 8.8F, 3.0F),
                ModelTransform.of(-2.169F, -20.0F, -3.063F, 0.864F, 3.59F, -0.12F));
        ModelPartData p_t8_1 = p_t8_0.addChild("t8_1", ModelPartBuilder.create().uv(932, 38)
                .cuboid(-1.317F, -0.4F, -1.317F, 2.633F, 8.8F, 2.633F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t8_2 = p_t8_1.addChild("t8_2", ModelPartBuilder.create().uv(416, 38)
                .cuboid(-1.133F, -0.4F, -1.133F, 2.267F, 9.8F, 2.267F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t8_3 = p_t8_2.addChild("t8_3", ModelPartBuilder.create().uv(60, 51)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 8.8F, 1.9F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t8_4 = p_t8_3.addChild("t8_4", ModelPartBuilder.create().uv(218, 51)
                .cuboid(-0.7667F, -0.4F, -0.7667F, 1.533F, 7.8F, 1.533F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t8_5 = p_t8_4.addChild("t8_5", ModelPartBuilder.create().uv(348, 51)
                .cuboid(-0.5833F, -0.4F, -0.5833F, 1.167F, 6.8F, 1.167F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t8_5.addChild("t8_6", ModelPartBuilder.create().uv(504, 51)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t9_0 = root.addChild("t9_0", ModelPartBuilder.create().uv(428, 38)
                .cuboid(-1.9F, -0.4F, -1.9F, 3.8F, 8.8F, 3.8F),
                ModelTransform.of(-3.909F, -20.0F, -2.12F, 0.6F, 4.039F, -0.12F));
        ModelPartData p_t9_1 = p_t9_0.addChild("t9_1", ModelPartBuilder.create().uv(444, 38)
                .cuboid(-1.65F, -0.4F, -1.65F, 3.3F, 8.8F, 3.3F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t9_2 = p_t9_1.addChild("t9_2", ModelPartBuilder.create().uv(460, 38)
                .cuboid(-1.4F, -0.4F, -1.4F, 2.8F, 9.8F, 2.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t9_3 = p_t9_2.addChild("t9_3", ModelPartBuilder.create().uv(944, 38)
                .cuboid(-1.15F, -0.4F, -1.15F, 2.3F, 8.8F, 2.3F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t9_4 = p_t9_3.addChild("t9_4", ModelPartBuilder.create().uv(226, 51)
                .cuboid(-0.9F, -0.4F, -0.9F, 1.8F, 7.8F, 1.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t9_5 = p_t9_4.addChild("t9_5", ModelPartBuilder.create().uv(356, 51)
                .cuboid(-0.65F, -0.4F, -0.65F, 1.3F, 6.8F, 1.3F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t9_5.addChild("t9_6", ModelPartBuilder.create().uv(508, 51)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t10_0 = root.addChild("t10_0", ModelPartBuilder.create().uv(956, 38)
                .cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 8.8F, 3.0F),
                ModelTransform.of(-4.875F, -20.0F, -0.7566F, 0.732F, 4.488F, -0.12F));
        ModelPartData p_t10_1 = p_t10_0.addChild("t10_1", ModelPartBuilder.create().uv(968, 38)
                .cuboid(-1.317F, -0.4F, -1.317F, 2.633F, 8.8F, 2.633F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t10_2 = p_t10_1.addChild("t10_2", ModelPartBuilder.create().uv(472, 38)
                .cuboid(-1.133F, -0.4F, -1.133F, 2.267F, 9.8F, 2.267F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t10_3 = p_t10_2.addChild("t10_3", ModelPartBuilder.create().uv(68, 51)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 8.8F, 1.9F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t10_4 = p_t10_3.addChild("t10_4", ModelPartBuilder.create().uv(234, 51)
                .cuboid(-0.7667F, -0.4F, -0.7667F, 1.533F, 7.8F, 1.533F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t10_5 = p_t10_4.addChild("t10_5", ModelPartBuilder.create().uv(364, 51)
                .cuboid(-0.5833F, -0.4F, -0.5833F, 1.167F, 6.8F, 1.167F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t10_5.addChild("t10_6", ModelPartBuilder.create().uv(512, 51)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t11_0 = root.addChild("t11_0", ModelPartBuilder.create().uv(484, 38)
                .cuboid(-1.9F, -0.4F, -1.9F, 3.8F, 8.8F, 3.8F),
                ModelTransform.of(-4.875F, -20.0F, 0.7566F, 0.864F, 4.937F, -0.12F));
        ModelPartData p_t11_1 = p_t11_0.addChild("t11_1", ModelPartBuilder.create().uv(500, 38)
                .cuboid(-1.65F, -0.4F, -1.65F, 3.3F, 8.8F, 3.3F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t11_2 = p_t11_1.addChild("t11_2", ModelPartBuilder.create().uv(516, 38)
                .cuboid(-1.4F, -0.4F, -1.4F, 2.8F, 9.8F, 2.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t11_3 = p_t11_2.addChild("t11_3", ModelPartBuilder.create().uv(980, 38)
                .cuboid(-1.15F, -0.4F, -1.15F, 2.3F, 8.8F, 2.3F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t11_4 = p_t11_3.addChild("t11_4", ModelPartBuilder.create().uv(242, 51)
                .cuboid(-0.9F, -0.4F, -0.9F, 1.8F, 7.8F, 1.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t11_5 = p_t11_4.addChild("t11_5", ModelPartBuilder.create().uv(372, 51)
                .cuboid(-0.65F, -0.4F, -0.65F, 1.3F, 6.8F, 1.3F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t11_5.addChild("t11_6", ModelPartBuilder.create().uv(516, 51)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t12_0 = root.addChild("t12_0", ModelPartBuilder.create().uv(992, 38)
                .cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 8.8F, 3.0F),
                ModelTransform.of(-3.909F, -20.0F, 2.12F, 0.6F, 5.386F, -0.12F));
        ModelPartData p_t12_1 = p_t12_0.addChild("t12_1", ModelPartBuilder.create().uv(1004, 38)
                .cuboid(-1.317F, -0.4F, -1.317F, 2.633F, 8.8F, 2.633F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t12_2 = p_t12_1.addChild("t12_2", ModelPartBuilder.create().uv(528, 38)
                .cuboid(-1.133F, -0.4F, -1.133F, 2.267F, 9.8F, 2.267F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t12_3 = p_t12_2.addChild("t12_3", ModelPartBuilder.create().uv(76, 51)
                .cuboid(-0.95F, -0.4F, -0.95F, 1.9F, 8.8F, 1.9F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t12_4 = p_t12_3.addChild("t12_4", ModelPartBuilder.create().uv(250, 51)
                .cuboid(-0.7667F, -0.4F, -0.7667F, 1.533F, 7.8F, 1.533F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t12_5 = p_t12_4.addChild("t12_5", ModelPartBuilder.create().uv(380, 51)
                .cuboid(-0.5833F, -0.4F, -0.5833F, 1.167F, 6.8F, 1.167F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t12_5.addChild("t12_6", ModelPartBuilder.create().uv(520, 51)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        ModelPartData p_t13_0 = root.addChild("t13_0", ModelPartBuilder.create().uv(540, 38)
                .cuboid(-1.9F, -0.4F, -1.9F, 3.8F, 8.8F, 3.8F),
                ModelTransform.of(-2.169F, -20.0F, 3.063F, 0.732F, 5.834F, -0.12F));
        ModelPartData p_t13_1 = p_t13_0.addChild("t13_1", ModelPartBuilder.create().uv(556, 38)
                .cuboid(-1.65F, -0.4F, -1.65F, 3.3F, 8.8F, 3.3F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.26F, 0.0F, 0.12F));
        ModelPartData p_t13_2 = p_t13_1.addChild("t13_2", ModelPartBuilder.create().uv(572, 38)
                .cuboid(-1.4F, -0.4F, -1.4F, 2.8F, 9.8F, 2.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, -0.24F, 0.0F, -0.12F));
        ModelPartData p_t13_3 = p_t13_2.addChild("t13_3", ModelPartBuilder.create().uv(0, 51)
                .cuboid(-1.15F, -0.4F, -1.15F, 2.3F, 8.8F, 2.3F),
                ModelTransform.of(0.0F, 8.8F, 0.0F, -0.08F, 0.0F, 0.12F));
        ModelPartData p_t13_4 = p_t13_3.addChild("t13_4", ModelPartBuilder.create().uv(258, 51)
                .cuboid(-0.9F, -0.4F, -0.9F, 1.8F, 7.8F, 1.8F),
                ModelTransform.of(0.0F, 7.8F, 0.0F, 0.28F, 0.0F, -0.12F));
        ModelPartData p_t13_5 = p_t13_4.addChild("t13_5", ModelPartBuilder.create().uv(388, 51)
                .cuboid(-0.65F, -0.4F, -0.65F, 1.3F, 6.8F, 1.3F),
                ModelTransform.of(0.0F, 6.8F, 0.0F, 0.5F, 0.0F, 0.12F));
        p_t13_5.addChild("t13_6", ModelPartBuilder.create().uv(524, 51)
                .cuboid(-0.4F, -0.4F, -0.4F, 0.8F, 5.8F, 0.8F),
                ModelTransform.of(0.0F, 5.8F, 0.0F, 0.75F, 0.0F, -0.12F));
        p_right_ante.addChild("lamina", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-0.8F, 15.0F, -4.0F, 1.6F, 30.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_ante.addChild("ponta", ModelPartBuilder.create().uv(12, 51)
                .cuboid(-0.7F, -2.8F, -2.8F, 1.4F, 5.6F, 5.6F),
                ModelTransform.of(0.0F, 45.0F, 0.0F, 0.785F, 0.0F, 0.0F));
        p_right_ante.addChild("farpa0", ModelPartBuilder.create().uv(528, 51)
                .cuboid(-0.6F, -0.8F, -4.6F, 1.2F, 1.8F, 4.6F),
                ModelTransform.of(0.0F, 19.0F, 3.4F, 2.49F, 0.0F, 0.0F));
        p_right_ante.addChild("farpa1", ModelPartBuilder.create().uv(542, 51)
                .cuboid(-0.6F, -0.8F, -4.6F, 1.2F, 1.8F, 4.6F),
                ModelTransform.of(0.0F, 24.2F, -3.4F, 0.65F, 0.0F, 0.0F));
        p_right_ante.addChild("farpa2", ModelPartBuilder.create().uv(556, 51)
                .cuboid(-0.6F, -0.8F, -4.6F, 1.2F, 1.8F, 4.6F),
                ModelTransform.of(0.0F, 29.4F, 3.4F, 2.49F, 0.0F, 0.0F));
        p_right_ante.addChild("farpa3", ModelPartBuilder.create().uv(570, 51)
                .cuboid(-0.6F, -0.8F, -4.6F, 1.2F, 1.8F, 4.6F),
                ModelTransform.of(0.0F, 34.6F, -3.4F, 0.65F, 0.0F, 0.0F));
        p_right_ante.addChild("farpa4", ModelPartBuilder.create().uv(584, 51)
                .cuboid(-0.6F, -0.8F, -4.6F, 1.2F, 1.8F, 4.6F),
                ModelTransform.of(0.0F, 39.8F, 3.4F, 2.49F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 1024, 1024);
    }
}
