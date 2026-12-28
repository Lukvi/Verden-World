package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/veroogh_vida.py. Não edite à mão. */
final class VerooghGeometry {
    public static TexturedModelData peacock() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(90, 0)
                .cuboid(-3.0F, -3.0F, -4.0F, 6.0F, 6.0F, 9.0F),
                ModelTransform.pivot(0.0F, 17.0F, 0.0F));
        ModelPartData p_neck = root.addChild("neck", ModelPartBuilder.create().uv(120, 0)
                .cuboid(-1.2F, -8.0F, -1.2F, 2.4F, 9.0F, 2.4F),
                ModelTransform.of(0.0F, 15.5F, -3.6F, 0.2F, 0.0F, 0.0F));
        ModelPartData p_head = p_neck.addChild("head", ModelPartBuilder.create().uv(164, 0)
                .cuboid(-1.6F, -2.6F, -2.0F, 3.2F, 3.0F, 3.6F),
                ModelTransform.pivot(0.0F, -8.0F, 0.0F));
        p_head.addChild("beak", ModelPartBuilder.create().uv(196, 0)
                .cuboid(-0.5F, -1.2F, -3.6F, 1.0F, 1.0F, 1.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("crest", ModelPartBuilder.create().uv(188, 0)
                .cuboid(-1.4F, -5.4F, -0.3F, 2.8F, 3.0F, 0.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("wing_r", ModelPartBuilder.create().uv(132, 0)
                .cuboid(-0.6F, -2.0F, -3.0F, 0.8F, 4.0F, 7.0F),
                ModelTransform.pivot(-3.2F, 16.6F, 0.0F));
        root.addChild("wing_l", ModelPartBuilder.create().uv(148, 0)
                .cuboid(-0.2F, -2.0F, -3.0F, 0.8F, 4.0F, 7.0F),
                ModelTransform.pivot(3.2F, 16.6F, 0.0F));
        root.addChild("leg_r", ModelPartBuilder.create().uv(180, 0)
                .cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                ModelTransform.pivot(-1.4F, 19.0F, 0.5F));
        root.addChild("leg_l", ModelPartBuilder.create().uv(184, 0)
                .cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                ModelTransform.pivot(1.4F, 19.0F, 0.5F));
        root.addChild("feather0", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-2.0F, -17.0F, 0.0F, 4.0F, 17.0F, 0.3F),
                ModelTransform.of(0.0F, 16.0F, 4.0F, -1.45F, 0.0F, -0.2F));
        root.addChild("feather1", ModelPartBuilder.create().uv(10, 0)
                .cuboid(-2.0F, -17.0F, 0.05F, 4.0F, 17.0F, 0.3F),
                ModelTransform.of(0.0F, 16.0F, 4.0F, -1.45F, 0.0F, -0.15F));
        root.addChild("feather2", ModelPartBuilder.create().uv(20, 0)
                .cuboid(-2.0F, -17.0F, 0.1F, 4.0F, 17.0F, 0.3F),
                ModelTransform.of(0.0F, 16.0F, 4.0F, -1.45F, 0.0F, -0.1F));
        root.addChild("feather3", ModelPartBuilder.create().uv(30, 0)
                .cuboid(-2.0F, -17.0F, 0.15F, 4.0F, 17.0F, 0.3F),
                ModelTransform.of(0.0F, 16.0F, 4.0F, -1.45F, 0.0F, -0.05F));
        root.addChild("feather4", ModelPartBuilder.create().uv(40, 0)
                .cuboid(-2.0F, -17.0F, 0.2F, 4.0F, 17.0F, 0.3F),
                ModelTransform.of(0.0F, 16.0F, 4.0F, -1.45F, 0.0F, 0.0F));
        root.addChild("feather5", ModelPartBuilder.create().uv(50, 0)
                .cuboid(-2.0F, -17.0F, 0.25F, 4.0F, 17.0F, 0.3F),
                ModelTransform.of(0.0F, 16.0F, 4.0F, -1.45F, 0.0F, 0.05F));
        root.addChild("feather6", ModelPartBuilder.create().uv(60, 0)
                .cuboid(-2.0F, -17.0F, 0.3F, 4.0F, 17.0F, 0.3F),
                ModelTransform.of(0.0F, 16.0F, 4.0F, -1.45F, 0.0F, 0.1F));
        root.addChild("feather7", ModelPartBuilder.create().uv(70, 0)
                .cuboid(-2.0F, -17.0F, 0.35F, 4.0F, 17.0F, 0.3F),
                ModelTransform.of(0.0F, 16.0F, 4.0F, -1.45F, 0.0F, 0.15F));
        root.addChild("feather8", ModelPartBuilder.create().uv(80, 0)
                .cuboid(-2.0F, -17.0F, 0.4F, 4.0F, 17.0F, 0.3F),
                ModelTransform.of(0.0F, 16.0F, 4.0F, -1.45F, 0.0F, 0.2F));
        return TexturedModelData.of(data, 256, 256);
    }
    public static TexturedModelData banner() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("pole", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-0.8F, -38.0F, -0.8F, 1.6F, 38.0F, 1.6F),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("bar", ModelPartBuilder.create().uv(98, 0)
                .cuboid(-8.0F, -0.8F, -0.8F, 16.0F, 1.4F, 1.4F),
                ModelTransform.pivot(0.0F, -13.0F, -1.0F));
        ModelPartData p_cloth0 = root.addChild("cloth0", ModelPartBuilder.create().uv(8, 0)
                .cuboid(-7.0F, 0.0F, -0.4F, 14.0F, 11.0F, 0.7F),
                ModelTransform.pivot(0.0F, -12.0F, -1.6F));
        ModelPartData p_cloth1 = p_cloth0.addChild("cloth1", ModelPartBuilder.create().uv(38, 0)
                .cuboid(-7.0F, 0.0F, -0.4F, 14.0F, 8.0F, 0.7F),
                ModelTransform.pivot(0.0F, 11.0F, 0.0F));
        p_cloth1.addChild("cloth2", ModelPartBuilder.create().uv(68, 0)
                .cuboid(-7.0F, 0.0F, -0.4F, 14.0F, 6.0F, 0.7F),
                ModelTransform.pivot(0.0F, 8.0F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }
    public static TexturedModelData bonfire() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("stone0", ModelPartBuilder.create().uv(48, 0)
                .cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                ModelTransform.pivot(6.0F, 24.0F, 0.0F));
        root.addChild("stone1", ModelPartBuilder.create().uv(60, 0)
                .cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                ModelTransform.pivot(3.242F, 24.0F, 5.049F));
        root.addChild("stone2", ModelPartBuilder.create().uv(72, 0)
                .cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                ModelTransform.pivot(-2.497F, 24.0F, 5.456F));
        root.addChild("stone3", ModelPartBuilder.create().uv(84, 0)
                .cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                ModelTransform.pivot(-5.94F, 24.0F, 0.8467F));
        root.addChild("stone4", ModelPartBuilder.create().uv(96, 0)
                .cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                ModelTransform.pivot(-3.922F, 24.0F, -4.541F));
        root.addChild("stone5", ModelPartBuilder.create().uv(108, 0)
                .cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                ModelTransform.pivot(1.702F, 24.0F, -5.754F));
        root.addChild("stone6", ModelPartBuilder.create().uv(120, 0)
                .cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                ModelTransform.pivot(5.761F, 24.0F, -1.676F));
        root.addChild("log_a", ModelPartBuilder.create().uv(140, 0)
                .cuboid(-5.0F, -1.6F, -1.0F, 10.0F, 1.6F, 2.0F),
                ModelTransform.of(0.0F, 23.0F, 0.0F, 0.0F, 0.8F, 0.0F));
        root.addChild("log_b", ModelPartBuilder.create().uv(164, 0)
                .cuboid(-5.0F, -1.6F, -1.0F, 10.0F, 1.6F, 2.0F),
                ModelTransform.of(0.0F, 22.0F, 0.0F, 0.0F, -0.8F, 0.0F));
        root.addChild("flame_a", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-1.6F, -6.0F, -1.6F, 3.2F, 6.0F, 3.2F),
                ModelTransform.of(0.0F, 22.0F, 0.0F, 0.0F, 0.5F, 0.0F));
        root.addChild("flame_b", ModelPartBuilder.create().uv(16, 0)
                .cuboid(-0.7F, -10.0F, -0.7F, 1.4F, 7.0F, 1.4F),
                ModelTransform.of(0.0F, 21.0F, 0.0F, 0.0F, 0.8F, 0.0F));
        root.addChild("tongue0", ModelPartBuilder.create().uv(32, 0)
                .cuboid(-0.8F, -4.0F, -0.8F, 1.6F, 4.0F, 1.6F),
                ModelTransform.of(-2.6F, 22.4F, 1.0F, 0.08F, 0.0F, 0.208F));
        root.addChild("tongue1", ModelPartBuilder.create().uv(24, 0)
                .cuboid(-0.8F, -5.0F, -0.8F, 1.6F, 5.0F, 1.6F),
                ModelTransform.of(2.4F, 22.4F, -1.4F, -0.112F, 0.0F, -0.192F));
        root.addChild("tongue2", ModelPartBuilder.create().uv(132, 0)
                .cuboid(-0.8F, -3.0F, -0.8F, 1.6F, 3.0F, 1.6F),
                ModelTransform.of(0.8F, 22.4F, 2.6F, 0.208F, 0.0F, -0.064F));
        root.addChild("tongue3", ModelPartBuilder.create().uv(40, 0)
                .cuboid(-0.8F, -3.6F, -0.8F, 1.6F, 3.6F, 1.6F),
                ModelTransform.of(-1.2F, 22.4F, -2.4F, -0.192F, 0.0F, 0.096F));
        return TexturedModelData.of(data, 256, 256);
    }
    public static TexturedModelData soldierMan() {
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
        p_head.addChild("nose", ModelPartBuilder.create().uv(92, 16)
                .cuboid(-0.8F, -3.8F, -4.9F, 1.6F, 2.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_sides", ModelPartBuilder.create().uv(206, 0)
                .cuboid(-4.5F, -8.4F, -3.8F, 9.0F, 3.0F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("beard", ModelPartBuilder.create().uv(76, 16)
                .cuboid(-3.0F, -1.8F, -4.8F, 6.0F, 3.6F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("helmet", ModelPartBuilder.create().uv(170, 0)
                .cuboid(-4.5F, -9.4F, -4.5F, 9.0F, 4.0F, 9.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("cape", ModelPartBuilder.create().uv(120, 0)
                .cuboid(-4.5F, 0.0F, 2.2F, 9.0F, 14.0F, 0.7F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("collar", ModelPartBuilder.create().uv(48, 16)
                .cuboid(-4.4F, -0.4F, -2.5F, 8.8F, 1.8F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("breast", ModelPartBuilder.create().uv(140, 0)
                .cuboid(-4.4F, -0.2F, -2.7F, 8.8F, 9.0F, 5.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("pauldron_r", ModelPartBuilder.create().uv(0, 16)
                .cuboid(-3.8F, -3.0F, -2.8F, 5.2F, 3.6F, 5.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_left_arm.addChild("pauldron_l", ModelPartBuilder.create().uv(24, 16)
                .cuboid(-1.4F, -3.0F, -2.8F, 5.2F, 3.6F, 5.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }
    public static TexturedModelData soldierWoman() {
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
        p_head.addChild("nose", ModelPartBuilder.create().uv(112, 16)
                .cuboid(-0.8F, -3.8F, -4.9F, 1.6F, 2.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_long", ModelPartBuilder.create().uv(170, 0)
                .cuboid(-4.4F, -7.0F, 3.2F, 8.8F, 11.0F, 1.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_sides", ModelPartBuilder.create().uv(0, 16)
                .cuboid(-4.5F, -8.4F, -3.8F, 9.0F, 3.0F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("helmet", ModelPartBuilder.create().uv(192, 0)
                .cuboid(-4.5F, -9.4F, -4.5F, 9.0F, 4.0F, 9.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("cape", ModelPartBuilder.create().uv(120, 0)
                .cuboid(-4.5F, 0.0F, 2.2F, 9.0F, 14.0F, 0.7F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("collar", ModelPartBuilder.create().uv(84, 16)
                .cuboid(-4.4F, -0.4F, -2.5F, 8.8F, 1.8F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("breast", ModelPartBuilder.create().uv(140, 0)
                .cuboid(-4.4F, -0.2F, -2.7F, 8.8F, 9.0F, 5.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("pauldron_r", ModelPartBuilder.create().uv(36, 16)
                .cuboid(-3.8F, -3.0F, -2.8F, 5.2F, 3.6F, 5.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_left_arm.addChild("pauldron_l", ModelPartBuilder.create().uv(60, 16)
                .cuboid(-1.4F, -3.0F, -2.8F, 5.2F, 3.6F, 5.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }
}
