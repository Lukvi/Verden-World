package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/carroca.py. Não edite à mão. */
final class BalloonGeometry {
    public static TexturedModelData balloon() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("floor", ModelPartBuilder.create().uv(44, 156)
                .cuboid(-12.0F, 21.0F, -12.0F, 24.0F, 3.0F, 24.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("wall_n", ModelPartBuilder.create().uv(140, 156)
                .cuboid(-12.0F, 11.0F, -12.0F, 24.0F, 10.0F, 2.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("wall_s", ModelPartBuilder.create().uv(192, 156)
                .cuboid(-12.0F, 11.0F, 10.0F, 24.0F, 10.0F, 2.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("wall_w", ModelPartBuilder.create().uv(456, 90)
                .cuboid(-12.0F, 11.0F, -10.0F, 2.0F, 10.0F, 20.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("wall_e", ModelPartBuilder.create().uv(0, 156)
                .cuboid(10.0F, 11.0F, -10.0F, 2.0F, 10.0F, 20.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("rope_0", ModelPartBuilder.create().uv(208, 90)
                .cuboid(-11.5F, -30.0F, -11.5F, 1.0F, 41.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("rope_1", ModelPartBuilder.create().uv(212, 90)
                .cuboid(10.5F, -30.0F, -11.5F, 1.0F, 41.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("rope_2", ModelPartBuilder.create().uv(216, 90)
                .cuboid(-11.5F, -30.0F, 10.5F, 1.0F, 41.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("rope_3", ModelPartBuilder.create().uv(220, 90)
                .cuboid(10.5F, -30.0F, 10.5F, 1.0F, 41.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("burner", ModelPartBuilder.create().uv(244, 156)
                .cuboid(-3.0F, -26.0F, -3.0F, 6.0F, 5.0F, 6.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("envelope_0", ModelPartBuilder.create().uv(344, 90)
                .cuboid(-14.0F, -38.0F, -14.0F, 28.0F, 8.0F, 28.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("envelope_1", ModelPartBuilder.create().uv(256, 0)
                .cuboid(-26.0F, -52.0F, -26.0F, 52.0F, 14.0F, 52.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("envelope_2", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-32.0F, -78.0F, -32.0F, 64.0F, 26.0F, 64.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("envelope_3", ModelPartBuilder.create().uv(0, 90)
                .cuboid(-26.0F, -92.0F, -26.0F, 52.0F, 14.0F, 52.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("envelope_4", ModelPartBuilder.create().uv(224, 90)
                .cuboid(-15.0F, -100.0F, -15.0F, 30.0F, 8.0F, 30.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 512, 512);
    }
}
