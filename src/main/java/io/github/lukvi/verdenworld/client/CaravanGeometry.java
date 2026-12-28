package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/flerin_caravana.py. Não edite à mão. */
final class CaravanGeometry {
    public static TexturedModelData merchant() {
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
        root.addChild("left_arm", ModelPartBuilder.create().uv(80, 0)
                .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(96, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(112, 0)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(1.9F, 12.0F, 0.0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(66, 24)
                .cuboid(-0.8F, -3.8F, -4.9F, 1.6F, 2.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_sides", ModelPartBuilder.create().uv(220, 0)
                .cuboid(-4.5F, -8.4F, -3.8F, 9.0F, 3.0F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("beard", ModelPartBuilder.create().uv(38, 24)
                .cuboid(-3.0F, -1.8F, -4.8F, 6.0F, 3.6F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("skirt", ModelPartBuilder.create().uv(128, 0)
                .cuboid(-4.6F, 9.0F, -2.8F, 9.2F, 8.5F, 5.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("cape", ModelPartBuilder.create().uv(160, 0)
                .cuboid(-4.5F, 0.0F, 2.2F, 9.0F, 14.0F, 0.7F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("satchel", ModelPartBuilder.create().uv(54, 24)
                .cuboid(-1.2F, 7.0F, -2.0F, 3.6F, 4.0F, 1.8F),
                ModelTransform.pivot(-2.6F, 2.6F, -1.2F));
        p_body.addChild("collar", ModelPartBuilder.create().uv(10, 24)
                .cuboid(-4.4F, -0.4F, -2.5F, 8.8F, 1.8F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("turban", ModelPartBuilder.create().uv(180, 0)
                .cuboid(-4.6F, -10.4F, -4.6F, 9.2F, 3.0F, 9.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("tail_cloth", ModelPartBuilder.create().uv(0, 24)
                .cuboid(-2.0F, -8.0F, 4.0F, 4.0F, 9.0F, 0.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("staff", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-0.6F, -8.0F, -0.6F, 1.2F, 22.0F, 1.2F),
                ModelTransform.pivot(-0.6F, 9.0F, -2.0F));
        return TexturedModelData.of(data, 256, 256);
    }
    public static TexturedModelData camp() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("rug", ModelPartBuilder.create().uv(16, 0)
                .cuboid(-18.0F, 0.0F, -14.0F, 36.0F, 1.0F, 28.0F),
                ModelTransform.pivot(0.0F, 23.0F, 0.0F));
        root.addChild("roof_l", ModelPartBuilder.create().uv(144, 0)
                .cuboid(-18.0F, 0.0F, -12.0F, 19.0F, 1.2F, 24.0F),
                ModelTransform.of(0.0F, -8.0F, 2.0F, 0.0F, 0.0F, -0.55F));
        root.addChild("roof_r", ModelPartBuilder.create().uv(0, 34)
                .cuboid(-1.0F, 0.0F, -12.0F, 19.0F, 1.2F, 24.0F),
                ModelTransform.of(0.0F, -8.0F, 2.0F, 0.0F, 0.0F, 0.55F));
        root.addChild("flag", ModelPartBuilder.create().uv(8, 60)
                .cuboid(0.0F, 0.0F, -0.3F, 8.0F, 5.0F, 0.6F),
                ModelTransform.pivot(0.6F, -16.0F, -10.0F));
        root.addChild("pole_f", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 32.0F, 1.6F),
                ModelTransform.pivot(0.0F, -16.0F, -10.0F));
        root.addChild("pole_b", ModelPartBuilder.create().uv(8, 0)
                .cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 32.0F, 1.6F),
                ModelTransform.pivot(0.0F, -16.0F, 13.0F));
        root.addChild("goods0", ModelPartBuilder.create().uv(86, 34)
                .cuboid(0.0F, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(-14.0F, 15.0F, 6.0F));
        root.addChild("goods1", ModelPartBuilder.create().uv(188, 34)
                .cuboid(0.0F, 0.0F, 0.0F, 6.0F, 5.0F, 6.0F),
                ModelTransform.pivot(-13.0F, 10.0F, 8.0F));
        root.addChild("goods2", ModelPartBuilder.create().uv(118, 34)
                .cuboid(0.0F, 0.0F, 0.0F, 7.0F, 7.0F, 6.0F),
                ModelTransform.pivot(7.0F, 16.0F, 8.0F));
        root.addChild("goods3", ModelPartBuilder.create().uv(144, 34)
                .cuboid(0.0F, 0.0F, 0.0F, 6.0F, 6.0F, 6.0F),
                ModelTransform.pivot(11.0F, 17.0F, 2.0F));
        root.addChild("goods4", ModelPartBuilder.create().uv(228, 34)
                .cuboid(0.0F, 0.0F, 0.0F, 9.0F, 4.0F, 4.0F),
                ModelTransform.pivot(-4.0F, 19.0F, 9.0F));
        root.addChild("goods5", ModelPartBuilder.create().uv(168, 34)
                .cuboid(0.0F, 0.0F, 0.0F, 5.0F, 7.0F, 5.0F),
                ModelTransform.pivot(-14.0F, 16.0F, -4.0F));
        root.addChild("stone0", ModelPartBuilder.create().uv(26, 60)
                .cuboid(0.0F, 0.0F, 0.0F, 3.0F, 1.6F, 3.0F),
                ModelTransform.pivot(-3.0F, 22.4F, -21.0F));
        root.addChild("stone1", ModelPartBuilder.create().uv(38, 60)
                .cuboid(0.0F, 0.0F, 0.0F, 3.0F, 1.6F, 3.0F),
                ModelTransform.pivot(1.0F, 22.4F, -21.0F));
        root.addChild("stone2", ModelPartBuilder.create().uv(50, 60)
                .cuboid(0.0F, 0.0F, 0.0F, 3.0F, 1.6F, 3.0F),
                ModelTransform.pivot(-1.0F, 22.4F, -19.0F));
        root.addChild("log", ModelPartBuilder.create().uv(62, 60)
                .cuboid(-4.0F, 0.0F, -1.0F, 8.0F, 1.6F, 2.0F),
                ModelTransform.of(0.0F, 21.6F, -20.0F, 0.0F, 0.7F, 0.0F));
        root.addChild("flame_a", ModelPartBuilder.create().uv(212, 34)
                .cuboid(-1.6F, -6.0F, -1.6F, 3.2F, 6.0F, 3.2F),
                ModelTransform.pivot(0.0F, 22.0F, -19.5F));
        root.addChild("flame_b", ModelPartBuilder.create().uv(0, 60)
                .cuboid(-0.9F, -8.0F, -0.9F, 1.8F, 5.0F, 1.8F),
                ModelTransform.of(0.0F, 21.0F, -19.5F, 0.0F, 0.8F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }
}
