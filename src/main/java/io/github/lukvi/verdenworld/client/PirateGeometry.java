package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/maariz_piratas.py. Não edite à mão. */
final class PirateGeometry {
    public static TexturedModelData captain() {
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
        root.addChild("left_arm", ModelPartBuilder.create().uv(72, 0)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(88, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(104, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(1.9F, 12.0F, 0.0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(144, 16)
                .cuboid(-0.8F, -3.8F, -4.9F, 1.6F, 2.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_long", ModelPartBuilder.create().uv(224, 0)
                .cuboid(-4.4F, -7.0F, 3.2F, 8.8F, 11.0F, 1.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_sides", ModelPartBuilder.create().uv(60, 16)
                .cuboid(-4.5F, -8.4F, -3.8F, 9.0F, 3.0F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("beard", ModelPartBuilder.create().uv(106, 16)
                .cuboid(-3.0F, -1.8F, -4.8F, 6.0F, 3.6F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("cape", ModelPartBuilder.create().uv(120, 0)
                .cuboid(-4.5F, 0.0F, 2.2F, 9.0F, 14.0F, 0.7F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("grip", ModelPartBuilder.create().uv(122, 16)
                .cuboid(-0.6F, 7.5F, -1.0F, 1.2F, 2.5F, 1.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("guard", ModelPartBuilder.create().uv(130, 16)
                .cuboid(-1.6F, 9.4F, -2.0F, 3.2F, 1.6F, 2.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("blade", ModelPartBuilder.create().uv(0, 16)
                .cuboid(-0.5F, 9.8F, -12.0F, 1.0F, 2.0F, 11.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("brim", ModelPartBuilder.create().uv(140, 0)
                .cuboid(-6.5F, -9.0F, -6.5F, 13.0F, 1.2F, 13.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("crown", ModelPartBuilder.create().uv(24, 16)
                .cuboid(-4.4F, -12.4F, -4.4F, 8.8F, 3.4F, 8.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("plume", ModelPartBuilder.create().uv(96, 16)
                .cuboid(-0.6F, -5.0F, -0.6F, 1.2F, 5.0F, 3.0F),
                ModelTransform.of(4.6F, -10.0F, 1.0F, -0.4F, 0.0F, 0.5F));
        p_body.addChild("coat", ModelPartBuilder.create().uv(192, 0)
                .cuboid(-4.6F, 8.0F, -2.8F, 9.2F, 8.0F, 5.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }
    public static TexturedModelData sailor() {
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
        p_head.addChild("nose", ModelPartBuilder.create().uv(106, 16)
                .cuboid(-0.8F, -3.8F, -4.9F, 1.6F, 2.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_long", ModelPartBuilder.create().uv(120, 0)
                .cuboid(-4.4F, -7.0F, 3.2F, 8.8F, 11.0F, 1.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_sides", ModelPartBuilder.create().uv(166, 0)
                .cuboid(-4.5F, -8.4F, -3.8F, 9.0F, 3.0F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("satchel", ModelPartBuilder.create().uv(48, 16)
                .cuboid(-1.2F, 7.0F, -2.0F, 3.6F, 4.0F, 1.8F),
                ModelTransform.pivot(-2.6F, 2.6F, -1.2F));
        p_body.addChild("collar", ModelPartBuilder.create().uv(0, 16)
                .cuboid(-4.4F, -0.4F, -2.5F, 8.8F, 1.8F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("grip", ModelPartBuilder.create().uv(78, 16)
                .cuboid(-0.6F, 7.5F, -1.0F, 1.2F, 2.5F, 1.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("guard", ModelPartBuilder.create().uv(86, 16)
                .cuboid(-1.6F, 9.4F, -2.0F, 3.2F, 1.6F, 2.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("blade", ModelPartBuilder.create().uv(142, 0)
                .cuboid(-0.5F, 9.8F, -12.0F, 1.0F, 2.0F, 11.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("bandana", ModelPartBuilder.create().uv(202, 0)
                .cuboid(-4.5F, -8.8F, -4.5F, 9.0F, 2.4F, 9.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("knot", ModelPartBuilder.create().uv(60, 16)
                .cuboid(-1.0F, -7.6F, 4.2F, 2.0F, 5.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("earring", ModelPartBuilder.create().uv(112, 16)
                .cuboid(-0.4F, 0.0F, -0.4F, 0.8F, 1.8F, 0.8F),
                ModelTransform.pivot(-4.3F, -2.4F, -1.0F));
        ModelPartData p_parrot = p_left_arm.addChild("parrot", ModelPartBuilder.create().uv(28, 16)
                .cuboid(-1.4F, -4.6F, -1.4F, 2.8F, 4.0F, 2.8F),
                ModelTransform.pivot(1.4F, -2.0F, 0.0F));
        ModelPartData p_parrot_head = p_parrot.addChild("parrot_head", ModelPartBuilder.create().uv(66, 16)
                .cuboid(-1.2F, -2.4F, -1.6F, 2.4F, 2.4F, 2.4F),
                ModelTransform.pivot(0.0F, -4.6F, -0.4F));
        p_parrot_head.addChild("beak", ModelPartBuilder.create().uv(100, 16)
                .cuboid(-0.5F, -1.4F, -2.6F, 1.0F, 1.2F, 1.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_parrot.addChild("parrot_wing", ModelPartBuilder.create().uv(40, 16)
                .cuboid(-0.3F, -3.6F, -1.0F, 0.6F, 3.4F, 2.8F),
                ModelTransform.pivot(1.6F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }
    public static TexturedModelData flag() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("pole", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-0.8F, -46.0F, -0.8F, 1.6F, 46.0F, 1.6F),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("knob", ModelPartBuilder.create().uv(48, 0)
                .cuboid(-1.4F, -2.4F, -1.4F, 2.8F, 2.4F, 2.8F),
                ModelTransform.pivot(0.0F, -22.0F, 0.0F));
        ModelPartData p_flag0 = root.addChild("flag0", ModelPartBuilder.create().uv(8, 0)
                .cuboid(0.0F, 0.0F, -0.3F, 9.0F, 14.0F, 0.6F),
                ModelTransform.pivot(0.8F, -21.0F, 0.0F));
        p_flag0.addChild("flag1", ModelPartBuilder.create().uv(28, 0)
                .cuboid(0.0F, 0.0F, -0.3F, 9.0F, 14.0F, 0.6F),
                ModelTransform.pivot(9.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }
    public static TexturedModelData cannon() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_barrel = root.addChild("barrel", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-3.0F, -3.0F, -13.0F, 6.0F, 6.0F, 18.0F),
                ModelTransform.of(0.0F, 18.0F, 1.0F, -0.12F, 0.0F, 0.0F));
        p_barrel.addChild("muzzle", ModelPartBuilder.create().uv(0, 24)
                .cuboid(-3.8F, -3.8F, -15.0F, 7.6F, 7.6F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_barrel.addChild("band", ModelPartBuilder.create().uv(22, 24)
                .cuboid(-3.4F, -3.4F, -2.0F, 6.8F, 6.8F, 1.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("carriage", ModelPartBuilder.create().uv(48, 0)
                .cuboid(-4.0F, -3.0F, -4.0F, 8.0F, 5.0F, 12.0F),
                ModelTransform.pivot(0.0F, 21.0F, 1.0F));
        root.addChild("wheel_r", ModelPartBuilder.create().uv(88, 0)
                .cuboid(0.0F, -4.0F, -4.0F, 1.4F, 8.0F, 8.0F),
                ModelTransform.pivot(-5.4F, 20.0F, 3.0F));
        root.addChild("wheel_l", ModelPartBuilder.create().uv(108, 0)
                .cuboid(0.0F, -4.0F, -4.0F, 1.4F, 8.0F, 8.0F),
                ModelTransform.pivot(4.0F, 20.0F, 3.0F));
        root.addChild("ball0", ModelPartBuilder.create().uv(40, 24)
                .cuboid(-1.6F, -3.2F, -1.6F, 3.2F, 3.2F, 3.2F),
                ModelTransform.pivot(9.0F, 24.0F, -2.0F));
        root.addChild("ball1", ModelPartBuilder.create().uv(56, 24)
                .cuboid(-1.6F, -3.2F, -1.6F, 3.2F, 3.2F, 3.2F),
                ModelTransform.pivot(9.0F, 24.0F, 2.0F));
        root.addChild("ball2", ModelPartBuilder.create().uv(72, 24)
                .cuboid(-1.6F, -3.2F, -1.6F, 3.2F, 3.2F, 3.2F),
                ModelTransform.pivot(12.0F, 24.0F, 0.0F));
        return TexturedModelData.of(data, 128, 128);
    }
    public static TexturedModelData treasure() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("chest", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-7.0F, -7.0F, -5.0F, 14.0F, 7.0F, 10.0F),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("lid", ModelPartBuilder.create().uv(48, 0)
                .cuboid(-7.0F, -3.0F, -10.0F, 14.0F, 3.0F, 10.0F),
                ModelTransform.of(0.0F, 17.0F, 5.0F, -1.25F, 0.0F, 0.0F));
        root.addChild("gold", ModelPartBuilder.create().uv(0, 17)
                .cuboid(-6.0F, -1.6F, -4.0F, 12.0F, 1.6F, 8.0F),
                ModelTransform.pivot(0.0F, 17.4F, 0.0F));
        root.addChild("gem", ModelPartBuilder.create().uv(68, 17)
                .cuboid(-1.2F, -2.4F, -1.2F, 2.4F, 2.4F, 2.4F),
                ModelTransform.of(2.0F, 16.4F, -1.0F, 0.0F, 0.6F, 0.5F));
        root.addChild("cup", ModelPartBuilder.create().uv(40, 17)
                .cuboid(-1.4F, -4.0F, -1.4F, 2.8F, 4.0F, 2.8F),
                ModelTransform.pivot(-10.0F, 24.0F, -3.0F));
        root.addChild("coins0", ModelPartBuilder.create().uv(80, 17)
                .cuboid(-2.0F, -1.4F, -2.0F, 4.0F, 1.4F, 4.0F),
                ModelTransform.pivot(-6.0F, 24.0F, -9.0F));
        root.addChild("coins1", ModelPartBuilder.create().uv(52, 17)
                .cuboid(-2.0F, -2.6F, -2.0F, 4.0F, 2.6F, 4.0F),
                ModelTransform.pivot(1.0F, 24.0F, -10.0F));
        root.addChild("coins2", ModelPartBuilder.create().uv(112, 17)
                .cuboid(-2.0F, -1.0F, -2.0F, 4.0F, 1.0F, 4.0F),
                ModelTransform.pivot(8.0F, 24.0F, -7.0F));
        root.addChild("coins3", ModelPartBuilder.create().uv(96, 17)
                .cuboid(-2.0F, -1.8F, -2.0F, 4.0F, 1.8F, 4.0F),
                ModelTransform.pivot(11.0F, 24.0F, 2.0F));
        return TexturedModelData.of(data, 128, 128);
    }
}
