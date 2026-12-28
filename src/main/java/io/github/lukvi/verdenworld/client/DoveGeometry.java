package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/flerin_aves.py. Não edite à mão. */
final class DoveGeometry {
    public static TexturedModelData dove() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-2.0F, -2.0F, -3.0F, 4.0F, 4.0F, 6.0F),
                ModelTransform.of(0.0F, 20.0F, 0.0F, -0.15F, 0.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(48, 0)
                .cuboid(-1.5F, -3.0F, -2.0F, 3.0F, 3.0F, 3.0F),
                ModelTransform.pivot(0.0F, 18.5F, -2.4F));
        p_head.addChild("beak", ModelPartBuilder.create().uv(22, 10)
                .cuboid(-0.5F, -1.6F, -3.4F, 1.0F, 1.0F, 1.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("wing_r", ModelPartBuilder.create().uv(20, 0)
                .cuboid(-0.6F, 0.0F, -2.4F, 0.8F, 3.2F, 5.4F),
                ModelTransform.pivot(-2.2F, 18.4F, 0.0F));
        root.addChild("wing_l", ModelPartBuilder.create().uv(34, 0)
                .cuboid(-0.2F, 0.0F, -2.4F, 0.8F, 3.2F, 5.4F),
                ModelTransform.pivot(2.2F, 18.4F, 0.0F));
        root.addChild("tail", ModelPartBuilder.create().uv(0, 10)
                .cuboid(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 4.0F),
                ModelTransform.of(0.0F, 20.0F, 2.6F, 0.25F, 0.0F, 0.0F));
        root.addChild("leg_r", ModelPartBuilder.create().uv(14, 10)
                .cuboid(-0.4F, 0.0F, -0.4F, 0.8F, 2.4F, 0.8F),
                ModelTransform.pivot(-1.0F, 21.6F, 0.0F));
        root.addChild("leg_l", ModelPartBuilder.create().uv(18, 10)
                .cuboid(-0.4F, 0.0F, -0.4F, 0.8F, 2.4F, 0.8F),
                ModelTransform.pivot(1.0F, 21.6F, 0.0F));
        return TexturedModelData.of(data, 64, 64);
    }
}
