package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenLeviathanEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/**
 * Serpente marinha cúbica própria. As oscilações dos segmentos produzem
 * movimento ondulatório sem depender de animações ou modelos externos.
 */
public final class VerdenLeviathanModel extends EntityModel<VerdenLeviathanEntity> {
    public static final EntityModelLayer LAYER =
            new EntityModelLayer(Identifier.of("verden_world", "leviathan"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart[] spine = new ModelPart[7];
    private final ModelPart tailFin;
    private final ModelPart leftFin;
    private final ModelPart rightFin;
    private final ModelPart jaw;

    public VerdenLeviathanModel(ModelPart root) {
        this.root = root;
        head = root.getChild("head");
        jaw = head.getChild("jaw");
        for (int i = 0; i < spine.length; i++) spine[i] = root.getChild("spine_" + i);
        tailFin = root.getChild("tail_fin");
        leftFin = root.getChild("left_fin");
        rightFin = root.getChild("right_fin");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        ModelPartData head = root.addChild("head", ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-6.0F, -5.0F, -7.0F, 12.0F, 10.0F, 12.0F)
                        .uv(48, 0).cuboid(-4.0F, -2.0F, -11.0F, 8.0F, 5.0F, 5.0F)
                        .uv(76, 0).cuboid(-5.0F, -6.0F, -4.0F, 2.0F, 2.0F, 2.0F)
                        .cuboid(3.0F, -6.0F, -4.0F, 2.0F, 2.0F, 2.0F),
                ModelTransform.pivot(0.0F, 0.0F, -17.0F));
        head.addChild("crest", ModelPartBuilder.create().uv(88, 0)
                        .cuboid(-2.0F, -9.0F, -1.0F, 4.0F, 4.0F, 7.0F),
                ModelTransform.NONE);
        head.addChild("jaw", ModelPartBuilder.create().uv(48, 16)
                        .cuboid(-4.0F, 2.0F, -10.0F, 8.0F, 2.0F, 7.0F),
                ModelTransform.NONE);

        float[] widths = {5.0F, 5.5F, 6.0F, 6.0F, 5.0F, 3.8F, 2.5F};
        for (int i = 0; i < widths.length; i++) {
            float width = widths[i];
            float height = i < 4 ? 8.0F : 6.0F;
            float length = i == 6 ? 8.0F : 7.0F;
            ModelPartBuilder segment = ModelPartBuilder.create()
                    .uv(0, 28 + (i % 3) * 10)
                    .cuboid(-width, -height / 2.0F, -length / 2.0F,
                            width * 2.0F, height, length);
            root.addChild("spine_" + i, segment,
                    ModelTransform.pivot(0.0F, 0.0F, -9.0F + i * 7.0F));
        }

        root.addChild("left_fin", ModelPartBuilder.create().uv(96, 16)
                        .cuboid(-11.0F, 0.0F, -3.0F, 11.0F, 2.0F, 7.0F),
                ModelTransform.pivot(-5.0F, 2.0F, -1.0F));
        root.addChild("right_fin", ModelPartBuilder.create().uv(96, 16)
                        .cuboid(0.0F, 0.0F, -3.0F, 11.0F, 2.0F, 7.0F),
                ModelTransform.pivot(5.0F, 2.0F, -1.0F));
        root.addChild("tail_fin", ModelPartBuilder.create().uv(96, 32)
                        .cuboid(-1.5F, -1.0F, 0.0F, 3.0F, 12.0F, 8.0F)
                        .cuboid(-5.0F, 3.0F, 2.0F, 10.0F, 3.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 39.0F));
        return TexturedModelData.of(data, 128, 128);
    }

    @Override
    public void setAngles(VerdenLeviathanEntity entity, float limbAngle, float limbDistance,
                          float animationProgress, float headYaw, float headPitch) {
        head.yaw = headYaw * 0.017453292F * 0.55F;
        head.pitch = headPitch * 0.017453292F * 0.45F;
        // Movimento sutil da mandíbula dá vida à cabeça sem depender de animação externa.
        jaw.pitch = 0.035F + Math.max(0.0F, MathHelper.sin(animationProgress * 0.11F)) * 0.14F;
        float swim = animationProgress * 0.16F;
        float amplitude = 0.10F + Math.min(1.0F, limbDistance) * 0.13F;
        for (int i = 0; i < spine.length; i++) {
            float phase = swim - i * 0.58F;
            spine[i].yaw = MathHelper.sin(phase) * amplitude * (0.7F + i * 0.12F);
            spine[i].roll = MathHelper.cos(phase) * 0.035F;
        }
        tailFin.yaw = spine[6].yaw * 1.8F;
        tailFin.pitch = MathHelper.sin(swim - 3.2F) * 0.12F;
        leftFin.roll = 0.12F + MathHelper.sin(swim) * 0.08F;
        rightFin.roll = -0.12F - MathHelper.sin(swim) * 0.08F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        root.render(matrices, vertices, light, overlay, color);
    }
}
