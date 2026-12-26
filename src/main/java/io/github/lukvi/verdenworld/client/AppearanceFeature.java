package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.Appearance;
import io.github.lukvi.verdenworld.network.VerdenAppearancePayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.Identifier;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Cabelo, barba, olhos, pintura e cicatriz escolhidos no editor, por cima da skin. */
public final class AppearanceFeature extends
        FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    public static final EntityModelLayer LAYER =
            new EntityModelLayer(Identifier.of("verden_world", "appearance"), "main");
    private static final Identifier TEXTURE = Identifier.of("verden_world", "textures/entity/appearance");
    private static final Map<UUID, Appearance> LOOKS = new ConcurrentHashMap<>();
    /** Enquanto o editor está aberto, o servidor não sobrescreve a prévia do próprio jogador. */
    private static UUID editing;

    private final ModelPart root;

    public AppearanceFeature(
            FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context,
            ModelPart root) {
        super(context);
        this.root = root;
    }

    public static void register() {
        EntityModelLayerRegistry.registerModelLayer(LAYER, AppearanceFeature::modelData);
        ClientPlayNetworking.registerGlobalReceiver(VerdenAppearancePayload.ID, (payload, context) -> {
            if (!payload.playerId().equals(editing))
                LOOKS.put(payload.playerId(), Appearance.unpack(payload.packed()));
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            LOOKS.clear();
            editing = null;
        });
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> registerTexture());
    }

    static Appearance look(UUID player) { return LOOKS.getOrDefault(player, Appearance.NONE); }

    static void preview(UUID player, Appearance look) {
        editing = player;
        LOOKS.put(player, look);
    }

    static void finishPreview(UUID player, Appearance look) {
        LOOKS.put(player, look);
        editing = null;
    }

    /** Textura quase branca com um grão leve; a cor vem de cada peça na hora de desenhar. */
    private static void registerTexture() {
        NativeImage image = new NativeImage(64, 64, true);
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 64; x++) {
                int shade = (x * 3 + y) % 4 == 0 ? 210 : (x + y * 5) % 7 == 0 ? 230 : 255;
                image.setColor(x, y, 0xFF000000 | shade << 16 | shade << 8 | shade);
            }
        }
        MinecraftClient.getInstance().getTextureManager()
                .registerTexture(TEXTURE, new NativeImageBackedTexture(image));
    }

    /** Uma peça do rosto/cabeça feita de caixas: cada linha é {x, y, z, largura, altura, fundo}. */
    private static void part(ModelPartData root, String name, float[]... boxes) {
        ModelPartBuilder builder = ModelPartBuilder.create().uv(0, 0);
        for (float[] b : boxes) builder.cuboid(b[0], b[1], b[2], b[3], b[4], b[5]);
        root.addChild(name, builder, ModelTransform.NONE);
    }

    private static float[] box(float x, float y, float z, float w, float h, float d) {
        return new float[]{x, y, z, w, h, d};
    }

    private static TexturedModelData modelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        // A cabeça vai de -4 a 4; a segunda camada da skin chega a 4,5.
        float[] cap = box(-4.6F, -8.8F, -4.6F, 9.2F, 1.2F, 9.2F);
        float[] fringe = box(-4.6F, -7.7F, -4.7F, 9.2F, 1.0F, 0.4F);
        float[] nape = box(-4.6F, -7.7F, 3.7F, 9.2F, 5.0F, 0.9F);
        float[] left = box(3.7F, -7.7F, -2.0F, 0.9F, 4.0F, 5.8F);
        float[] right = box(-4.6F, -7.7F, -2.0F, 0.9F, 4.0F, 5.8F);
        float[] longBack = box(-4.6F, -7.7F, 3.7F, 9.2F, 11.5F, 1.1F);
        float[] longLeft = box(3.7F, -7.7F, -1.5F, 1.0F, 8.5F, 5.3F);
        float[] longRight = box(-4.7F, -7.7F, -1.5F, 1.0F, 8.5F, 5.3F);
        part(root, "hair1", cap, fringe, nape, left, right);
        part(root, "hair2", cap, fringe, longBack, longLeft, longRight);
        part(root, "hair3", cap, nape, left, right,
                box(-1.3F, -6.5F, 4.6F, 2.6F, 3.0F, 2.0F), box(-1.0F, -3.5F, 5.0F, 2.0F, 7.0F, 1.6F));
        part(root, "hair4", cap, fringe, nape, left, right,
                box(-1.4F, -3.0F, 4.3F, 2.8F, 3.0F, 1.5F), box(-1.0F, 0.0F, 4.3F, 2.0F, 3.0F, 1.3F),
                box(-0.7F, 3.0F, 4.3F, 1.4F, 3.0F, 1.1F));
        part(root, "hair5", cap, nape, left, right, box(-2.0F, -10.8F, 0.6F, 4.0F, 2.2F, 3.6F));
        part(root, "hair6", box(-1.0F, -11.0F, -4.6F, 2.0F, 2.6F, 9.2F),
                box(-1.0F, -8.6F, 4.0F, 2.0F, 4.0F, 0.9F));
        part(root, "hair7", cap, longBack, longLeft, longRight,
                box(3.6F, -4.0F, -4.8F, 1.0F, 8.0F, 1.0F), box(-4.6F, -4.0F, -4.8F, 1.0F, 8.0F, 1.0F));

        float[] moustache = box(-2.5F, -2.7F, -4.9F, 5.0F, 0.8F, 0.4F);
        float[] jaw = box(-4.3F, -1.7F, -4.8F, 8.6F, 2.2F, 0.7F);
        float[] cheekL = box(3.4F, -3.0F, -4.8F, 0.9F, 1.3F, 0.7F);
        float[] cheekR = box(-4.3F, -3.0F, -4.8F, 0.9F, 1.3F, 0.7F);
        part(root, "beard1", box(-3.0F, -1.0F, -4.56F, 6.0F, 1.0F, 0.04F));
        part(root, "beard2", moustache, jaw, cheekL, cheekR);
        part(root, "beard3", moustache, jaw, cheekL, cheekR,
                box(-2.8F, 0.5F, -5.0F, 5.6F, 2.5F, 0.9F), box(-1.6F, 3.0F, -5.0F, 3.2F, 2.0F, 0.8F));
        part(root, "beard4", moustache, box(-2.8F, -2.0F, -4.9F, 0.8F, 1.4F, 0.4F),
                box(2.0F, -2.0F, -4.9F, 0.8F, 1.4F, 0.4F));
        part(root, "beard5", moustache, box(-1.4F, -1.0F, -4.9F, 2.8F, 2.2F, 0.6F));

        // Marcas planas, logo à frente da segunda camada.
        part(root, "eyes", box(-2.0F, -4.0F, -4.57F, 1.0F, 1.0F, 0.04F),
                box(1.0F, -4.0F, -4.57F, 1.0F, 1.0F, 0.04F));
        part(root, "paint1", box(-4.0F, -3.0F, -4.58F, 8.0F, 0.9F, 0.04F));
        part(root, "paint2", box(-3.6F, -2.8F, -4.58F, 2.0F, 0.4F, 0.04F), box(-3.6F, -2.0F, -4.58F, 2.0F, 0.4F, 0.04F),
                box(1.6F, -2.8F, -4.58F, 2.0F, 0.4F, 0.04F), box(1.6F, -2.0F, -4.58F, 2.0F, 0.4F, 0.04F));
        part(root, "paint3", box(-2.0F, -6.0F, -4.58F, 0.9F, 2.0F, 0.04F), box(-2.0F, -3.0F, -4.58F, 0.9F, 2.0F, 0.04F));
        part(root, "paint4", box(0.0F, -7.0F, -4.53F, 4.0F, 3.0F, 0.02F), box(0.0F, -3.0F, -4.53F, 4.0F, 3.0F, 0.02F),
                box(0.0F, -4.0F, -4.53F, 1.0F, 1.0F, 0.02F), box(2.0F, -4.0F, -4.53F, 2.0F, 1.0F, 0.02F));
        part(root, "paint5", box(-0.5F, -7.0F, -4.58F, 1.0F, 2.0F, 0.04F), box(-1.5F, -6.5F, -4.58F, 3.0F, 0.8F, 0.04F));
        part(root, "scar1", box(1.3F, -5.5F, -4.6F, 0.4F, 1.5F, 0.02F), box(1.7F, -3.0F, -4.6F, 0.4F, 1.4F, 0.02F));
        part(root, "scar2", box(-3.4F, -2.9F, -4.6F, 1.2F, 0.4F, 0.02F), box(-2.4F, -2.5F, -4.6F, 1.2F, 0.4F, 0.02F));
        part(root, "scar3", box(0.6F, -2.6F, -4.6F, 0.4F, 2.0F, 0.02F));
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                       AbstractClientPlayerEntity player, float limbAngle, float limbDistance,
                       float tickDelta, float animationProgress, float headYaw, float headPitch) {
        Appearance look = look(player.getUuid());
        if (look.equals(Appearance.NONE) || look.hidden() || player.isInvisible()
                || LycanthropyClientState.isTransformed(player.getUuid())) return;
        matrices.push();
        getContextModel().getHead().rotate(matrices);
        VertexConsumer buffer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
        // Com elmo o cabelo fica por baixo, para não atravessar a peça.
        if (look.hair() > 0 && player.getEquippedStack(EquipmentSlot.HEAD).isEmpty())
            draw("hair" + look.hair(), look.hairRgb(), matrices, buffer, light);
        if (look.beard() > 0) draw("beard" + look.beard(), look.hairRgb(), matrices, buffer, light);
        if (look.eyes() > 0) draw("eyes", look.eyeRgb(), matrices, buffer, light);
        if (look.paint() > 0) {
            int[] paint = {0x8E1F1A, 0x1E1E22, 0x2B4C8C, 0x6E737A, 0xD8C27A};
            draw("paint" + look.paint(), paint[look.paint() - 1], matrices, buffer, light);
        }
        if (look.scar() > 0) draw("scar" + look.scar(), 0xC98579, matrices, buffer, light);
        matrices.pop();
    }

    private void draw(String name, int rgb, MatrixStack matrices, VertexConsumer buffer, int light) {
        root.getChild(name).render(matrices, buffer, light, OverlayTexture.DEFAULT_UV, 0xFF000000 | rgb);
    }
}
