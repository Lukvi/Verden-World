package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/carroca.py. Não edite à mão. */
final class SailingBoatGeometry {
    public static TexturedModelData sailingBoat() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("keel", ModelPartBuilder.create().uv(128, 0)
                .cuboid(-8.0F, 21.0F, -14.0F, 16.0F, 3.0F, 28.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("deck", ModelPartBuilder.create().uv(0, 46)
                .cuboid(-10.0F, 19.0F, -14.0F, 20.0F, 2.0F, 28.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("wall_r", ModelPartBuilder.create().uv(8, 0)
                .cuboid(-12.0F, 13.0F, -14.0F, 2.0F, 8.0F, 28.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("wall_l", ModelPartBuilder.create().uv(68, 0)
                .cuboid(10.0F, 13.0F, -14.0F, 2.0F, 8.0F, 28.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("stern", ModelPartBuilder.create().uv(188, 46)
                .cuboid(-10.0F, 10.0F, 12.0F, 20.0F, 11.0F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("bow_0", ModelPartBuilder.create().uv(150, 46)
                .cuboid(-7.0F, 13.0F, -19.0F, 14.0F, 10.0F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("bow_1", ModelPartBuilder.create().uv(0, 76)
                .cuboid(-5.0F, 13.0F, -24.0F, 10.0F, 9.0F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("bow_2", ModelPartBuilder.create().uv(44, 76)
                .cuboid(-3.0F, 13.0F, -29.0F, 6.0F, 8.0F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("rudder", ModelPartBuilder.create().uv(30, 76)
                .cuboid(-1.0F, 16.0F, 15.0F, 2.0F, 9.0F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("tiller", ModelPartBuilder.create().uv(86, 76)
                .cuboid(-1.0F, 8.0F, 7.0F, 2.0F, 2.0F, 10.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("mast", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-1.0F, -25.0F, -3.0F, 2.0F, 44.0F, 2.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("mast_yard", ModelPartBuilder.create().uv(110, 76)
                .cuboid(-14.0F, -22.0F, -4.0F, 28.0F, 2.0F, 2.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("mast_sail", ModelPartBuilder.create().uv(96, 46)
                .cuboid(-13.0F, -20.0F, -4.5F, 26.0F, 26.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("mast_flag", ModelPartBuilder.create().uv(66, 76)
                .cuboid(-0.5F, -29.0F, -3.0F, 1.0F, 4.0F, 9.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }
}
