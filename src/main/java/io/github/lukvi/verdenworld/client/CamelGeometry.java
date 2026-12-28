package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/flerin_camelo.py. Não edite à mão. */
final class CamelGeometry {
    public static TexturedModelData camel() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-5.0F, 0.0F, -10.0F, 10.0F, 9.0F, 20.0F),
                ModelTransform.pivot(0.0F, 2.0F, 0.0F));
        p_body.addChild("hump", ModelPartBuilder.create().uv(84, 29)
                .cuboid(-3.5F, -5.0F, -5.0F, 7.0F, 5.0F, 10.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_neck = root.addChild("neck", ModelPartBuilder.create().uv(0, 29)
                .cuboid(-2.5F, -12.0F, -3.0F, 5.0F, 14.0F, 5.0F),
                ModelTransform.of(0.0F, 7.0F, -9.0F, 0.35F, 0.0F, 0.0F));
        ModelPartData p_head = p_neck.addChild("head", ModelPartBuilder.create().uv(0, 48)
                .cuboid(-3.0F, -4.0F, -7.0F, 6.0F, 5.0F, 9.0F),
                ModelTransform.of(0.0F, -12.0F, -0.5F, -0.35F, 0.0F, 0.0F));
        p_head.addChild("muzzle", ModelPartBuilder.create().uv(26, 62)
                .cuboid(-2.0F, -2.0F, -10.0F, 4.0F, 3.0F, 3.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("halter", ModelPartBuilder.create().uv(74, 62)
                .cuboid(-3.3F, -2.4F, -5.0F, 6.6F, 1.2F, 1.2F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("ear_r", ModelPartBuilder.create().uv(92, 62)
                .cuboid(-0.8F, -2.4F, -0.5F, 1.6F, 2.6F, 1.0F),
                ModelTransform.of(-2.4F, -3.8F, 0.5F, 0.0F, 0.0F, -0.35F));
        p_head.addChild("ear_l", ModelPartBuilder.create().uv(98, 62)
                .cuboid(-0.8F, -2.4F, -0.5F, 1.6F, 2.6F, 1.0F),
                ModelTransform.of(2.4F, -3.8F, 0.5F, 0.0F, 0.0F, 0.35F));
        p_neck.addChild("bell", ModelPartBuilder.create().uv(66, 62)
                .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 2.4F, 2.0F),
                ModelTransform.pivot(0.0F, 1.0F, -3.2F));
        root.addChild("tail", ModelPartBuilder.create().uv(74, 48)
                .cuboid(-0.8F, 0.0F, -0.5F, 1.6F, 9.0F, 1.4F),
                ModelTransform.of(0.0F, 3.0F, 10.2F, 0.25F, 0.0F, 0.0F));
        root.addChild("blanket", ModelPartBuilder.create().uv(60, 0)
                .cuboid(-6.0F, -0.6F, -7.0F, 12.0F, 6.0F, 14.0F),
                ModelTransform.pivot(0.0F, 2.0F, 0.0F));
        p_body.addChild("strap", ModelPartBuilder.create().uv(0, 62)
                .cuboid(-5.4F, 5.0F, -4.0F, 10.8F, 4.6F, 1.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        root.addChild("bale_r", ModelPartBuilder.create().uv(30, 48)
                .cuboid(0.0F, 0.0F, -4.0F, 3.0F, 6.0F, 8.0F),
                ModelTransform.pivot(-8.6F, 3.5F, -1.0F));
        root.addChild("jar_r", ModelPartBuilder.create().uv(82, 48)
                .cuboid(0.0F, 0.0F, -1.6F, 3.0F, 4.4F, 3.2F),
                ModelTransform.pivot(-8.6F, 5.0F, 5.2F));
        root.addChild("bale_l", ModelPartBuilder.create().uv(52, 48)
                .cuboid(0.0F, 0.0F, -4.0F, 3.0F, 6.0F, 8.0F),
                ModelTransform.pivot(5.6F, 3.5F, -1.0F));
        root.addChild("jar_l", ModelPartBuilder.create().uv(96, 48)
                .cuboid(0.0F, 0.0F, -1.6F, 3.0F, 4.4F, 3.2F),
                ModelTransform.pivot(5.6F, 5.0F, 5.2F));
        root.addChild("roll", ModelPartBuilder.create().uv(40, 62)
                .cuboid(-5.0F, -2.0F, -2.0F, 10.0F, 2.6F, 3.0F),
                ModelTransform.pivot(0.0F, -2.6F, 5.5F));
        root.addChild("leg_fr", ModelPartBuilder.create().uv(20, 29)
                .cuboid(-1.6F, 0.0F, -1.6F, 3.2F, 14.0F, 3.2F),
                ModelTransform.pivot(-3.2F, 10.0F, -7.0F));
        root.addChild("leg_fl", ModelPartBuilder.create().uv(36, 29)
                .cuboid(-1.6F, 0.0F, -1.6F, 3.2F, 14.0F, 3.2F),
                ModelTransform.pivot(3.2F, 10.0F, -7.0F));
        root.addChild("leg_br", ModelPartBuilder.create().uv(52, 29)
                .cuboid(-1.6F, 0.0F, -1.6F, 3.2F, 14.0F, 3.2F),
                ModelTransform.pivot(-3.2F, 10.0F, 7.0F));
        root.addChild("leg_bl", ModelPartBuilder.create().uv(68, 29)
                .cuboid(-1.6F, 0.0F, -1.6F, 3.2F, 14.0F, 3.2F),
                ModelTransform.pivot(3.2F, 10.0F, 7.0F));
        return TexturedModelData.of(data, 128, 128);
    }
}
