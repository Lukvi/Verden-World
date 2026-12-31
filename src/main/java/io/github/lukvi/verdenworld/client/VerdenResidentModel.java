package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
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
 * Modelo humanoide cúbico próprio dos habitantes de Verden.
 * Usa ModelPart como base técnica, mas não instancia PlayerEntityModel nem camadas vanilla.
 */
public final class VerdenResidentModel extends EntityModel<VerdenResidentEntity> {
    public static final EntityModelLayer LAYER =
            new EntityModelLayer(Identifier.of("verden_world", "resident"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart patrolShield;
    private final ModelPart patrolSpear;
    private final ModelPart vendorCap;
    private final ModelPart vendorApron;

    private final java.util.Map<String, ModelPart> extras = new java.util.HashMap<>();

    public VerdenResidentModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.patrolShield = leftArm.getChild("patrol_shield");
        this.patrolSpear = rightArm.getChild("patrol_spear");
        this.vendorCap = head.getChild("vendor_cap");
        this.vendorApron = body.getChild("vendor_apron");
        for (String name : ResidentLooks.HEAD) extras.put(name, head.getChild(name));
        for (String name : ResidentLooks.BODY) extras.put(name, body.getChild(name));
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        // Cabeça cúbica ligeiramente maior em relação ao tronco para a leitura estilizada.
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 0)
                        .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        head.addChild("vendor_cap", ModelPartBuilder.create().uv(32, 0)
                        .cuboid(-3.5F, -8.0F, -3.5F, 7.0F, 1.0F, 7.0F)
                        .uv(48, 48).cuboid(-2.0F, -10.0F, -2.0F, 4.0F, 2.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(16, 16)
                        .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        body.addChild("vendor_apron", ModelPartBuilder.create().uv(0, 32)
                        .cuboid(-3.0F, 1.0F, -2.45F, 6.0F, 9.0F, 0.8F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData rightArm = root.addChild("right_arm", ModelPartBuilder.create().uv(40, 16)
                        .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
        rightArm.addChild("patrol_spear", ModelPartBuilder.create().uv(56, 48)
                        .cuboid(-0.5F, -15.0F, -0.5F, 1.0F, 15.0F, 1.0F),
                ModelTransform.pivot(0.0F, 10.0F, -2.0F));
        ModelPartData leftArm = root.addChild("left_arm", ModelPartBuilder.create().uv(32, 48)
                        .cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        leftArm.addChild("patrol_shield", ModelPartBuilder.create().uv(48, 32)
                        .cuboid(-3.0F, -4.0F, -1.0F, 6.0F, 8.0F, 1.0F),
                ModelTransform.pivot(0.0F, 6.0F, -2.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(0, 16)
                        .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(16, 48)
                        .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(1.9F, 12.0F, 0.0F));
        ResidentLooks.addExtras(head, body);
        return TexturedModelData.of(data, 128, 128);
    }

    ModelPart head() { return head; }

    ModelPart body() { return body; }

    ModelPart arm(boolean right) { return right ? rightArm : leftArm; }

    ModelPart leg(boolean right) { return right ? rightLeg : leftLeg; }

    @Override
    public void setAngles(VerdenResidentEntity entity, float limbAngle, float limbDistance,
                          float animationProgress, float headYaw, float headPitch) {
        head.yaw = headYaw * 0.017453292F;
        boolean patrol = ResidentProfile.NAGDAAR_PATROL.id().equals(entity.getProfileId());
        patrolShield.visible = patrol;
        patrolSpear.visible = patrol;
        boolean vendor = ResidentProfile.MARKET_VENDOR.id().equals(entity.getProfileId());
        boolean tavernHost = ResidentProfile.VILLAES_TAVERN_HOST.id().equals(entity.getProfileId());
        // Lina compartilha os acessórios estruturais do avental, mas mantém sua textura própria.
        vendorCap.visible = vendor || tavernHost;
        vendorApron.visible = vendor || tavernHost;
        // A aparência esconde o que a pessoa não usa (chapéu, barba, capa...).
        java.util.Set<String> hidden = ResidentLooks.hidden(VerdenResidentRenderer.lookOf(entity));
        extras.forEach((name, part) -> part.visible = !hidden.contains(name));
        vendorCap.visible &= !hidden.contains("vendor_cap");
        vendorApron.visible = !hidden.contains("vendor_apron");
        patrolShield.visible &= !hidden.contains("patrol_shield");
        patrolSpear.visible &= !hidden.contains("patrol_spear");
        ResidentPeople people = ResidentPeople.of(entity);
        // Pandarinos têm pelagem no lugar de nariz, cabelo e barba; anões sempre têm barba.
        if (people == ResidentPeople.PANDAREN)
            for (String name : new String[] {"nose", "hair_long", "hair_sides", "bun", "beard"}) extras.get(name).visible = false;
        if (people == ResidentPeople.DWARF) extras.get("beard").visible = true;
        // Crianças: cabeça maior em relação ao corpo, e sem barba.
        float headSize = entity.isBaby() ? 1.3F : 1.0F;
        head.xScale = headSize;
        head.yScale = headSize;
        head.zScale = headSize;
        if (entity.isBaby()) extras.forEach((name, part) -> part.visible &= !name.contains("beard"));
        head.pitch = headPitch * 0.017453292F;
        head.roll = MathHelper.sin(animationProgress * 0.035F) * 0.018F;
        body.yaw = MathHelper.sin(animationProgress * 0.025F) * 0.012F;

        float walk = Math.min(1.0F, limbDistance);
        rightArm.pitch = MathHelper.cos(limbAngle * 0.6662F + (float) Math.PI)
                * 2.0F * walk * 0.5F;
        leftArm.pitch = MathHelper.cos(limbAngle * 0.6662F)
                * 2.0F * walk * 0.5F;
        rightLeg.pitch = MathHelper.cos(limbAngle * 0.6662F)
                * 1.4F * walk;
        leftLeg.pitch = MathHelper.cos(limbAngle * 0.6662F + (float) Math.PI)
                * 1.4F * walk;

        // Sentado numa banqueta ou montado: pernas para a frente.
        rightLeg.yaw = entity.hasVehicle() ? 0.25F : 0.0F;
        leftLeg.yaw = entity.hasVehicle() ? -0.25F : 0.0F;
        if (entity.hasVehicle()) {
            rightLeg.pitch = -1.42F;
            leftLeg.pitch = -1.42F;
        }

        extras.get("cape").pitch = 0.08F + walk * 0.55F;

        // O gesto de atendimento é discreto e exclusivo do perfil de comerciante.
        rightArm.yaw = 0.0F;
        rightArm.roll = 0.0F;
        leftArm.yaw = 0.0F;
        leftArm.roll = 0.0F;
        if (ResidentProfile.MARKET_VENDOR.id().equals(entity.getProfileId())) {
            rightArm.pitch += MathHelper.sin(animationProgress * 0.075F) * 0.12F;
        } else if (ResidentProfile.VILLAES_TAVERN_HOST.id().equals(entity.getProfileId())
                && walk < 0.15F) {
            // Lina mantém uma saudação baixa e acolhedora quando está parada;
            // ao caminhar, os braços voltam à passada normal.
            float greeting = animationProgress * 0.055F;
            rightArm.pitch = -0.42F + MathHelper.sin(greeting) * 0.10F;
            rightArm.roll = -0.28F + MathHelper.cos(greeting) * 0.08F;
            rightArm.yaw = MathHelper.sin(greeting * 0.7F) * 0.16F;
        }
        if (entity.getId() == DialogueActing.entity && walk < 0.15F)
            DialogueActing.pose(head, rightArm, leftArm, animationProgress);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        root.render(matrices, vertices, light, overlay, color);
    }
}
