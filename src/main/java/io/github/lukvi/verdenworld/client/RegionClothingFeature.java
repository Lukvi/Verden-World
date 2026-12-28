package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** Trajes de cada reino, para reconhecer de onde é um morador comum. */
public final class RegionClothingFeature extends FeatureRenderer<VerdenResidentEntity, VerdenResidentModel> {
    public static final EntityModelLayer LAYER =
            new EntityModelLayer(Identifier.of("verden_world", "region_clothing"), "main");
    private static final int REACH = 700;
    private static Map<String, int[]> capitals;
    private final ModelPart root;

    public RegionClothingFeature(FeatureRendererContext<VerdenResidentEntity, VerdenResidentModel> context,
                                 ModelPart root) {
        super(context);
        this.root = root;
    }

    public static TexturedModelData modelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("tunic", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new Dilation(0.35F)), ModelTransform.NONE);
        root.addChild("turban", ModelPartBuilder.create().uv(24, 0)
                .cuboid(-4.5F, -9.6F, -4.5F, 9.0F, 3.0F, 9.0F), ModelTransform.NONE);
        root.addChild("collar", ModelPartBuilder.create().uv(0, 16)
                .cuboid(-5.0F, -0.8F, -3.0F, 10.0F, 3.0F, 6.0F), ModelTransform.NONE);
        root.addChild("cape", ModelPartBuilder.create().uv(32, 16)
                .cuboid(-4.5F, 0.5F, 2.5F, 9.0F, 13.0F, 1.0F), ModelTransform.NONE);
        ModelPartData pauldrons = root.addChild("pauldrons", ModelPartBuilder.create(), ModelTransform.NONE);
        pauldrons.addChild("right", ModelPartBuilder.create().uv(0, 32)
                .cuboid(-8.6F, -1.0F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.NONE);
        pauldrons.addChild("left", ModelPartBuilder.create().uv(0, 32)
                .cuboid(3.6F, -1.0F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.NONE);
        return TexturedModelData.of(data, 64, 64);
    }

    /** Capital mais próxima, ou null longe de todas. */
    private static String regionOf(VerdenResidentEntity entity) {
        if (capitals == null) {
            capitals = new HashMap<>();
            try {
                VerdenTerrain terrain = VerdenTerrain.loadFromClasspath();
                for (String id : new String[] {"flerin", "jord", "nagdaar", "veroogh"}) {
                    Location at = terrain.byId.get(id);
                    if (at != null) capitals.put(id, new int[] {at.x, at.z});
                }
            } catch (IOException e) {
                VerdenWorldMod.LOG.warn("Trajes regionais indisponíveis", e);
            }
        }
        String best = null;
        double distance = REACH;
        for (var capital : capitals.entrySet()) {
            double d = Math.hypot(entity.getX() - capital.getValue()[0], entity.getZ() - capital.getValue()[1]);
            if (d < distance) {
                distance = d;
                best = capital.getKey();
            }
        }
        return best;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                       VerdenResidentEntity entity, float limbAngle, float limbDistance,
                       float tickDelta, float animationProgress, float headYaw, float headPitch) {
        String look = VerdenResidentRenderer.lookOf(entity);
        if (entity.isInvisible()
                || (!look.startsWith("local") && !look.equals("traveler") && !look.equals("market_vendor"))) return;
        String region = regionOf(entity);
        if (region == null) return;
        VertexConsumer vertices = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(
                VerdenWorldMod.id("textures/entity/traje_" + region + ".png")));

        matrices.push();
        getContextModel().body().rotate(matrices);
        draw("tunic", matrices, vertices, light);
        if (region.equals("veroogh")) draw("collar", matrices, vertices, light);
        if (region.equals("veroogh") || region.equals("jord")) draw("cape", matrices, vertices, light);
        if (region.equals("nagdaar")) draw("pauldrons", matrices, vertices, light);
        matrices.pop();

        ResidentPeople people = ResidentPeople.of(entity);
        if (region.equals("flerin") && people != ResidentPeople.TAUREN && people != ResidentPeople.PANDAREN) {
            matrices.push();
            getContextModel().head().rotate(matrices);
            draw("turban", matrices, vertices, light);
            matrices.pop();
        }
    }

    private void draw(String part, MatrixStack matrices, VertexConsumer vertices, int light) {
        root.getChild(part).render(matrices, vertices, light, OverlayTexture.DEFAULT_UV);
    }
}
