package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Quadrúpede cúbico compartilhado pelo cervo e pelo javali; filhotes são desenhados menores. */
public final class FaunaModel<T extends MobEntity> extends EntityModel<T> {
    public static final EntityModelLayer DEER = new EntityModelLayer(Identifier.of("verden_world", "deer"), "main");
    public static final EntityModelLayer BOAR = new EntityModelLayer(Identifier.of("verden_world", "boar"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;

    private final ModelPart[] antlers;

    public FaunaModel(ModelPart root, boolean horned) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("left_front_leg");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.antlers = horned
                ? new ModelPart[] {head.getChild("antler_r"), head.getChild("antler_l")}
                : new ModelPart[0];
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance,
                          float animationProgress, float headYaw, float headPitch) {
        // Só parte dos adultos tem galhada; a escolha é fixa para cada animal.
        boolean stag = !child && (entity.getUuid().getLeastSignificantBits() & 1L) == 0L;
        for (ModelPart antler : antlers) antler.visible = stag;
        head.yaw = headYaw * 0.017453292F;
        head.pitch = head.getDefaultTransform().pitch + headPitch * 0.017453292F;
        float swing = MathHelper.cos(limbAngle * 0.6662F) * 1.2F * limbDistance;
        rightFrontLeg.pitch = swing;
        leftHindLeg.pitch = swing;
        leftFrontLeg.pitch = -swing;
        rightHindLeg.pitch = -swing;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        matrices.push();
        if (child) {
            matrices.translate(0.0F, 0.75F, 0.0F);
            matrices.scale(0.5F, 0.5F, 0.5F);
        }
        root.render(matrices, vertices, light, overlay, color);
        matrices.pop();
    }
}
