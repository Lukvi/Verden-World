package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.RaceTraitPolicy;
import io.github.lukvi.verdenworld.network.VerdenRacePayload;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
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
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Chifres, orelhas e focinho dos povos, sobre a skin do próprio jogador. */
public final class RaceTraitFeature extends
        FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    public static final EntityModelLayer LAYER =
            new EntityModelLayer(Identifier.of("verden_world", "race_traits"), "main");
    private static final Identifier TEXTURE = Identifier.of("verden_world", "textures/entity/race_traits");
    private static final Map<UUID, RaceTraitPolicy.Trait> TRAITS = new ConcurrentHashMap<>();

    private final ModelPart root;

    public RaceTraitFeature(
            FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context,
            ModelPart root) {
        super(context);
        this.root = root;
    }

    public static void register() {
        EntityModelLayerRegistry.registerModelLayer(LAYER, RaceTraitFeature::modelData);
        ClientPlayNetworking.registerGlobalReceiver(VerdenRacePayload.ID, (payload, context) ->
                TRAITS.put(payload.playerId(), RaceTraitPolicy.traitFor(payload.race())));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> TRAITS.clear());
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> registerTexture());
    }

    /** Metade de cima em osso (chifres), metade de baixo em preto (pandarino). */
    private static void registerTexture() {
        NativeImage image = new NativeImage(64, 64, true);
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 64; x++) {
                int grain = ((x + y * 3) % 5 == 0) ? 14 : 0;
                int abgr = y < 32
                        ? 0xFF000000 | (150 - grain) << 16 | (190 - grain) << 8 | (205 - grain)
                        : 0xFF000000 | (30 + grain) << 16 | (28 + grain) << 8 | (28 + grain);
                image.setColor(x, y, abgr);
            }
        }
        MinecraftClient.getInstance().getTextureManager()
                .registerTexture(TEXTURE, new NativeImageBackedTexture(image));
    }

    private static TexturedModelData modelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        ModelPartData tauren = root.addChild("tauren", ModelPartBuilder.create(), ModelTransform.NONE);
        ModelPartData elf = root.addChild("elf", ModelPartBuilder.create(), ModelTransform.NONE);
        ModelPartData panda = root.addChild("panda", ModelPartBuilder.create(), ModelTransform.NONE);
        for (int side : new int[] {-1, 1}) {
            String name = side < 0 ? "right" : "left";
            // Tauren: sai para o lado e se curva para trás, como no livro.
            tauren.addChild(name + "_base", ModelPartBuilder.create().uv(0, 0)
                            .cuboid(side < 0 ? -3F : 0F, -1F, -1F, 3F, 2F, 2F),
                    ModelTransform.pivot(side * 4F, -7F, -1F));
            tauren.addChild(name + "_tip", ModelPartBuilder.create().uv(0, 8)
                            .cuboid(-1F, -1F, 0F, 2F, 2F, 6F),
                    ModelTransform.of(side * 7F, -7F, -1F, 0.35F, side * 0.15F, 0F));
            // Elfo: UV na região do rosto da skin, para acompanhar o tom de pele.
            elf.addChild(name + "_ear", ModelPartBuilder.create().uv(8, 12)
                            .cuboid(-0.5F, -1F, 0F, 1F, 2F, 4F),
                    ModelTransform.of(side * 4.4F, -3.5F, -1F, 0.45F, side * 0.45F, 0F));
            panda.addChild(name + "_ear", ModelPartBuilder.create().uv(0, 40)
                            .cuboid(-1.5F, -3F, -1F, 3F, 3F, 2F),
                    ModelTransform.pivot(side * 3.5F, -8F, 0F));
        }
        panda.addChild("muzzle", ModelPartBuilder.create().uv(12, 0)
                        .cuboid(-2F, -3F, -5F, 4F, 2F, 1F), ModelTransform.NONE);
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                       AbstractClientPlayerEntity player, float limbAngle, float limbDistance,
                       float tickDelta, float animationProgress, float headYaw, float headPitch) {
        RaceTraitPolicy.Trait trait = TRAITS.getOrDefault(player.getUuid(), RaceTraitPolicy.Trait.NONE);
        if (trait == RaceTraitPolicy.Trait.NONE || player.isInvisible()
                || LycanthropyClientState.isTransformed(player.getUuid())) return;
        String part = switch (trait) {
            case TAUREN_HORNS -> "tauren";
            case ELF_EARS -> "elf";
            default -> "panda";
        };
        Identifier texture = trait == RaceTraitPolicy.Trait.ELF_EARS
                ? player.getSkinTextures().texture() : TEXTURE;
        matrices.push();
        getContextModel().getHead().rotate(matrices);
        root.getChild(part).render(matrices,
                vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(texture)),
                light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
    }
}
