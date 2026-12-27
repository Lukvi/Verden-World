package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

/** Geometria gerada por tools/arte/feiticeiro.py; edite o script, não este arquivo. */
final class WarlockModel {
    private WarlockModel() { }

    public static TexturedModelData warlock() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("hat", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(40, 0)
                .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(72, 0)
                .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(96, 0)
                .cuboid(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(112, 0)
                .cuboid(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(0, 18)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(16, 18)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(1.9F, 12.0F, 0.0F));
        p_head.addChild("hood_top", ModelPartBuilder.create().uv(74, 18)
                .cuboid(-4.6F, -9.0F, -4.4F, 9.2F, 1.2F, 9.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hood_back", ModelPartBuilder.create().uv(16, 34)
                .cuboid(-4.6F, -8.0F, 3.8F, 9.2F, 9.0F, 1.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hood_right", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-4.9F, -8.0F, -4.4F, 1.0F, 8.5F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hood_left", ModelPartBuilder.create().uv(20, 0)
                .cuboid(3.9F, -8.0F, -4.4F, 1.0F, 8.5F, 8.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hood_brim", ModelPartBuilder.create().uv(24, 46)
                .cuboid(-4.0F, -8.2F, -4.6F, 8.0F, 1.4F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hood_peak", ModelPartBuilder.create().uv(0, 46)
                .cuboid(-2.0F, -1.5F, 0.0F, 4.0F, 3.0F, 4.0F),
                ModelTransform.of(0.0F, -7.5F, 4.0F, -0.6F, 0.0F, 0.0F));
        p_body.addChild("mantle", ModelPartBuilder.create().uv(40, 34)
                .cuboid(-6.0F, -1.0F, -3.0F, 12.0F, 3.0F, 6.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("amulet", ModelPartBuilder.create().uv(16, 46)
                .cuboid(-1.2F, 2.2F, -2.9F, 2.4F, 2.4F, 1.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("robe_front", ModelPartBuilder.create().uv(0, 34)
                .cuboid(-3.5F, 0.0F, -0.4F, 7.0F, 11.0F, 0.8F),
                ModelTransform.pivot(0.0F, 9.0F, -2.2F));
        p_body.addChild("robe_back", ModelPartBuilder.create().uv(54, 18)
                .cuboid(-4.4F, 0.0F, 0.0F, 8.8F, 12.0F, 0.8F),
                ModelTransform.of(0.0F, 8.0F, 2.0F, 0.1F, 0.0F, 0.0F));
        p_body.addChild("cape", ModelPartBuilder.create().uv(32, 18)
                .cuboid(-5.0F, 0.0F, 0.0F, 10.0F, 13.0F, 0.6F),
                ModelTransform.of(0.0F, 0.4F, 2.8F, 0.16F, 0.0F, 0.0F));
        p_right_arm.addChild("cuff_r", ModelPartBuilder.create().uv(76, 34)
                .cuboid(-3.5F, 4.5F, -2.5F, 5.0F, 3.5F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_left_arm.addChild("cuff_l", ModelPartBuilder.create().uv(96, 34)
                .cuboid(-1.5F, 4.5F, -2.5F, 5.0F, 3.5F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 128, 128);
    }
}
