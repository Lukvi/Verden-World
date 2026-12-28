package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/carroca.py. Não edite à mão. */
final class CartGeometry {
    public static TexturedModelData cart() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("bed", ModelPartBuilder.create().uv(120, 0)
                .cuboid(-9.0F, 0.0F, -14.0F, 18.0F, 2.0F, 28.0F),
                ModelTransform.pivot(0.0F, 11.0F, 0.0F));
        root.addChild("side_r", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-10.0F, -6.0F, -14.0F, 2.0F, 7.0F, 28.0F),
                ModelTransform.pivot(0.0F, 11.0F, 0.0F));
        root.addChild("side_l", ModelPartBuilder.create().uv(60, 0)
                .cuboid(8.0F, -6.0F, -14.0F, 2.0F, 7.0F, 28.0F),
                ModelTransform.pivot(0.0F, 11.0F, 0.0F));
        root.addChild("front", ModelPartBuilder.create().uv(60, 67)
                .cuboid(-8.0F, -6.0F, -14.0F, 16.0F, 6.0F, 2.0F),
                ModelTransform.pivot(0.0F, 11.0F, 0.0F));
        root.addChild("tailboard", ModelPartBuilder.create().uv(124, 67)
                .cuboid(-8.0F, -5.0F, 12.0F, 16.0F, 5.0F, 2.0F),
                ModelTransform.pivot(0.0F, 11.0F, 0.0F));
        root.addChild("axle", ModelPartBuilder.create().uv(180, 67)
                .cuboid(-12.0F, -1.0F, -1.0F, 24.0F, 2.0F, 2.0F),
                ModelTransform.pivot(0.0F, 15.0F, 2.0F));
        root.addChild("post_0", ModelPartBuilder.create().uv(152, 35)
                .cuboid(-10.5F, -8.0F, -14.5F, 2.0F, 10.0F, 2.0F),
                ModelTransform.pivot(0.0F, 11.0F, 0.0F));
        root.addChild("post_1", ModelPartBuilder.create().uv(160, 35)
                .cuboid(8.5F, -8.0F, -14.5F, 2.0F, 10.0F, 2.0F),
                ModelTransform.pivot(0.0F, 11.0F, 0.0F));
        root.addChild("post_2", ModelPartBuilder.create().uv(168, 35)
                .cuboid(-10.5F, -8.0F, 12.5F, 2.0F, 10.0F, 2.0F),
                ModelTransform.pivot(0.0F, 11.0F, 0.0F));
        root.addChild("post_3", ModelPartBuilder.create().uv(176, 35)
                .cuboid(8.5F, -8.0F, 12.5F, 2.0F, 10.0F, 2.0F),
                ModelTransform.pivot(0.0F, 11.0F, 0.0F));
        ModelPartData p_wheel_r = root.addChild("wheel_r", ModelPartBuilder.create().uv(96, 67)
                .cuboid(-1.5F, -2.0F, -2.0F, 3.0F, 4.0F, 4.0F),
                ModelTransform.pivot(-12.5F, 15.0F, 2.0F));
        p_wheel_r.addChild("rim_r0", ModelPartBuilder.create().uv(236, 35)
                .cuboid(-1.0F, -9.0F, -3.7F, 2.0F, 2.0F, 7.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_wheel_r.addChild("rim_r1", ModelPartBuilder.create().uv(0, 57)
                .cuboid(-1.0F, -9.0F, -3.7F, 2.0F, 2.0F, 7.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_wheel_r.addChild("rim_r2", ModelPartBuilder.create().uv(20, 57)
                .cuboid(-1.0F, -9.0F, -3.7F, 2.0F, 2.0F, 7.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 1.571F, 0.0F, 0.0F));
        p_wheel_r.addChild("rim_r3", ModelPartBuilder.create().uv(40, 57)
                .cuboid(-1.0F, -9.0F, -3.7F, 2.0F, 2.0F, 7.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 2.356F, 0.0F, 0.0F));
        p_wheel_r.addChild("rim_r4", ModelPartBuilder.create().uv(60, 57)
                .cuboid(-1.0F, -9.0F, -3.7F, 2.0F, 2.0F, 7.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 3.142F, 0.0F, 0.0F));
        p_wheel_r.addChild("rim_r5", ModelPartBuilder.create().uv(80, 57)
                .cuboid(-1.0F, -9.0F, -3.7F, 2.0F, 2.0F, 7.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 3.927F, 0.0F, 0.0F));
        p_wheel_r.addChild("rim_r6", ModelPartBuilder.create().uv(100, 57)
                .cuboid(-1.0F, -9.0F, -3.7F, 2.0F, 2.0F, 7.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 4.712F, 0.0F, 0.0F));
        p_wheel_r.addChild("rim_r7", ModelPartBuilder.create().uv(120, 57)
                .cuboid(-1.0F, -9.0F, -3.7F, 2.0F, 2.0F, 7.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 5.498F, 0.0F, 0.0F));
        p_wheel_r.addChild("spoke_r0", ModelPartBuilder.create().uv(44, 35)
                .cuboid(-0.5F, -7.5F, -0.7F, 1.0F, 15.0F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_wheel_r.addChild("spoke_r1", ModelPartBuilder.create().uv(50, 35)
                .cuboid(-0.5F, -7.5F, -0.7F, 1.0F, 15.0F, 1.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_wheel_r.addChild("spoke_r2", ModelPartBuilder.create().uv(56, 35)
                .cuboid(-0.5F, -7.5F, -0.7F, 1.0F, 15.0F, 1.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 1.571F, 0.0F, 0.0F));
        p_wheel_r.addChild("spoke_r3", ModelPartBuilder.create().uv(62, 35)
                .cuboid(-0.5F, -7.5F, -0.7F, 1.0F, 15.0F, 1.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 2.356F, 0.0F, 0.0F));
        ModelPartData p_wheel_l = root.addChild("wheel_l", ModelPartBuilder.create().uv(110, 67)
                .cuboid(-1.5F, -2.0F, -2.0F, 3.0F, 4.0F, 4.0F),
                ModelTransform.pivot(12.5F, 15.0F, 2.0F));
        p_wheel_l.addChild("rim_l0", ModelPartBuilder.create().uv(140, 57)
                .cuboid(-1.0F, -9.0F, -3.7F, 2.0F, 2.0F, 7.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_wheel_l.addChild("rim_l1", ModelPartBuilder.create().uv(160, 57)
                .cuboid(-1.0F, -9.0F, -3.7F, 2.0F, 2.0F, 7.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_wheel_l.addChild("rim_l2", ModelPartBuilder.create().uv(180, 57)
                .cuboid(-1.0F, -9.0F, -3.7F, 2.0F, 2.0F, 7.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 1.571F, 0.0F, 0.0F));
        p_wheel_l.addChild("rim_l3", ModelPartBuilder.create().uv(200, 57)
                .cuboid(-1.0F, -9.0F, -3.7F, 2.0F, 2.0F, 7.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 2.356F, 0.0F, 0.0F));
        p_wheel_l.addChild("rim_l4", ModelPartBuilder.create().uv(220, 57)
                .cuboid(-1.0F, -9.0F, -3.7F, 2.0F, 2.0F, 7.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 3.142F, 0.0F, 0.0F));
        p_wheel_l.addChild("rim_l5", ModelPartBuilder.create().uv(0, 67)
                .cuboid(-1.0F, -9.0F, -3.7F, 2.0F, 2.0F, 7.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 3.927F, 0.0F, 0.0F));
        p_wheel_l.addChild("rim_l6", ModelPartBuilder.create().uv(20, 67)
                .cuboid(-1.0F, -9.0F, -3.7F, 2.0F, 2.0F, 7.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 4.712F, 0.0F, 0.0F));
        p_wheel_l.addChild("rim_l7", ModelPartBuilder.create().uv(40, 67)
                .cuboid(-1.0F, -9.0F, -3.7F, 2.0F, 2.0F, 7.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 5.498F, 0.0F, 0.0F));
        p_wheel_l.addChild("spoke_l0", ModelPartBuilder.create().uv(68, 35)
                .cuboid(-0.5F, -7.5F, -0.7F, 1.0F, 15.0F, 1.4F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_wheel_l.addChild("spoke_l1", ModelPartBuilder.create().uv(74, 35)
                .cuboid(-0.5F, -7.5F, -0.7F, 1.0F, 15.0F, 1.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        p_wheel_l.addChild("spoke_l2", ModelPartBuilder.create().uv(80, 35)
                .cuboid(-0.5F, -7.5F, -0.7F, 1.0F, 15.0F, 1.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 1.571F, 0.0F, 0.0F));
        p_wheel_l.addChild("spoke_l3", ModelPartBuilder.create().uv(86, 35)
                .cuboid(-0.5F, -7.5F, -0.7F, 1.0F, 15.0F, 1.4F),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 2.356F, 0.0F, 0.0F));
        ModelPartData p_shafts = root.addChild("shafts", ModelPartBuilder.create().uv(0, 77)
                .cuboid(-9.0F, -1.0F, -1.0F, 18.0F, 2.0F, 2.0F),
                ModelTransform.pivot(0.0F, 12.0F, -14.0F));
        p_shafts.addChild("shaft_r", ModelPartBuilder.create().uv(212, 0)
                .cuboid(-8.0F, -1.0F, -20.0F, 2.0F, 2.0F, 20.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_shafts.addChild("shaft_l", ModelPartBuilder.create().uv(0, 35)
                .cuboid(6.0F, -1.0F, -20.0F, 2.0F, 2.0F, 20.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_shafts.addChild("tip_r", ModelPartBuilder.create().uv(160, 67)
                .cuboid(-8.3F, -1.3F, -22.0F, 2.6F, 2.6F, 2.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_shafts.addChild("tip_l", ModelPartBuilder.create().uv(170, 67)
                .cuboid(5.7F, -1.3F, -22.0F, 2.6F, 2.6F, 2.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData p_cargo = root.addChild("cargo", ModelPartBuilder.create().uv(92, 35)
                .cuboid(-7.0F, -6.0F, -10.0F, 7.0F, 6.0F, 8.0F),
                ModelTransform.pivot(0.0F, 11.0F, 0.0F));
        p_cargo.addChild("sack_a", ModelPartBuilder.create().uv(212, 35)
                .cuboid(1.0F, -5.0F, -9.0F, 6.0F, 5.0F, 6.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_cargo.addChild("sack_b", ModelPartBuilder.create().uv(184, 35)
                .cuboid(-6.0F, -5.0F, 1.0F, 7.0F, 5.0F, 7.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_cargo.addChild("roll", ModelPartBuilder.create().uv(122, 35)
                .cuboid(1.0F, -4.0F, 0.0F, 5.0F, 4.0F, 10.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 256, 128);
    }
}
