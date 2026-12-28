package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/flerin_enfeites.py. Não edite à mão. */
final class DecorGeometry {
    public static TexturedModelData post() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("post", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-1.0F, -30.0F, -1.0F, 2.0F, 30.0F, 2.0F),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("foot", ModelPartBuilder.create().uv(40, 0)
                .cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 3.0F, 5.0F),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("arm", ModelPartBuilder.create().uv(172, 0)
                .cuboid(-9.0F, -1.0F, -0.8F, 18.0F, 1.6F, 1.6F),
                ModelTransform.pivot(0.0F, -5.0F, 0.0F));
        root.addChild("cap", ModelPartBuilder.create().uv(156, 0)
                .cuboid(-1.8F, -2.0F, -1.8F, 3.6F, 2.0F, 3.6F),
                ModelTransform.pivot(0.0F, -6.0F, 0.0F));
        ModelPartData p_lamp_r = root.addChild("lamp_r", ModelPartBuilder.create().uv(212, 0)
                .cuboid(-0.3F, 0.0F, -0.3F, 0.6F, 3.0F, 0.6F),
                ModelTransform.pivot(-7.5F, -4.4F, 0.0F));
        p_lamp_r.addChild("top_r", ModelPartBuilder.create().uv(60, 0)
                .cuboid(-2.6F, 3.0F, -2.6F, 5.2F, 1.2F, 5.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_lamp_r.addChild("glass_r", ModelPartBuilder.create().uv(8, 0)
                .cuboid(-2.0F, 4.2F, -2.0F, 4.0F, 5.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_lamp_r.addChild("base_r", ModelPartBuilder.create().uv(84, 0)
                .cuboid(-2.6F, 9.2F, -2.6F, 5.2F, 1.2F, 5.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_lamp_l = root.addChild("lamp_l", ModelPartBuilder.create().uv(216, 0)
                .cuboid(-0.3F, 0.0F, -0.3F, 0.6F, 3.0F, 0.6F),
                ModelTransform.pivot(7.5F, -4.4F, 0.0F));
        p_lamp_l.addChild("top_l", ModelPartBuilder.create().uv(108, 0)
                .cuboid(-2.6F, 3.0F, -2.6F, 5.2F, 1.2F, 5.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_lamp_l.addChild("glass_l", ModelPartBuilder.create().uv(24, 0)
                .cuboid(-2.0F, 4.2F, -2.0F, 4.0F, 5.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_lamp_l.addChild("base_l", ModelPartBuilder.create().uv(132, 0)
                .cuboid(-2.6F, 9.2F, -2.6F, 5.2F, 1.2F, 5.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }
    public static TexturedModelData line() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("post_a", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-1.0F, -30.0F, -1.0F, 2.0F, 30.0F, 2.0F),
                ModelTransform.pivot(-22.0F, 24.0F, 0.0F));
        root.addChild("post_b", ModelPartBuilder.create().uv(8, 0)
                .cuboid(-1.0F, -30.0F, -1.0F, 2.0F, 30.0F, 2.0F),
                ModelTransform.pivot(22.0F, 24.0F, 0.0F));
        root.addChild("rope", ModelPartBuilder.create().uv(96, 0)
                .cuboid(-22.0F, 0.0F, -0.3F, 44.0F, 0.6F, 0.6F),
                ModelTransform.pivot(0.0F, -4.0F, 0.0F));
        root.addChild("cloth0", ModelPartBuilder.create().uv(48, 0)
                .cuboid(-3.4F, 0.0F, -0.4F, 6.8F, 17.0F, 0.8F),
                ModelTransform.pivot(-16.0F, -3.6F, 0.0F));
        root.addChild("cloth1", ModelPartBuilder.create().uv(80, 0)
                .cuboid(-3.4F, 0.0F, -0.4F, 6.8F, 13.0F, 0.8F),
                ModelTransform.pivot(-8.0F, -3.6F, 0.0F));
        root.addChild("cloth2", ModelPartBuilder.create().uv(16, 0)
                .cuboid(-3.4F, 0.0F, -0.4F, 6.8F, 20.0F, 0.8F),
                ModelTransform.pivot(0.0F, -3.6F, 0.0F));
        root.addChild("cloth3", ModelPartBuilder.create().uv(64, 0)
                .cuboid(-3.4F, 0.0F, -0.4F, 6.8F, 14.0F, 0.8F),
                ModelTransform.pivot(8.0F, -3.6F, 0.0F));
        root.addChild("cloth4", ModelPartBuilder.create().uv(32, 0)
                .cuboid(-3.4F, 0.0F, -0.4F, 6.8F, 18.0F, 0.8F),
                ModelTransform.pivot(16.0F, -3.6F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }
}
