package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.VerdenMarieEntity;
import io.github.lukvi.verdenworld.entity.VerdenMentorEntity;
import io.github.lukvi.verdenworld.entity.VerdenScholarEntity;
import io.github.lukvi.verdenworld.event.AcademyService;
import io.github.lukvi.verdenworld.event.LegendService;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Marie, Asas de Ferro, gente da Academia, as asas e o planar. Peles em tools/arte/lendas.py. */
final class LegendClient {
    private static final EntityModelLayer MARIE = layer("marie");
    private static final EntityModelLayer DAN = layer("asas_de_ferro");
    private static final EntityModelLayer SCHOLAR = layer("scholar");
    private static final EntityModelLayer WINGS = layer("iron_wings");
    /** 0 humano, 1 elfo, 2 anão, 3 pandarino; escala de cada um, na ordem de AcademyService.PEOPLE. */
    private static final int[] RACE = {0, 0, 1, 2, 0, 0, 1, 2, 3, 0, 1, 0};
    private static final float[] SIZE = {1.04F, 1.0F, 1.06F, 0.8F, 0.86F, 0.82F, 0.9F, 0.74F, 0.72F, 0.9F, 0.85F, 0.84F};

    private LegendClient() { }

    private static EntityModelLayer layer(String name) {
        return new EntityModelLayer(VerdenWorldMod.id(name), "main");
    }

    private static Identifier skin(String name) {
        return VerdenWorldMod.id("textures/entity/v2/" + name + ".png");
    }

    static void register() {
        EntityModelLayerRegistry.registerModelLayer(MARIE, LegendClient::marie);
        EntityModelLayerRegistry.registerModelLayer(DAN, LegendClient::dan);
        EntityModelLayerRegistry.registerModelLayer(SCHOLAR, LegendClient::scholar);
        EntityModelLayerRegistry.registerModelLayer(WINGS, IronWingsGeometry::data);
        EntityRendererRegistry.register(LegendService.MARIE, Marie::new);
        EntityRendererRegistry.register(LegendService.DAN, Dan::new);
        EntityRendererRegistry.register(AcademyService.SCHOLAR, Scholar::new);
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof PlayerEntityRenderer player)
                helper.register(new Wings<>(player, context.getPart(WINGS), true));
        });
        // Agachado no ar, de asas: plana para onde olha.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ClientPlayerEntity player = client.player;
            if (player == null || !player.isSneaking() || player.isOnGround() || player.getAbilities().flying
                    || player.isTouchingWater() || player.getVelocity().y > -0.1D
                    || !player.getEquippedStack(EquipmentSlot.CHEST).isOf(MedievalContent.ASAS_DE_FERRO)) return;
            Vec3d look = player.getRotationVector();
            player.setVelocity(look.x * 0.6D, -0.12D, look.z * 0.6D);
        });
    }

    private static ModelPartData box(ModelPartData parent, String name, int u, int v,
                                     float x, float y, float z, float w, float h, float d, ModelTransform at) {
        return parent.addChild(name, ModelPartBuilder.create().uv(u, v).cuboid(x, y, z, w, h, d), at);
    }

    private static TexturedModelData marie() {
        ModelData data = BipedEntityModel.getModelData(Dilation.NONE, 0.0F);
        ModelPartData body = data.getRoot().getChild("body");
        box(body, "shoulders", 64, 0, -6, -0.5F, -3, 12, 5, 6, ModelTransform.NONE);
        box(body, "hood", 64, 12, -4.5F, -1.5F, 2, 9, 5, 4, ModelTransform.NONE);
        box(body, "cape", 64, 24, -7, 0, 2.5F, 14, 20, 1, ModelTransform.of(0, 0, 0, 0.14F, 0, 0));
        box(body, "clasp", 96, 24, -3, 3, -3.6F, 6, 2, 1, ModelTransform.NONE);
        return TexturedModelData.of(data, 128, 64);
    }

    private static TexturedModelData dan() {
        ModelData data = BipedEntityModel.getModelData(Dilation.NONE, 0.0F);
        ModelPartData root = data.getRoot();
        ModelPartData head = root.getChild("head");
        // Cabelo branco arrepiado.
        for (int i = 0; i < 4; i++)
            box(head, "tuft" + i, 64, 0, -1, -2.5F, -1, 2, 3, 2,
                    ModelTransform.of(-3 + i * 2, -8, i % 2 == 0 ? -2 : 1, i % 2 == 0 ? 0.35F : -0.3F, 0, -0.45F + i * 0.3F));
        ModelPartData right = root.getChild("right_arm");
        box(right, "gauntlet", 64, 8, -3.5F, 4, -2.5F, 5, 7, 5, ModelTransform.NONE);
        box(right, "knuckles", 64, 20, -3.5F, 10, -3, 5, 2, 6, ModelTransform.NONE);
        box(root.getChild("left_arm"), "gear", 88, 0, 2.5F, -2.5F, -3, 1, 6, 6, ModelTransform.NONE);
        box(root.getChild("body"), "pack", 88, 14, -3, 1, 2, 6, 6, 2, ModelTransform.NONE);
        // A lâmina que se projeta do antebraço, ombreira, gola e as abas do casaco.
        box(right, "blade", 104, 0, -2.5F, 9, -0.5F, 1, 12, 2, ModelTransform.NONE);
        box(root.getChild("left_arm"), "pauldron", 0, 32, -1.5F, -3, -2.5F, 5, 4, 5, ModelTransform.NONE);
        box(root.getChild("body"), "collar", 0, 42, -4.5F, -1, -2.5F, 9, 2, 5, ModelTransform.NONE);
        box(root.getChild("body"), "tail_right", 30, 32, -4.2F, 11, 1.6F, 4, 9, 1, ModelTransform.NONE);
        box(root.getChild("body"), "tail_left", 30, 32, 0.2F, 11, 1.6F, 4, 9, 1, ModelTransform.NONE);
        return TexturedModelData.of(data, 128, 64);
    }

    private static TexturedModelData scholar() {
        ModelData data = BipedEntityModel.getModelData(Dilation.NONE, 0.0F);
        ModelPartData root = data.getRoot();
        ModelPartData head = root.getChild("head");
        box(head, "elf_right", 64, 0, -6, -5, -1, 2, 2, 1, ModelTransform.of(0, 0, 0, 0, 0, 0.0F));
        box(head, "elf_left", 64, 0, 4, -5, -1, 2, 2, 1, ModelTransform.NONE);
        box(head, "panda_right", 72, 0, -5, -10, -1, 3, 3, 2, ModelTransform.NONE);
        box(head, "panda_left", 72, 0, 2, -10, -1, 3, 3, 2, ModelTransform.NONE);
        box(head, "beard", 84, 0, -3, -2, -5, 6, 6, 1, ModelTransform.NONE);
        box(head, "brim", 64, 8, -6, -8.5F, -6, 12, 1, 12, ModelTransform.NONE);
        box(head, "crown", 64, 22, -3, -12.5F, -3, 6, 4, 6, ModelTransform.NONE);
        box(root.getChild("body"), "robe", 0, 32, -4.5F, 10, -2.5F, 9, 11, 5, ModelTransform.NONE);
        return TexturedModelData.of(data, 128, 64);
    }

    /** Asas nas costas: sempre no Asas de Ferro; no jogador, só vestindo o item. */
    private static final class Wings<T extends LivingEntity, M extends BipedEntityModel<T>> extends FeatureRenderer<T, M> {
        private final ModelPart root;
        private final boolean worn;
        private final java.util.Map<LivingEntity, float[]> poses = new java.util.WeakHashMap<>();

        Wings(FeatureRendererContext<T, M> context, ModelPart root, boolean worn) {
            super(context);
            this.root = root;
            this.worn = worn;
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, T entity, float limbAngle,
                           float limbDistance, float tickDelta, float progress, float headYaw, float headPitch) {
            if (entity.isInvisible()
                    || worn && !entity.getEquippedStack(EquipmentSlot.CHEST).isOf(MedievalContent.ASAS_DE_FERRO)) return;
            // Abertas no ar ou no golpe, recolhidas no chão; a passagem de uma pose à outra é gradual.
            boolean spread = !entity.isOnGround() || entity.handSwingProgress > 0.0F;
            float[] state = poses.computeIfAbsent(entity, key -> new float[]{spread ? 1.0F : 0.0F, progress});
            float step = MathHelper.clamp(progress - state[1], 0.0F, 20.0F) * 0.18F;
            state[0] = MathHelper.clamp(state[0] + (spread ? step : -step), 0.0F, 1.0F);
            state[1] = progress;
            float beat = MathHelper.sin(progress * (spread ? 0.35F : 0.06F)) * (spread ? 0.16F : 0.02F);
            IronWingsGeometry.pose(root, state[0], beat);
            matrices.push();
            getContextModel().body.rotate(matrices);
            VertexConsumer buffer = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(skin("iron_wings")));
            root.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV);
            matrices.pop();
        }
    }

    private static final class Marie extends BipedEntityRenderer<VerdenMarieEntity, BipedEntityModel<VerdenMarieEntity>> {
        Marie(EntityRendererFactory.Context context) {
            super(context, new BipedEntityModel<>(context.getPart(MARIE)), 0.5F);
        }

        @Override
        public Identifier getTexture(VerdenMarieEntity entity) {
            return skin("marie");
        }
    }

    private static final class DanModel extends BipedEntityModel<VerdenMentorEntity> {
        DanModel(ModelPart root) {
            super(root);
        }

        @Override
        public void setAngles(VerdenMentorEntity entity, float limbAngle, float limbDistance, float progress,
                              float headYaw, float headPitch) {
            super.setAngles(entity, limbAngle, limbDistance, progress, headYaw, headPitch);
            boolean air = !entity.isOnGround(), fighting = entity.handSwingProgress > 0.0F;
            rightArm.getChild("blade").visible = air || fighting;
            if (!air) return;
            // No ar as pernas ficam para trás e o braço da lâmina vai à frente.
            rightLeg.pitch = 0.35F;
            leftLeg.pitch = 0.55F;
            leftArm.pitch = 0.3F;
            leftArm.roll = -0.25F;
            rightArm.pitch = fighting ? -1.55F : -0.5F;
        }
    }

    private static final class Dan extends BipedEntityRenderer<VerdenMentorEntity, DanModel> {
        Dan(EntityRendererFactory.Context context) {
            super(context, new DanModel(context.getPart(DAN)), 0.5F);
            addFeature(new Wings<>(this, context.getPart(WINGS), false));
        }

        @Override
        public Identifier getTexture(VerdenMentorEntity entity) {
            return skin("asas_de_ferro");
        }
    }

    private static final class ScholarModel extends BipedEntityModel<VerdenScholarEntity> {
        ScholarModel(ModelPart root) {
            super(root);
        }

        @Override
        public void setAngles(VerdenScholarEntity entity, float limbAngle, float limbDistance, float progress,
                              float headYaw, float headPitch) {
            super.setAngles(entity, limbAngle, limbDistance, progress, headYaw, headPitch);
            int who = entity.variant(), race = RACE[who];
            boolean professor = AcademyService.PEOPLE.get(who).lesson() != null;
            head.getChild("elf_right").visible = race == 1;
            head.getChild("elf_left").visible = race == 1;
            head.getChild("panda_right").visible = race == 3;
            head.getChild("panda_left").visible = race == 3;
            head.getChild("beard").visible = race == 2 || who == 0;
            head.getChild("brim").visible = professor && who != 1;
            head.getChild("crown").visible = professor && who != 1;
        }
    }

    private static final class Scholar extends BipedEntityRenderer<VerdenScholarEntity, ScholarModel> {
        Scholar(EntityRendererFactory.Context context) {
            super(context, new ScholarModel(context.getPart(SCHOLAR)), 0.45F);
        }

        @Override
        protected void scale(VerdenScholarEntity entity, MatrixStack matrices, float amount) {
            float size = SIZE[entity.variant()];
            matrices.scale(size, size, size);
        }

        @Override
        public Identifier getTexture(VerdenScholarEntity entity) {
            return skin("scholar_" + AcademyService.PEOPLE.get(entity.variant()).id());
        }
    }
}
