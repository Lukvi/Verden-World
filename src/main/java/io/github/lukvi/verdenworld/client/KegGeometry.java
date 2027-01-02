package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/maariz_barril.py. Não edite à mão. */
final class KegGeometry {
    public static TexturedModelData keg() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("keg", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-6.0F, -15.0F, -6.0F, 12.0F, 15.0F, 12.0F),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("mark", ModelPartBuilder.create().uv(48, 0)
                .cuboid(-3.0F, -11.0F, -6.3F, 6.0F, 6.0F, 0.3F),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("fuse", ModelPartBuilder.create().uv(62, 0)
                .cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                ModelTransform.of(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.4F));
        return TexturedModelData.of(data, 128, 128);
    }
}
