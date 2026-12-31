package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

/** Geometria e poses geradas por tools/arte/asas.py; edite o script, não este arquivo. */
final class IronWingsGeometry {
    private IronWingsGeometry() { }

    private static final float[][] ON_ARM = {{-0.55F, -1.2F}, {-0.45F, -1.15F}, {-0.35F, -1.1F}, {-0.2F, -1.05F}};
    private static final float[][] ON_FORE = {{-0.05F, 1.22F}, {0.15F, 1.24F}, {0.35F, 1.25F}, {0.55F, 1.26F}, {0.8F, 1.27F}, {1.1F, 1.28F}};
    private static final float[][] ON_LOW = {{0.1F, 0.0F}, {0.3F, 0.02F}, {0.5F, 0.04F}, {0.75F, 0.06F}, {1.05F, 0.08F}};

    /** {@code open}: 0 recolhidas, 1 abertas; {@code beat}: batida das asas. */
    static void pose(ModelPart root, float open, float beat) {
        for (int side : new int[]{-1, 1}) {
            String name = side < 0 ? "right" : "left";
            float turn = -side, yaw = turn * (0.45F - 0.25F * open + beat);
            ModelPart arm = root.getChild(name + "_arm"), fore = arm.getChild(name + "_fore"),
                    low = root.getChild(name + "_low");
            arm.yaw = yaw;
            arm.roll = turn * (lerp(open, 0.65F, 1.3F) + beat * 1.4F);
            fore.yaw = turn * beat * 0.8F;
            fore.roll = turn * lerp(open, -0.4F, -2.45F);
            low.yaw = yaw;
            low.roll = turn * (lerp(open, -0.45F, 0.1F) + beat * 0.8F);
            feathers(arm, name + "_arm_f", ON_ARM, open, turn);
            feathers(fore, name + "_fore_f", ON_FORE, open, turn);
            feathers(low, name + "_low_f", ON_LOW, open, turn);
        }
    }

    private static void feathers(ModelPart bone, String prefix, float[][] table, float open, float turn) {
        for (int i = 0; i < table.length; i++)
            bone.getChild(prefix + i).roll = turn * lerp(open, table[i][0], table[i][1]);
    }

    private static float lerp(float open, float wide, float shut) {
        return shut + (wide - shut) * open;
    }

    static TexturedModelData data() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_mount = root.addChild("mount", ModelPartBuilder.create().uv(64, 17)
                .cuboid(-3.0F, -2.0F, 0.0F, 6.0F, 8.0F, 1.5F),
                ModelTransform.pivot(0.0F, 2.0F, 2.0F));
        p_mount.addChild("mount_cog", ModelPartBuilder.create().uv(0, 29)
                .cuboid(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 1.0F),
                ModelTransform.pivot(0.0F, 2.0F, 1.5F));
        ModelPartData p_right_arm = root.addChild("right_arm", ModelPartBuilder.create().uv(32, 29)
                .cuboid(-10.0F, -1.0F, -0.7F, 10.0F, 2.0F, 1.4F),
                ModelTransform.of(-2.0F, 1.5F, 3.8F, 0.0F, 0.45F, 1.3F));
        ModelPartData p_right_fore = p_right_arm.addChild("right_fore", ModelPartBuilder.create().uv(56, 29)
                .cuboid(-12.0F, -1.0F, -0.7F, 12.0F, 1.6F, 1.2F),
                ModelTransform.of(-9.6F, 0.0F, 0.3F, 0.0F, 0.0F, -2.45F));
        ModelPartData p_right_low = root.addChild("right_low", ModelPartBuilder.create().uv(36, 35)
                .cuboid(-10.0F, -1.0F, -0.7F, 10.0F, 1.4F, 1.0F),
                ModelTransform.of(-2.2F, 6.5F, 3.6F, 0.0F, 0.45F, 0.1F));
        p_right_arm.addChild("right_arm_cog", ModelPartBuilder.create().uv(12, 29)
                .cuboid(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.6F));
        p_right_fore.addChild("right_fore_cog", ModelPartBuilder.create().uv(84, 29)
                .cuboid(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.6F));
        p_right_arm.addChild("right_arm_f0", ModelPartBuilder.create().uv(80, 17)
                .cuboid(-1.5F, -0.5F, 0.0F, 3.0F, 9.0F, 0.4F),
                ModelTransform.of(-2.0F, 0.6F, 0.0F, 0.0F, 0.0F, -1.2F));
        p_right_arm.addChild("right_arm_f1", ModelPartBuilder.create().uv(16, 17)
                .cuboid(-1.5F, -0.5F, 0.06F, 3.0F, 10.0F, 0.4F),
                ModelTransform.of(-4.5F, 0.6F, 0.0F, 0.0F, 0.0F, -1.15F));
        p_right_arm.addChild("right_arm_f2", ModelPartBuilder.create().uv(112, 0)
                .cuboid(-1.5F, -0.5F, 0.12F, 3.0F, 11.0F, 0.4F),
                ModelTransform.of(-7.0F, 0.6F, 0.0F, 0.0F, 0.0F, -1.1F));
        p_right_arm.addChild("right_arm_f3", ModelPartBuilder.create().uv(96, 0)
                .cuboid(-1.5F, -0.5F, 0.18F, 3.0F, 12.0F, 0.4F),
                ModelTransform.of(-9.3F, 0.6F, 0.0F, 0.0F, 0.0F, -1.05F));
        p_right_fore.addChild("right_fore_f0", ModelPartBuilder.create().uv(80, 0)
                .cuboid(-1.5F, -0.5F, 0.0F, 3.0F, 13.0F, 0.4F),
                ModelTransform.of(-1.5F, 0.6F, 0.2F, 0.0F, 0.0F, 1.22F));
        p_right_fore.addChild("right_fore_f1", ModelPartBuilder.create().uv(64, 0)
                .cuboid(-1.5F, -0.5F, 0.06F, 3.0F, 14.0F, 0.4F),
                ModelTransform.of(-3.5F, 0.6F, 0.2F, 0.0F, 0.0F, 1.24F));
        p_right_fore.addChild("right_fore_f2", ModelPartBuilder.create().uv(32, 0)
                .cuboid(-1.5F, -0.5F, 0.12F, 3.0F, 15.0F, 0.4F),
                ModelTransform.of(-5.5F, 0.6F, 0.2F, 0.0F, 0.0F, 1.25F));
        p_right_fore.addChild("right_fore_f3", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-1.5F, -0.5F, 0.18F, 3.0F, 16.0F, 0.4F),
                ModelTransform.of(-7.5F, 0.6F, 0.2F, 0.0F, 0.0F, 1.26F));
        p_right_fore.addChild("right_fore_f4", ModelPartBuilder.create().uv(8, 0)
                .cuboid(-1.5F, -0.5F, 0.24F, 3.0F, 16.0F, 0.4F),
                ModelTransform.of(-9.5F, 0.6F, 0.2F, 0.0F, 0.0F, 1.27F));
        p_right_fore.addChild("right_fore_f5", ModelPartBuilder.create().uv(40, 0)
                .cuboid(-1.5F, -0.5F, 0.3F, 3.0F, 15.0F, 0.4F),
                ModelTransform.of(-11.3F, 0.6F, 0.2F, 0.0F, 0.0F, 1.28F));
        p_right_low.addChild("right_low_f0", ModelPartBuilder.create().uv(112, 17)
                .cuboid(-1.5F, -0.5F, 0.0F, 3.0F, 7.0F, 0.4F),
                ModelTransform.pivot(-2.0F, 0.6F, 0.0F));
        p_right_low.addChild("right_low_f1", ModelPartBuilder.create().uv(88, 17)
                .cuboid(-1.5F, -0.5F, 0.06F, 3.0F, 9.0F, 0.4F),
                ModelTransform.of(-4.0F, 0.6F, 0.0F, 0.0F, 0.0F, 0.02F));
        p_right_low.addChild("right_low_f2", ModelPartBuilder.create().uv(24, 17)
                .cuboid(-1.5F, -0.5F, 0.12F, 3.0F, 10.0F, 0.4F),
                ModelTransform.of(-6.0F, 0.6F, 0.0F, 0.0F, 0.0F, 0.04F));
        p_right_low.addChild("right_low_f3", ModelPartBuilder.create().uv(120, 0)
                .cuboid(-1.5F, -0.5F, 0.18F, 3.0F, 11.0F, 0.4F),
                ModelTransform.of(-8.0F, 0.6F, 0.0F, 0.0F, 0.0F, 0.06F));
        p_right_low.addChild("right_low_f4", ModelPartBuilder.create().uv(32, 17)
                .cuboid(-1.5F, -0.5F, 0.24F, 3.0F, 10.0F, 0.4F),
                ModelTransform.of(-9.6F, 0.6F, 0.0F, 0.0F, 0.0F, 0.08F));
        ModelPartData p_left_arm = root.addChild("left_arm", ModelPartBuilder.create().uv(92, 29)
                .cuboid(0.0F, -1.0F, -0.7F, 10.0F, 2.0F, 1.4F),
                ModelTransform.of(2.0F, 1.5F, 3.8F, 0.0F, -0.45F, -1.3F));
        ModelPartData p_left_fore = p_left_arm.addChild("left_fore", ModelPartBuilder.create().uv(0, 35)
                .cuboid(0.0F, -1.0F, -0.7F, 12.0F, 1.6F, 1.2F),
                ModelTransform.of(9.6F, 0.0F, 0.3F, 0.0F, -0.0F, 2.45F));
        ModelPartData p_left_low = root.addChild("left_low", ModelPartBuilder.create().uv(58, 35)
                .cuboid(0.0F, -1.0F, -0.7F, 10.0F, 1.4F, 1.0F),
                ModelTransform.of(2.2F, 6.5F, 3.6F, 0.0F, -0.45F, -0.1F));
        p_left_arm.addChild("left_arm_cog", ModelPartBuilder.create().uv(22, 29)
                .cuboid(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 0.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.6F));
        p_left_fore.addChild("left_fore_cog", ModelPartBuilder.create().uv(28, 35)
                .cuboid(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.6F));
        p_left_arm.addChild("left_arm_f0", ModelPartBuilder.create().uv(96, 17)
                .cuboid(-1.5F, -0.5F, 0.0F, 3.0F, 9.0F, 0.4F),
                ModelTransform.of(2.0F, 0.6F, 0.0F, 0.0F, 0.0F, 1.2F));
        p_left_arm.addChild("left_arm_f1", ModelPartBuilder.create().uv(40, 17)
                .cuboid(-1.5F, -0.5F, 0.06F, 3.0F, 10.0F, 0.4F),
                ModelTransform.of(4.5F, 0.6F, 0.0F, 0.0F, 0.0F, 1.15F));
        p_left_arm.addChild("left_arm_f2", ModelPartBuilder.create().uv(0, 17)
                .cuboid(-1.5F, -0.5F, 0.12F, 3.0F, 11.0F, 0.4F),
                ModelTransform.of(7.0F, 0.6F, 0.0F, 0.0F, 0.0F, 1.1F));
        p_left_arm.addChild("left_arm_f3", ModelPartBuilder.create().uv(104, 0)
                .cuboid(-1.5F, -0.5F, 0.18F, 3.0F, 12.0F, 0.4F),
                ModelTransform.of(9.3F, 0.6F, 0.0F, 0.0F, 0.0F, 1.05F));
        p_left_fore.addChild("left_fore_f0", ModelPartBuilder.create().uv(88, 0)
                .cuboid(-1.5F, -0.5F, 0.0F, 3.0F, 13.0F, 0.4F),
                ModelTransform.of(1.5F, 0.6F, 0.2F, 0.0F, 0.0F, -1.22F));
        p_left_fore.addChild("left_fore_f1", ModelPartBuilder.create().uv(72, 0)
                .cuboid(-1.5F, -0.5F, 0.06F, 3.0F, 14.0F, 0.4F),
                ModelTransform.of(3.5F, 0.6F, 0.2F, 0.0F, 0.0F, -1.24F));
        p_left_fore.addChild("left_fore_f2", ModelPartBuilder.create().uv(48, 0)
                .cuboid(-1.5F, -0.5F, 0.12F, 3.0F, 15.0F, 0.4F),
                ModelTransform.of(5.5F, 0.6F, 0.2F, 0.0F, 0.0F, -1.25F));
        p_left_fore.addChild("left_fore_f3", ModelPartBuilder.create().uv(16, 0)
                .cuboid(-1.5F, -0.5F, 0.18F, 3.0F, 16.0F, 0.4F),
                ModelTransform.of(7.5F, 0.6F, 0.2F, 0.0F, 0.0F, -1.26F));
        p_left_fore.addChild("left_fore_f4", ModelPartBuilder.create().uv(24, 0)
                .cuboid(-1.5F, -0.5F, 0.24F, 3.0F, 16.0F, 0.4F),
                ModelTransform.of(9.5F, 0.6F, 0.2F, 0.0F, 0.0F, -1.27F));
        p_left_fore.addChild("left_fore_f5", ModelPartBuilder.create().uv(56, 0)
                .cuboid(-1.5F, -0.5F, 0.3F, 3.0F, 15.0F, 0.4F),
                ModelTransform.of(11.3F, 0.6F, 0.2F, 0.0F, 0.0F, -1.28F));
        p_left_low.addChild("left_low_f0", ModelPartBuilder.create().uv(120, 17)
                .cuboid(-1.5F, -0.5F, 0.0F, 3.0F, 7.0F, 0.4F),
                ModelTransform.pivot(2.0F, 0.6F, 0.0F));
        p_left_low.addChild("left_low_f1", ModelPartBuilder.create().uv(104, 17)
                .cuboid(-1.5F, -0.5F, 0.06F, 3.0F, 9.0F, 0.4F),
                ModelTransform.of(4.0F, 0.6F, 0.0F, 0.0F, 0.0F, -0.02F));
        p_left_low.addChild("left_low_f2", ModelPartBuilder.create().uv(48, 17)
                .cuboid(-1.5F, -0.5F, 0.12F, 3.0F, 10.0F, 0.4F),
                ModelTransform.of(6.0F, 0.6F, 0.0F, 0.0F, 0.0F, -0.04F));
        p_left_low.addChild("left_low_f3", ModelPartBuilder.create().uv(8, 17)
                .cuboid(-1.5F, -0.5F, 0.18F, 3.0F, 11.0F, 0.4F),
                ModelTransform.of(8.0F, 0.6F, 0.0F, 0.0F, 0.0F, -0.06F));
        p_left_low.addChild("left_low_f4", ModelPartBuilder.create().uv(56, 17)
                .cuboid(-1.5F, -0.5F, 0.24F, 3.0F, 10.0F, 0.4F),
                ModelTransform.of(9.6F, 0.6F, 0.0F, 0.0F, 0.0F, -0.08F));
        return TexturedModelData.of(data, 128, 64);
    }
}
