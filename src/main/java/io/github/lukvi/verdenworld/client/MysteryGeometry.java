package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/maariz_misterios.py. Não edite à mão. */
final class MysteryGeometry {
    public static TexturedModelData ghost() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(70, 0)
                .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 2.0F, 0.0F));
        p_head.addChild("hood", ModelPartBuilder.create().uv(32, 0)
                .cuboid(-4.8F, -8.8F, -3.6F, 9.6F, 9.4F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("robe", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-5.0F, 0.0F, -3.0F, 10.0F, 20.0F, 6.0F),
                ModelTransform.pivot(0.0F, 2.0F, 0.0F));
        ModelPartData p_arm_r = root.addChild("arm_r", ModelPartBuilder.create().uv(102, 0)
                .cuboid(-1.4F, 0.0F, -1.4F, 2.8F, 13.0F, 2.8F),
                ModelTransform.pivot(-6.0F, 3.0F, 0.0F));
        root.addChild("arm_l", ModelPartBuilder.create().uv(114, 0)
                .cuboid(-1.4F, 0.0F, -1.4F, 2.8F, 13.0F, 2.8F),
                ModelTransform.pivot(6.0F, 3.0F, 0.0F));
        p_arm_r.addChild("lamp", ModelPartBuilder.create().uv(126, 0)
                .cuboid(-2.0F, 12.0F, -4.0F, 4.0F, 5.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }
    public static TexturedModelData arm() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_seg0 = root.addChild("seg0", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-7.5F, -17.0F, -7.5F, 15.0F, 18.0F, 15.0F),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        ModelPartData p_seg1 = p_seg0.addChild("seg1", ModelPartBuilder.create().uv(60, 0)
                .cuboid(-6.55F, -17.0F, -6.55F, 13.1F, 18.0F, 13.1F),
                ModelTransform.pivot(0.0F, -16.0F, 0.0F));
        ModelPartData p_seg2 = p_seg1.addChild("seg2", ModelPartBuilder.create().uv(116, 0)
                .cuboid(-5.6F, -17.0F, -5.6F, 11.2F, 18.0F, 11.2F),
                ModelTransform.pivot(0.0F, -16.0F, 0.0F));
        ModelPartData p_seg3 = p_seg2.addChild("seg3", ModelPartBuilder.create().uv(164, 0)
                .cuboid(-4.65F, -17.0F, -4.65F, 9.3F, 18.0F, 9.3F),
                ModelTransform.pivot(0.0F, -16.0F, 0.0F));
        ModelPartData p_seg4 = p_seg3.addChild("seg4", ModelPartBuilder.create().uv(204, 0)
                .cuboid(-3.7F, -17.0F, -3.7F, 7.4F, 18.0F, 7.4F),
                ModelTransform.pivot(0.0F, -16.0F, 0.0F));
        ModelPartData p_seg5 = p_seg4.addChild("seg5", ModelPartBuilder.create().uv(236, 0)
                .cuboid(-2.75F, -17.0F, -2.75F, 5.5F, 18.0F, 5.5F),
                ModelTransform.pivot(0.0F, -16.0F, 0.0F));
        p_seg5.addChild("seg6", ModelPartBuilder.create().uv(260, 0)
                .cuboid(-1.8F, -17.0F, -1.8F, 3.6F, 18.0F, 3.6F),
                ModelTransform.pivot(0.0F, -16.0F, 0.0F));
        return TexturedModelData.of(data, 512, 512);
    }
}
