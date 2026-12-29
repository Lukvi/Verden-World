package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.VerdenMentorEntity;
import io.github.lukvi.verdenworld.event.MentorService;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Desenho dos mestres. Peles em tools/arte/mestres.py. */
final class MentorClient {
    private static final EntityModelLayer YONJII = new EntityModelLayer(VerdenWorldMod.id("yonjii"), "main");
    private static final EntityModelLayer MARKER = new EntityModelLayer(VerdenWorldMod.id("marcador"), "main");

    private MentorClient() { }

    static void register() {
        EntityModelLayerRegistry.registerModelLayer(YONJII, MentorClient::pandaren);
        EntityModelLayerRegistry.registerModelLayer(MARKER, MentorClient::marker);
        EntityRendererRegistry.register(MentorService.YONJII, Yonjii::new);
        EntityRendererRegistry.register(MentorService.MARKER, Marker::new);
    }

    private static ModelPartData box(ModelPartData parent, String name, int u, int v,
                                     float x, float y, float z, float w, float h, float d, ModelTransform at) {
        return parent.addChild(name, ModelPartBuilder.create().uv(u, v).cuboid(x, y, z, w, h, d), at);
    }

    private static TexturedModelData pandaren() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData body = box(root, "body", 0, 0, -6.5F, 0, -4, 13, 13, 8, ModelTransform.pivot(0, 4, 0));
        box(body, "skirt", 0, 64, -7, 10, -4.5F, 14, 9, 9, ModelTransform.NONE);
        box(body, "cloak", 48, 64, -7.5F, 0, 4, 15, 19, 1, ModelTransform.of(0, 0, 0, 0.08F, 0, 0));
        box(body, "fur", 46, 0, -7, -1, -5, 14, 3, 10, ModelTransform.NONE);
        box(body, "knot", 96, 0, -3, 8, -5, 6, 4, 1, ModelTransform.NONE);
        box(body, "tassel", 112, 0, 0, 11, -5.2F, 2, 6, 1, ModelTransform.NONE);
        ModelPartData head = box(body, "head", 0, 22, -5.5F, -10, -5, 11, 9, 9, ModelTransform.NONE);
        box(head, "muzzle", 40, 22, -2.5F, -5, -7, 5, 3, 2, ModelTransform.NONE);
        box(head, "right_ear", 54, 22, -6.5F, -12, -1, 4, 4, 2, ModelTransform.NONE);
        box(head, "left_ear", 54, 22, 2.5F, -12, -1, 4, 4, 2, ModelTransform.NONE);
        box(head, "bun", 68, 22, -1.5F, -13, -1, 3, 3, 3, ModelTransform.NONE);
        ModelPartData ribbon = box(head, "ribbon", 82, 22, 0, -1, -0.5F, 8, 2, 1,
                ModelTransform.of(0, -13, 0, 0, 0, -0.3F));
        box(ribbon, "ribbon_end", 82, 26, 0, -4, -0.6F, 2, 5, 1, ModelTransform.of(7, 0, 0, 0, 0, 0.45F));
        ModelPartData right = box(body, "right_arm", 0, 42, -4, -1, -2.5F, 4, 12, 5, ModelTransform.pivot(-6.5F, 2, 0));
        ModelPartData left = box(body, "left_arm", 0, 42, 0, -1, -2.5F, 4, 12, 5, ModelTransform.pivot(6.5F, 2, 0));
        box(right, "right_sleeve", 40, 42, -5, 4, -3, 5, 6, 6, ModelTransform.NONE);
        box(left, "left_sleeve", 40, 42, 0, 4, -3, 5, 6, 6, ModelTransform.NONE);
        // Cajado de raiz: haste comprida com a ponta em espiral.
        ModelPartData staff = box(right, "staff", 104, 22, -3, -10, -5, 2, 29, 2, ModelTransform.NONE);
        box(staff, "curl_top", 0, 100, -6, -17, -5, 7, 2, 2, ModelTransform.NONE);
        box(staff, "curl_left", 24, 100, -6, -15, -5, 2, 6, 2, ModelTransform.NONE);
        box(staff, "curl_bottom", 40, 100, -4, -11, -5, 5, 2, 2, ModelTransform.NONE);
        box(staff, "curl_neck", 24, 100, -1, -15, -5, 2, 6, 2, ModelTransform.NONE);
        box(staff, "curl_eye", 56, 100, -4, -14, -5, 2, 2, 2, ModelTransform.NONE);
        box(staff, "binding", 66, 100, -3.5F, -5, -5.5F, 3, 6, 3, ModelTransform.NONE);
        box(root, "right_leg", 18, 42, -2.5F, 0, -2.5F, 5, 7, 5, ModelTransform.pivot(-3.5F, 17, 0));
        box(root, "left_leg", 18, 42, -2.5F, 0, -2.5F, 5, 7, 5, ModelTransform.pivot(3.5F, 17, 0));
        return TexturedModelData.of(data, 128, 128);
    }

    /** Corpo humano comum, com o capuz na camada do chapéu e a barra do manto. */
    private static TexturedModelData marker() {
        ModelData data = BipedEntityModel.getModelData(Dilation.NONE, 0.0F);
        box(data.getRoot().getChild("body"), "robe", 0, 32, -4.5F, 10, -2.5F, 9, 11, 5, ModelTransform.NONE);
        return TexturedModelData.of(data, 64, 64);
    }

    private static final class YonjiiModel extends SinglePartEntityModel<VerdenMentorEntity> {
        private final ModelPart root, body, head;

        YonjiiModel(ModelPart root) {
            this.root = root;
            body = root.getChild("body");
            head = body.getChild("head");
        }

        @Override
        public ModelPart getPart() {
            return root;
        }

        @Override
        public void setAngles(VerdenMentorEntity entity, float limbAngle, float limbDistance, float progress,
                              float headYaw, float headPitch) {
            float breath = MathHelper.sin(progress * 0.07F);
            head.yaw = headYaw * MathHelper.RADIANS_PER_DEGREE;
            head.pitch = headPitch * MathHelper.RADIANS_PER_DEGREE;
            body.pivotY = 4.0F + breath * 0.25F;
            body.getChild("left_arm").roll = -0.12F - breath * 0.04F;
            body.getChild("right_arm").roll = 0.1F;
        }
    }

    private static final class Yonjii extends MobEntityRenderer<VerdenMentorEntity, YonjiiModel> {
        Yonjii(EntityRendererFactory.Context context) {
            super(context, new YonjiiModel(context.getPart(YONJII)), 0.7F);
        }

        @Override
        public Identifier getTexture(VerdenMentorEntity entity) {
            return VerdenWorldMod.id("textures/entity/v2/yonjii.png");
        }
    }

    private static final class Marker extends BipedEntityRenderer<VerdenMentorEntity, BipedEntityModel<VerdenMentorEntity>> {
        Marker(EntityRendererFactory.Context context) {
            super(context, new BipedEntityModel<>(context.getPart(MARKER)), 0.5F);
        }

        @Override
        public Identifier getTexture(VerdenMentorEntity entity) {
            return VerdenWorldMod.id("textures/entity/v2/marcador.png");
        }
    }
}
