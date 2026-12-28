package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/flerin_rua.py. Não edite à mão. */
final class SnakeCharmerGeometry {
    public static TexturedModelData charmer() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 39)
                .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.of(0.0F, 7.0F, 0.0F, 0.1F, 0.0F, 0.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(32, 39)
                .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 7.0F, 0.0F));
        root.addChild("right_arm", ModelPartBuilder.create().uv(56, 39)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.of(-5.0F, 9.0F, 0.0F, -1.05F, -0.35F, 0.0F));
        root.addChild("left_arm", ModelPartBuilder.create().uv(72, 39)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.of(5.0F, 9.0F, 0.0F, -1.05F, 0.35F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(88, 39)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.of(-2.0F, 20.0F, 0.0F, -1.5F, 0.55F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(104, 39)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.of(2.0F, 20.0F, 0.0F, -1.5F, -0.55F, 0.0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(246, 67)
                .cuboid(-0.8F, -3.8F, -4.9F, 1.6F, 2.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_sides", ModelPartBuilder.create().uv(216, 39)
                .cuboid(-4.5F, -8.4F, -3.8F, 9.0F, 3.0F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("beard", ModelPartBuilder.create().uv(0, 67)
                .cuboid(-3.0F, -1.8F, -4.8F, 6.0F, 3.6F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("satchel", ModelPartBuilder.create().uv(16, 67)
                .cuboid(-1.2F, 7.0F, -2.0F, 3.6F, 4.0F, 1.8F),
                ModelTransform.pivot(-2.6F, 2.6F, -1.2F));
        p_body.addChild("collar", ModelPartBuilder.create().uv(190, 55)
                .cuboid(-4.4F, -0.4F, -2.5F, 8.8F, 1.8F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("turban", ModelPartBuilder.create().uv(144, 39)
                .cuboid(-4.6F, -10.6F, -4.6F, 9.2F, 3.2F, 9.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("turban_knot", ModelPartBuilder.create().uv(28, 67)
                .cuboid(-2.0F, -12.4F, -2.0F, 4.0F, 2.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("flute", ModelPartBuilder.create().uv(96, 55)
                .cuboid(-0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F),
                ModelTransform.of(0.0F, -2.0F, -4.0F, 0.45F, 0.0F, 0.0F));
        p_body.addChild("sash", ModelPartBuilder.create().uv(116, 55)
                .cuboid(-4.4F, 8.4F, -2.6F, 8.8F, 2.6F, 5.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("cloak", ModelPartBuilder.create().uv(120, 39)
                .cuboid(-5.0F, -0.4F, 1.6F, 10.0F, 13.0F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("lap", ModelPartBuilder.create().uv(0, 55)
                .cuboid(-6.0F, 0.0F, -5.0F, 12.0F, 4.0F, 8.0F),
                ModelTransform.pivot(0.0F, 19.0F, 0.0F));
        root.addChild("rug", ModelPartBuilder.create().uv(140, 0)
                .cuboid(-11.0F, 0.0F, -19.0F, 22.0F, 1.0F, 27.0F),
                ModelTransform.pivot(0.0F, 23.1F, 0.0F));
        root.addChild("cushion", ModelPartBuilder.create().uv(162, 55)
                .cuboid(-4.0F, 0.0F, -3.0F, 8.0F, 2.0F, 6.0F),
                ModelTransform.pivot(0.0F, 21.4F, 1.0F));
        root.addChild("basket", ModelPartBuilder.create().uv(184, 39)
                .cuboid(-4.0F, 0.0F, -4.0F, 8.0F, 5.0F, 8.0F),
                ModelTransform.pivot(0.0F, 18.2F, -12.0F));
        root.addChild("rim", ModelPartBuilder.create().uv(60, 55)
                .cuboid(-4.5F, -1.0F, -4.5F, 9.0F, 1.4F, 9.0F),
                ModelTransform.pivot(0.0F, 18.4F, -12.0F));
        root.addChild("jar", ModelPartBuilder.create().uv(40, 55)
                .cuboid(-2.5F, 0.0F, -2.5F, 5.0F, 7.0F, 5.0F),
                ModelTransform.pivot(-9.0F, 16.2F, -3.0F));
        root.addChild("jar_neck", ModelPartBuilder.create().uv(44, 67)
                .cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                ModelTransform.pivot(-9.0F, 16.2F, -3.0F));
        root.addChild("bowl", ModelPartBuilder.create().uv(218, 55)
                .cuboid(-2.5F, 0.0F, -2.5F, 5.0F, 1.6F, 5.0F),
                ModelTransform.pivot(8.0F, 21.6F, -14.0F));
        root.addChild("coins", ModelPartBuilder.create().uv(176, 67)
                .cuboid(-1.5F, -0.8F, -1.5F, 3.0F, 1.0F, 3.0F),
                ModelTransform.pivot(8.0F, 21.8F, -14.0F));
        root.addChild("lantern", ModelPartBuilder.create().uv(146, 55)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                ModelTransform.pivot(9.0F, -9.0F, -12.0F));
        root.addChild("string", ModelPartBuilder.create().uv(188, 67)
                .cuboid(-0.3F, -3.0F, -0.3F, 0.6F, 3.0F, 0.6F),
                ModelTransform.pivot(9.0F, -9.0F, -12.0F));
        root.addChild("awning", ModelPartBuilder.create().uv(32, 0)
                .cuboid(-13.0F, 0.0F, -17.0F, 26.0F, 1.2F, 28.0F),
                ModelTransform.of(0.0F, -13.6F, 0.0F, 0.06F, 0.0F, 0.0F));
        root.addChild("fringe", ModelPartBuilder.create().uv(192, 67)
                .cuboid(-13.0F, 0.0F, -0.5F, 26.0F, 3.0F, 1.0F),
                ModelTransform.pivot(0.0F, -13.4F, -16.8F));
        root.addChild("pole0", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 37.0F, 1.6F),
                ModelTransform.pivot(-12.0F, -13.0F, -16.0F));
        root.addChild("pole1", ModelPartBuilder.create().uv(8, 0)
                .cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 37.0F, 1.6F),
                ModelTransform.pivot(12.0F, -13.0F, -16.0F));
        root.addChild("pole2", ModelPartBuilder.create().uv(16, 0)
                .cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 36.0F, 1.6F),
                ModelTransform.pivot(-12.0F, -12.0F, 9.0F));
        root.addChild("pole3", ModelPartBuilder.create().uv(24, 0)
                .cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 36.0F, 1.6F),
                ModelTransform.pivot(12.0F, -12.0F, 9.0F));
        root.addChild("seg0", ModelPartBuilder.create().uv(56, 67)
                .cuboid(-1.2F, -1.6F, -1.2F, 2.4F, 1.9F, 2.4F),
                ModelTransform.pivot(0.0F, 18.6F, -12.0F));
        root.addChild("seg1", ModelPartBuilder.create().uv(68, 67)
                .cuboid(-1.2F, -1.6F, -1.2F, 2.4F, 1.9F, 2.4F),
                ModelTransform.pivot(1.16F, 17.2F, -12.0F));
        root.addChild("seg2", ModelPartBuilder.create().uv(80, 67)
                .cuboid(-1.2F, -1.6F, -1.2F, 2.4F, 1.9F, 2.4F),
                ModelTransform.pivot(1.774F, 15.8F, -12.0F));
        root.addChild("seg3", ModelPartBuilder.create().uv(92, 67)
                .cuboid(-1.2F, -1.6F, -1.2F, 2.4F, 1.9F, 2.4F),
                ModelTransform.pivot(1.554F, 14.4F, -12.0F));
        root.addChild("seg4", ModelPartBuilder.create().uv(104, 67)
                .cuboid(-1.2F, -1.6F, -1.2F, 2.4F, 1.9F, 2.4F),
                ModelTransform.pivot(0.603F, 13.0F, -12.0F));
        root.addChild("seg5", ModelPartBuilder.create().uv(116, 67)
                .cuboid(-1.2F, -1.6F, -1.2F, 2.4F, 1.9F, 2.4F),
                ModelTransform.pivot(-0.6314F, 11.6F, -12.0F));
        root.addChild("seg6", ModelPartBuilder.create().uv(128, 67)
                .cuboid(-1.2F, -1.6F, -1.2F, 2.4F, 1.9F, 2.4F),
                ModelTransform.pivot(-1.569F, 10.2F, -12.0F));
        root.addChild("seg7", ModelPartBuilder.create().uv(140, 67)
                .cuboid(-1.2F, -1.6F, -1.2F, 2.4F, 1.9F, 2.4F),
                ModelTransform.pivot(-1.768F, 8.8F, -12.0F));
        root.addChild("seg8", ModelPartBuilder.create().uv(152, 67)
                .cuboid(-1.2F, -1.6F, -1.2F, 2.4F, 1.9F, 2.4F),
                ModelTransform.pivot(-1.136F, 7.4F, -12.0F));
        root.addChild("seg9", ModelPartBuilder.create().uv(164, 67)
                .cuboid(-1.2F, -1.6F, -1.2F, 2.4F, 1.9F, 2.4F),
                ModelTransform.pivot(0.03027F, 6.0F, -12.0F));
        root.addChild("snake_head", ModelPartBuilder.create().uv(238, 55)
                .cuboid(-2.0F, -2.2F, -3.0F, 4.0F, 2.4F, 4.0F),
                ModelTransform.pivot(0.0F, 4.8F, -12.0F));
        root.addChild("tongue", ModelPartBuilder.create().uv(0, 73)
                .cuboid(-0.3F, -1.0F, -5.0F, 0.6F, 0.4F, 2.0F),
                ModelTransform.pivot(0.0F, 4.8F, -12.0F));
        return TexturedModelData.of(data, 256, 256);
    }
}
