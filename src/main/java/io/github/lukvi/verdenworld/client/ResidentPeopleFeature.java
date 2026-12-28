package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Chifres, orelhas, focinho e pelagem dos povos sobre a cabeça dos moradores. */
public final class ResidentPeopleFeature extends FeatureRenderer<VerdenResidentEntity, VerdenResidentModel> {
    public static final EntityModelLayer LAYER =
            new EntityModelLayer(Identifier.of("verden_world", "resident_people"), "main");
    private static final Identifier TEXTURE = VerdenWorldMod.id("textures/entity/povos.png");
    private final ModelPart root;

    public ResidentPeopleFeature(FeatureRendererContext<VerdenResidentEntity, VerdenResidentModel> context,
                                 ModelPart root) {
        super(context);
        this.root = root;
    }

    public static TexturedModelData modelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData elf = root.addChild("elf", ModelPartBuilder.create(), ModelTransform.NONE);
        ModelPartData tauren = root.addChild("tauren", ModelPartBuilder.create()
                .uv(32, 16).cuboid(-2.5F, -3.5F, -5.8F, 5.0F, 3.0F, 2.0F), ModelTransform.NONE);
        ModelPartData panda = root.addChild("pandaren", ModelPartBuilder.create()
                .uv(0, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new net.minecraft.client.model.Dilation(0.3F))
                .uv(32, 24).cuboid(-2.0F, -3.0F, -5.6F, 4.0F, 2.5F, 1.5F), ModelTransform.NONE);
        for (int side : new int[] {-1, 1}) {
            String name = side < 0 ? "right" : "left";
            // Elfo: usa o rosto do próprio morador, para acompanhar o tom de pele.
            elf.addChild(name, ModelPartBuilder.create().uv(8, 12).cuboid(-0.5F, -1.0F, 0.0F, 1.0F, 2.0F, 4.0F),
                    ModelTransform.of(side * 4.4F, -3.5F, -1.0F, 0.45F, side * 0.45F, 0.0F));
            tauren.addChild(name + "_base", ModelPartBuilder.create().uv(32, 0)
                            .cuboid(side < 0 ? -3.5F : 0.0F, -1.2F, -1.2F, 3.5F, 2.4F, 2.4F),
                    ModelTransform.pivot(side * 4.0F, -6.8F, 0.0F));
            tauren.addChild(name + "_tip", ModelPartBuilder.create().uv(48, 0)
                            .cuboid(-0.9F, -4.0F, -0.9F, 1.8F, 4.5F, 1.8F),
                    ModelTransform.of(side * 7.2F, -7.0F, 0.0F, -0.35F, 0.0F, side * 0.3F));
            panda.addChild(name, ModelPartBuilder.create().uv(48, 16).cuboid(-1.5F, -3.0F, -1.0F, 3.0F, 3.0F, 2.0F),
                    ModelTransform.pivot(side * 3.4F, -7.8F, 0.0F));
        }
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                       VerdenResidentEntity entity, float limbAngle, float limbDistance,
                       float tickDelta, float animationProgress, float headYaw, float headPitch) {
        ResidentPeople people = ResidentPeople.of(entity);
        if (entity.isInvisible() || people == ResidentPeople.HUMAN || people == ResidentPeople.DWARF) return;
        Identifier texture = people == ResidentPeople.ELF
                ? VerdenWorldMod.id("textures/entity/v2/resident_" + VerdenResidentRenderer.lookOf(entity) + ".png")
                : TEXTURE;
        matrices.push();
        getContextModel().head().rotate(matrices);
        root.getChild(people.name().toLowerCase(java.util.Locale.ROOT)).render(matrices,
                vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(texture)),
                light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
    }
}
