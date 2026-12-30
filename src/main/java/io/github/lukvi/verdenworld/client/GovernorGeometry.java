package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.*;

/** Gerado por tools/arte/maariz_governante.py. Não edite à mão. */
final class GovernorGeometry {
    public static TexturedModelData governor() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(52, 0)
                .cuboid(-5.2F, -10.4F, -5.2F, 10.4F, 10.4F, 10.4F),
                ModelTransform.pivot(0.0F, -7.2F, 0.0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(96, 0)
                .cuboid(-5.2F, 0.0F, -2.6F, 10.4F, 15.6F, 5.2F),
                ModelTransform.pivot(0.0F, -7.2F, 0.0F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(130, 0)
                .cuboid(-2.6F, -2.6F, -2.6F, 5.2F, 15.6F, 5.2F),
                ModelTransform.pivot(-6.5F, -4.6F, 0.0F));
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(154, 0)
                .cuboid(-2.6F, -2.6F, -2.6F, 5.2F, 15.6F, 5.2F),
                ModelTransform.pivot(6.5F, -4.6F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(178, 0)
                .cuboid(-2.6F, 0.0F, -2.6F, 5.2F, 15.6F, 5.2F),
                ModelTransform.pivot(-2.47F, 8.4F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(202, 0)
                .cuboid(-2.6F, 0.0F, -2.6F, 5.2F, 15.6F, 5.2F),
                ModelTransform.pivot(2.47F, 8.4F, 0.0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(8, 54)
                .cuboid(-1.04F, -4.94F, -6.37F, 2.08F, 2.6F, 1.3F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_long", ModelPartBuilder.create().uv(0, 36)
                .cuboid(-5.72F, -9.1F, 4.16F, 11.44F, 14.3F, 2.08F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("hair_sides", ModelPartBuilder.create().uv(78, 36)
                .cuboid(-5.85F, -10.92F, -4.94F, 11.7F, 3.9F, 10.92F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("beard", ModelPartBuilder.create().uv(190, 36)
                .cuboid(-3.9F, -2.34F, -6.24F, 7.8F, 4.68F, 1.82F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("cape", ModelPartBuilder.create().uv(226, 0)
                .cuboid(-5.85F, 0.0F, 2.86F, 11.7F, 18.2F, 0.91F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("crown", ModelPartBuilder.create().uv(30, 36)
                .cuboid(-5.98F, -13.78F, -5.98F, 11.96F, 3.38F, 11.96F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_body.addChild("mantle", ModelPartBuilder.create().uv(124, 36)
                .cuboid(-8.32F, -1.04F, -3.9F, 16.64F, 3.9F, 8.32F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("hilt", ModelPartBuilder.create().uv(210, 36)
                .cuboid(-0.78F, 9.1F, -1.56F, 1.56F, 3.9F, 1.56F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("guard", ModelPartBuilder.create().uv(18, 54)
                .cuboid(-2.6F, 12.48F, -2.08F, 5.2F, 1.3F, 2.6F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_right_arm.addChild("blade", ModelPartBuilder.create().uv(8, 0)
                .cuboid(-0.78F, 13.0F, -20.8F, 1.56F, 2.6F, 19.5F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_left_arm.addChild("staff", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-0.78F, -15.6F, -2.34F, 1.56F, 33.8F, 1.56F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_left_arm.addChild("curl", ModelPartBuilder.create().uv(176, 36)
                .cuboid(-0.78F, -19.5F, -4.94F, 1.56F, 5.2F, 4.16F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        p_head.addChild("point0", ModelPartBuilder.create().uv(218, 36)
                .cuboid(-0.78F, -3.12F, -0.78F, 1.56F, 3.12F, 1.56F),
                ModelTransform.pivot(-4.94F, -13.52F, -4.94F));
        p_head.addChild("point1", ModelPartBuilder.create().uv(226, 36)
                .cuboid(-0.78F, -3.12F, -0.78F, 1.56F, 3.12F, 1.56F),
                ModelTransform.pivot(0.0F, -13.52F, -5.2F));
        p_head.addChild("point2", ModelPartBuilder.create().uv(234, 36)
                .cuboid(-0.78F, -3.12F, -0.78F, 1.56F, 3.12F, 1.56F),
                ModelTransform.pivot(4.94F, -13.52F, -4.94F));
        p_head.addChild("point3", ModelPartBuilder.create().uv(242, 36)
                .cuboid(-0.78F, -3.12F, -0.78F, 1.56F, 3.12F, 1.56F),
                ModelTransform.pivot(-4.94F, -13.52F, 4.94F));
        p_head.addChild("point4", ModelPartBuilder.create().uv(0, 54)
                .cuboid(-0.78F, -3.12F, -0.78F, 1.56F, 3.12F, 1.56F),
                ModelTransform.pivot(4.94F, -13.52F, 4.94F));
        return TexturedModelData.of(data, 256, 256);
    }
}
