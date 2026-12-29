package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/carroca.py. Não edite à mão. */
final class MerchantShipGeometry {
    public static TexturedModelData merchantShip() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("keel", ModelPartBuilder.create().uv(256, 0)
                .cuboid(-17.0F, 21.0F, -30.0F, 34.0F, 3.0F, 60.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("deck", ModelPartBuilder.create().uv(0, 72)
                .cuboid(-19.0F, 19.0F, -30.0F, 38.0F, 2.0F, 60.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("wall_r", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-21.0F, 9.0F, -30.0F, 2.0F, 12.0F, 60.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("wall_l", ModelPartBuilder.create().uv(124, 0)
                .cuboid(19.0F, 9.0F, -30.0F, 2.0F, 12.0F, 60.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("stern", ModelPartBuilder.create().uv(0, 134)
                .cuboid(-19.0F, 6.0F, 28.0F, 38.0F, 15.0F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("bow_0", ModelPartBuilder.create().uv(446, 72)
                .cuboid(-13.0F, 9.0F, -35.0F, 26.0F, 14.0F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("bow_1", ModelPartBuilder.create().uv(82, 134)
                .cuboid(-9.0F, 9.0F, -40.0F, 18.0F, 13.0F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("bow_2", ModelPartBuilder.create().uv(128, 134)
                .cuboid(-6.0F, 9.0F, -45.0F, 12.0F, 12.0F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("rudder", ModelPartBuilder.create().uv(248, 134)
                .cuboid(-1.0F, 16.0F, 31.0F, 2.0F, 9.0F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("tiller", ModelPartBuilder.create().uv(422, 134)
                .cuboid(-1.0F, 4.0F, 23.0F, 2.0F, 2.0F, 10.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("mast", ModelPartBuilder.create().uv(248, 0)
                .cuboid(-1.0F, -51.0F, -16.0F, 2.0F, 70.0F, 2.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("mast_yard", ModelPartBuilder.create().uv(0, 152)
                .cuboid(-23.0F, -48.0F, -17.0F, 46.0F, 2.0F, 2.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("mast_sail", ModelPartBuilder.create().uv(204, 72)
                .cuboid(-22.0F, -46.0F, -17.5F, 44.0F, 40.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("mast_flag", ModelPartBuilder.create().uv(382, 134)
                .cuboid(-0.5F, -55.0F, -16.0F, 1.0F, 4.0F, 9.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("mizzen", ModelPartBuilder.create().uv(196, 72)
                .cuboid(-1.0F, -39.0F, 10.0F, 2.0F, 58.0F, 2.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("mizzen_yard", ModelPartBuilder.create().uv(96, 152)
                .cuboid(-19.0F, -36.0F, 9.0F, 38.0F, 2.0F, 2.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("mizzen_sail", ModelPartBuilder.create().uv(294, 72)
                .cuboid(-18.0F, -34.0F, 8.5F, 36.0F, 32.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("mizzen_flag", ModelPartBuilder.create().uv(402, 134)
                .cuboid(-0.5F, -43.0F, 10.0F, 1.0F, 4.0F, 9.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("cabin", ModelPartBuilder.create().uv(368, 72)
                .cuboid(-14.0F, 7.0F, 17.0F, 28.0F, 12.0F, 11.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("cabin_roof", ModelPartBuilder.create().uv(162, 134)
                .cuboid(-15.0F, 5.0F, 16.0F, 30.0F, 2.0F, 13.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("rail_gold", ModelPartBuilder.create().uv(176, 152)
                .cuboid(-14.0F, 8.0F, 16.5F, 28.0F, 1.0F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("crate_0", ModelPartBuilder.create().uv(262, 134)
                .cuboid(-15.0F, 12.0F, -8.0F, 8.0F, 7.0F, 7.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("crate_1", ModelPartBuilder.create().uv(292, 134)
                .cuboid(-15.0F, 12.0F, 1.0F, 8.0F, 7.0F, 7.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("crate_2", ModelPartBuilder.create().uv(322, 134)
                .cuboid(8.0F, 12.0F, -6.0F, 8.0F, 7.0F, 7.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("crate_3", ModelPartBuilder.create().uv(352, 134)
                .cuboid(7.0F, 12.0F, 3.0F, 8.0F, 7.0F, 7.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 512, 512);
    }
}
