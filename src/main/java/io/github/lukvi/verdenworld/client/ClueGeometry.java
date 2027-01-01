package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/maariz_pistas.py. Não edite à mão. */
final class ClueGeometry {
    public static TexturedModelData letter() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("crate", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-5.0F, -7.0F, -5.0F, 10.0F, 7.0F, 10.0F),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("paper", ModelPartBuilder.create().uv(40, 0)
                .cuboid(-3.5F, -0.4F, -4.5F, 7.0F, 0.4F, 9.0F),
                ModelTransform.of(0.0F, 17.0F, 0.0F, 0.0F, 0.35F, 0.0F));
        root.addChild("seal", ModelPartBuilder.create().uv(72, 0)
                .cuboid(-1.2F, -0.8F, -1.2F, 2.4F, 0.8F, 2.4F),
                ModelTransform.pivot(1.0F, 16.8F, 2.0F));
        return TexturedModelData.of(data, 128, 128);
    }
    public static TexturedModelData shavings() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("crate", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-5.0F, -7.0F, -5.0F, 10.0F, 7.0F, 10.0F),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("bit0", ModelPartBuilder.create().uv(48, 0)
                .cuboid(-0.8F, -3.0F, -0.8F, 1.6F, 3.0F, 1.6F),
                ModelTransform.of(-2.0F, 17.0F, -1.0F, 0.3F, 0.0F, -0.2F));
        root.addChild("bit1", ModelPartBuilder.create().uv(40, 0)
                .cuboid(-0.8F, -4.4F, -0.8F, 1.6F, 4.4F, 1.6F),
                ModelTransform.of(1.0F, 17.0F, 1.0F, -0.2F, 0.0F, 0.3F));
        root.addChild("bit2", ModelPartBuilder.create().uv(64, 0)
                .cuboid(-0.8F, -2.0F, -0.8F, 1.6F, 2.0F, 1.6F),
                ModelTransform.of(2.4F, 17.0F, -2.0F, 0.4F, 0.0F, 0.4F));
        root.addChild("bit3", ModelPartBuilder.create().uv(56, 0)
                .cuboid(-0.8F, -2.6F, -0.8F, 1.6F, 2.6F, 1.6F),
                ModelTransform.of(-1.0F, 17.0F, 2.4F, -0.4F, 0.0F, -0.3F));
        root.addChild("bit4", ModelPartBuilder.create().uv(72, 0)
                .cuboid(-0.8F, -1.6F, -0.8F, 1.6F, 1.6F, 1.6F),
                ModelTransform.of(0.0F, 17.0F, -2.6F, 0.0F, 0.0F, 0.5F));
        return TexturedModelData.of(data, 128, 128);
    }
    public static TexturedModelData logbook() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("crate", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-5.0F, -7.0F, -5.0F, 10.0F, 7.0F, 10.0F),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("cover", ModelPartBuilder.create().uv(40, 0)
                .cuboid(-4.0F, -2.0F, -3.0F, 8.0F, 2.0F, 6.0F),
                ModelTransform.of(0.0F, 17.0F, 0.0F, 0.0F, -0.3F, 0.0F));
        root.addChild("ribbon", ModelPartBuilder.create().uv(68, 0)
                .cuboid(-0.5F, -0.4F, 0.0F, 1.0F, 0.4F, 4.0F),
                ModelTransform.pivot(1.0F, 15.4F, 2.6F));
        return TexturedModelData.of(data, 128, 128);
    }
}
