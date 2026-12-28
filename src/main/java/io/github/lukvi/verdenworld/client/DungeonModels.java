package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenAmalgamEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

/** Geometria do Amálgama, dos tentáculos e de Razor. Peles em tools/arte/masmorras.py. */
final class DungeonModels {
    private DungeonModels() { }

    private static ModelPartData box(ModelPartData parent, String name, int u, int v,
                                     float x, float y, float z, float w, float h, float d, ModelTransform at) {
        return parent.addChild(name, ModelPartBuilder.create().uv(u, v).cuboid(x, y, z, w, h, d), at);
    }

    /** Corrente de quatro gomos cada vez mais finos. */
    private static void chain(ModelPartData parent, String name, float x, float y, float z, float pitch, float roll) {
        ModelPartData part = box(parent, name + "0", 90, 44, -1.5F, -7.0F, -1.5F, 3, 7, 3,
                ModelTransform.of(x, y, z, pitch, 0.0F, roll));
        for (int i = 1; i < 4; i++) {
            float side = i < 2 ? 3.0F : 2.0F;
            part = box(part, name + i, i < 2 ? 90 : 104, i < 2 ? 56 : 44, -side / 2, -7.0F, -side / 2, side, 7, side,
                    ModelTransform.of(0.0F, -6.5F, 0.0F, 0.35F, 0.0F, roll * 0.4F));
        }
    }

    static TexturedModelData amalgam() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        box(root, "hips", 0, 28, -6, -7, -4, 12, 8, 8, ModelTransform.pivot(0, 5, 0));
        ModelPartData body = box(root, "body", 0, 0, -9, -13, -6, 18, 14, 12,
                ModelTransform.of(0, -1, 0, 0.25F, 0, 0));
        box(body, "core", 108, 56, -3, -9, -7.2F, 6, 6, 2, ModelTransform.NONE);
        ModelPartData head = box(body, "head", 64, 0, -5, -6, -8, 10, 9, 9,
                ModelTransform.of(0, -13, -5, -0.25F, 0, 0));
        box(head, "snout", 64, 20, -3, -2, -14, 6, 4, 6, ModelTransform.NONE);
        box(head, "upper_teeth", 96, 30, -2.5F, 2, -13.5F, 5, 1, 5, ModelTransform.NONE);
        box(head, "jaw", 96, 20, -2.5F, 0, -6, 5, 2, 6, ModelTransform.of(0, 2.5F, -7, 0.3F, 0, 0));
        box(head, "right_ear", 108, 8, -1, -5, -1, 2, 5, 2, ModelTransform.of(-3.5F, -6, -2, -0.2F, 0, -0.25F));
        box(head, "left_ear", 108, 8, -1, -5, -1, 2, 5, 2, ModelTransform.of(3.5F, -6, -2, -0.2F, 0, 0.25F));
        box(head, "right_eye", 118, 0, -4, -3, -8.3F, 2, 1, 1, ModelTransform.NONE);
        box(head, "left_eye", 118, 0, 2, -3, -8.3F, 2, 1, 1, ModelTransform.NONE);
        for (int side : new int[]{-1, 1}) {
            String name = side < 0 ? "right" : "left";
            ModelPartData arm = box(body, name + "_arm", 0, 44, -3, -2, -3, 6, 12, 6,
                    ModelTransform.of(side * 12.0F, -10, 0, -0.25F, 0, -side * 0.12F));
            ModelPartData fore = box(arm, name + "_fore", 26, 44, -3.5F, 0, -3.5F, 7, 13, 7,
                    ModelTransform.of(0, 9, 0, -0.25F, 0, 0));
            for (int claw = -1; claw <= 1; claw++)
                box(fore, name + "_claw" + claw, 56, 44, -0.5F, 0, -1, 1, 5, 2,
                        ModelTransform.of(claw * 2.4F, 12, -2, -0.4F, 0, 0));
            ModelPartData leg = box(root, name + "_leg", 0, 66, -3.5F, -1, -4, 7, 11, 8,
                    ModelTransform.pivot(side * 6.0F, 4, 0));
            box(leg, name + "_shin", 32, 66, -2.5F, 0, -2.5F, 5, 10, 5, ModelTransform.pivot(0, 9, 1));
            box(leg, name + "_foot", 54, 66, -3.5F, 0, -6.5F, 7, 3, 9, ModelTransform.pivot(0, 17, 1));
            chain(body, name + "_back", side * 5.0F, -11, 5, -0.7F, side * 0.45F);
            chain(body, name + "_side", side * 8.0F, -4, 4, -1.1F, side * 1.1F);
            chain(body, name + "_top", side * 8.0F, -13, 1, -0.2F, side * 0.7F);
        }
        return TexturedModelData.of(data, 128, 128);
    }

    static TexturedModelData tentacle() {
        ModelData data = new ModelData();
        ModelPartData part = box(data.getRoot(), "seg0", 0, 0, -4, -7, -4, 8, 7, 8, ModelTransform.pivot(0, 24, 0));
        float[] sides = {7, 6, 5, 4, 3, 2};
        for (int i = 1; i <= sides.length; i++) {
            float side = sides[i - 1];
            part = box(part, "seg" + i, i <= 3 ? 32 : 0, i <= 3 ? (i - 1) * 14 : 16 + (i - 4) * 12,
                    -side / 2, -7, -side / 2, side, 7, side, ModelTransform.pivot(0, -6.5F, 0));
        }
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData razor() {
        ModelData data = BipedEntityModel.getModelData(Dilation.NONE, 0.0F);
        ModelPartData root = data.getRoot();
        ModelPartData head = root.getChild("head");
        box(head, "brim", 64, 0, -6, -9, -6, 12, 1, 12, ModelTransform.NONE);
        box(head, "crown", 64, 16, -4, -17, -4, 8, 8, 8, ModelTransform.NONE);
        ModelPartData body = root.getChild("body");
        box(body, "coat_back", 64, 34, -4.5F, 0, 0, 9, 11, 1, ModelTransform.of(0, 11, 1.6F, 0.08F, 0, 0));
        box(body, "coat_right", 86, 34, -1, 0, -2, 1, 11, 4, ModelTransform.of(-3.6F, 11, 0, 0, 0, 0.08F));
        box(body, "coat_left", 86, 34, 0, 0, -2, 1, 11, 4, ModelTransform.of(3.6F, 11, 0, 0, 0, -0.08F));
        box(body, "collar", 98, 34, -4.5F, -1.5F, 0.5F, 9, 3, 2, ModelTransform.NONE);
        return TexturedModelData.of(data, 128, 64);
    }

    static final class Amalgam extends EntityModel<VerdenAmalgamEntity> {
        private final ModelPart root;
        private final ModelPart body;
        private final ModelPart head;
        private final ModelPart jaw;
        private final ModelPart core;
        private final ModelPart rightArm;
        private final ModelPart leftArm;
        private final ModelPart rightLeg;
        private final ModelPart leftLeg;
        private final List<ModelPart> tentacles = new ArrayList<>();

        Amalgam(ModelPart root) {
            this.root = root;
            body = root.getChild("body");
            head = body.getChild("head");
            jaw = head.getChild("jaw");
            core = body.getChild("core");
            rightArm = body.getChild("right_arm");
            leftArm = body.getChild("left_arm");
            rightLeg = root.getChild("right_leg");
            leftLeg = root.getChild("left_leg");
            for (String name : new String[]{"right_back", "left_back", "right_side", "left_side", "right_top", "left_top"}) {
                ModelPart part = body.getChild(name + "0");
                tentacles.add(part);
                for (int i = 1; i < 4; i++) {
                    part = part.getChild(name + i);
                    tentacles.add(part);
                }
            }
        }

        @Override
        public void setAngles(VerdenAmalgamEntity entity, float limbAngle, float limbDistance,
                              float age, float headYaw, float headPitch) {
            boolean open = entity.coreOpen();
            float walk = Math.min(1.0F, limbDistance);
            float swing = MathHelper.cos(limbAngle * 0.4F) * walk;
            float smash = MathHelper.sin(handSwingProgress * (float) Math.PI);
            core.visible = open;
            body.pitch = open ? 0.75F : 0.25F + MathHelper.sin(age * 0.06F) * 0.04F + smash * 0.35F;
            head.yaw = headYaw * 0.0175F;
            head.pitch = headPitch * 0.0175F - 0.25F + (open ? 0.6F : 0.0F);
            jaw.pitch = 0.3F + (open ? 0.5F : Math.max(0.0F, MathHelper.sin(age * 0.09F)) * 0.25F) + smash * 0.5F;
            rightArm.pitch = -0.25F - swing * 0.7F - smash * 2.2F;
            leftArm.pitch = -0.25F + swing * 0.7F - smash * 2.2F;
            rightLeg.pitch = swing * 0.9F;
            leftLeg.pitch = -swing * 0.9F;
            for (int i = 0; i < tentacles.size(); i++) {
                ModelPart part = tentacles.get(i);
                float wave = MathHelper.sin(age * (open ? 0.05F : 0.13F) + i * 0.9F) * 0.22F;
                if (i % 4 == 0) part.yaw = wave;
                else {
                    part.pitch = 0.35F + wave;
                    part.yaw = MathHelper.cos(age * 0.08F + i) * 0.18F;
                }
            }
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
            root.render(matrices, vertices, light, overlay, color);
        }
    }

    static final class Tentacle<T extends MobEntity> extends EntityModel<T> {
        private final ModelPart root;
        private final List<ModelPart> segments = new ArrayList<>();

        Tentacle(ModelPart root) {
            this.root = root;
            ModelPart part = root.getChild("seg0");
            for (int i = 1; i <= 6; i++) {
                part = part.getChild("seg" + i);
                segments.add(part);
            }
        }

        @Override
        public void setAngles(T entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            float lash = MathHelper.sin(handSwingProgress * (float) Math.PI);
            for (int i = 0; i < segments.size(); i++) {
                ModelPart part = segments.get(i);
                part.pitch = MathHelper.sin(age * 0.12F + i * 0.8F + entity.getId()) * 0.2F - lash * 0.45F;
                part.roll = MathHelper.cos(age * 0.09F + i * 0.7F + entity.getId()) * 0.2F;
            }
            segments.getFirst().yaw = headYaw * 0.0175F;
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
            root.render(matrices, vertices, light, overlay, color);
        }
    }
}
