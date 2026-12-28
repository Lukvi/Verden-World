package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/flerin_rua.py. Não edite à mão. */
final class SnakeCharmerGeometry {
    public static TexturedModelData charmer() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(88, 0)
                .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 9.0F, 0.0F));
        p_head.addChild("flute", ModelPartBuilder.create().uv(38, 41)
                .cuboid(-0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F),
                ModelTransform.of(0.0F, -1.6F, -3.6F, 0.45F, 0.0F, 0.0F));
        root.addChild("body", ModelPartBuilder.create().uv(0, 25)
                .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 9.0F, 0.0F));
        root.addChild("right_arm", ModelPartBuilder.create().uv(24, 25)
                .cuboid(-3.0F, -2.0F, -2.0F, 4.0F, 11.0F, 4.0F),
                ModelTransform.of(-5.0F, 11.0F, 0.0F, -1.05F, -0.35F, 0.0F));
        root.addChild("left_arm", ModelPartBuilder.create().uv(40, 25)
                .cuboid(-1.0F, -2.0F, -2.0F, 4.0F, 11.0F, 4.0F),
                ModelTransform.of(5.0F, 11.0F, 0.0F, -1.05F, 0.35F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(56, 25)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F),
                ModelTransform.of(-2.0F, 21.6F, 0.0F, -1.5F, 0.5F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(72, 25)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F),
                ModelTransform.of(2.0F, 21.6F, 0.0F, -1.5F, -0.5F, 0.0F));
        root.addChild("lap", ModelPartBuilder.create().uv(0, 41)
                .cuboid(-5.5F, 0.0F, -5.0F, 11.0F, 3.0F, 8.0F),
                ModelTransform.pivot(0.0F, 20.6F, 0.0F));
        root.addChild("rug", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-10.0F, 0.0F, -18.0F, 20.0F, 1.0F, 24.0F),
                ModelTransform.pivot(0.0F, 23.2F, 0.0F));
        root.addChild("basket", ModelPartBuilder.create().uv(88, 25)
                .cuboid(-3.5F, 0.0F, -3.5F, 7.0F, 5.0F, 7.0F),
                ModelTransform.pivot(0.0F, 18.4F, -12.0F));
        root.addChild("seg0", ModelPartBuilder.create().uv(72, 41)
                .cuboid(-1.0F, -1.6F, -1.0F, 2.0F, 1.8F, 2.0F),
                ModelTransform.pivot(0.0F, 19.0F, -12.0F));
        root.addChild("seg1", ModelPartBuilder.create().uv(80, 41)
                .cuboid(-1.0F, -1.6F, -1.0F, 2.0F, 1.8F, 2.0F),
                ModelTransform.pivot(0.0F, 17.5F, -12.0F));
        root.addChild("seg2", ModelPartBuilder.create().uv(88, 41)
                .cuboid(-1.0F, -1.6F, -1.0F, 2.0F, 1.8F, 2.0F),
                ModelTransform.pivot(0.0F, 16.0F, -12.0F));
        root.addChild("seg3", ModelPartBuilder.create().uv(96, 41)
                .cuboid(-1.0F, -1.6F, -1.0F, 2.0F, 1.8F, 2.0F),
                ModelTransform.pivot(0.0F, 14.5F, -12.0F));
        root.addChild("seg4", ModelPartBuilder.create().uv(104, 41)
                .cuboid(-1.0F, -1.6F, -1.0F, 2.0F, 1.8F, 2.0F),
                ModelTransform.pivot(0.0F, 13.0F, -12.0F));
        root.addChild("seg5", ModelPartBuilder.create().uv(112, 41)
                .cuboid(-1.0F, -1.6F, -1.0F, 2.0F, 1.8F, 2.0F),
                ModelTransform.pivot(0.0F, 11.5F, -12.0F));
        root.addChild("seg6", ModelPartBuilder.create().uv(120, 41)
                .cuboid(-1.0F, -1.6F, -1.0F, 2.0F, 1.8F, 2.0F),
                ModelTransform.pivot(0.0F, 10.0F, -12.0F));
        root.addChild("seg7", ModelPartBuilder.create().uv(0, 52)
                .cuboid(-1.0F, -1.6F, -1.0F, 2.0F, 1.8F, 2.0F),
                ModelTransform.pivot(0.0F, 8.5F, -12.0F));
        root.addChild("seg8", ModelPartBuilder.create().uv(8, 52)
                .cuboid(-1.0F, -1.6F, -1.0F, 2.0F, 1.8F, 2.0F),
                ModelTransform.pivot(0.0F, 7.0F, -12.0F));
        root.addChild("snake_head", ModelPartBuilder.create().uv(58, 41)
                .cuboid(-1.5F, -2.0F, -2.5F, 3.0F, 2.0F, 3.5F),
                ModelTransform.pivot(0.0F, 5.6F, -12.0F));
        return TexturedModelData.of(data, 128, 128);
    }
}
