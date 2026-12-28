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
        root.addChild("boot", ModelPartBuilder.create().uv(64, 0)
                .cuboid(-2.0F, 7.0F, -2.0F, 4.0F, 5.0F, 4.0F, new Dilation(0.4F)), ModelTransform.NONE);
        root.addChild("bracer", ModelPartBuilder.create().uv(80, 0)
                .cuboid(-2.0F, 5.0F, -2.0F, 4.0F, 4.0F, 4.0F, new Dilation(0.35F)), ModelTransform.NONE);
        root.addChild("left_bracer", ModelPartBuilder.create().uv(80, 0)
                .cuboid(-2.0F, 5.0F, -2.0F, 4.0F, 4.0F, 4.0F, new Dilation(0.35F)), ModelTransform.NONE);
        root.addChild("belt", ModelPartBuilder.create().uv(96, 0)
                .cuboid(-4.0F, 9.0F, -2.0F, 8.0F, 2.0F, 4.0F, new Dilation(0.55F)), ModelTransform.NONE);
        root.addChild("pouch", ModelPartBuilder.create().uv(64, 12)
                .cuboid(1.2F, 10.0F, -3.9F, 3.0F, 3.0F, 1.5F), ModelTransform.NONE);
        root.addChild("tails", ModelPartBuilder.create().uv(80, 12)
                .cuboid(-4.0F, 11.0F, -2.0F, 8.0F, 6.0F, 4.0F, new Dilation(0.6F)), ModelTransform.NONE);
        root.addChild("pack", ModelPartBuilder.create().uv(104, 12)
                .cuboid(-3.0F, 1.5F, 2.4F, 6.0F, 7.0F, 3.0F), ModelTransform.NONE);
        root.addChild("scarf", ModelPartBuilder.create().uv(64, 24)
                .cuboid(-4.5F, -0.6F, -2.8F, 9.0F, 2.0F, 5.5F), ModelTransform.NONE);
        root.addChild("fur_hat", ModelPartBuilder.create().uv(64, 32)
                .cuboid(-4.5F, -10.5F, -4.5F, 9.0F, 4.0F, 9.0F), ModelTransform.NONE);
        root.addChild("brim", ModelPartBuilder.create().uv(64, 48)
                .cuboid(-6.0F, -8.2F, -6.0F, 12.0F, 1.0F, 12.0F), ModelTransform.NONE);
        root.addChild("crown", ModelPartBuilder.create().uv(64, 64)
                .cuboid(-4.0F, -11.0F, -4.0F, 8.0F, 3.0F, 8.0F), ModelTransform.NONE);
        return TexturedModelData.of(data, 128, 128);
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

        // Cada morador combina as peças de um jeito, sempre o mesmo para ele.
        long mix = entity.getUuid().getLeastSignificantBits() * 0x9E3779B97F4A7C15L;
        int choice = (int) (mix >>> 40);
        boolean cape = (region.equals("veroogh") || region.equals("jord")) && (choice & 1) == 0;
        VerdenResidentModel model = getContextModel();

        matrices.push();
        model.body().rotate(matrices);
        draw("tunic", matrices, vertices, light);
        draw("belt", matrices, vertices, light);
        if ((choice & 2) != 0) draw("pouch", matrices, vertices, light);
        if ((choice & 4) != 0) draw("tails", matrices, vertices, light);
        if (region.equals("veroogh")) draw("collar", matrices, vertices, light);
        else if ((choice & 8) != 0) draw("scarf", matrices, vertices, light);
        if (cape) draw("cape", matrices, vertices, light);
        else if (look.equals("traveler") || (choice & 48) == 48) draw("pack", matrices, vertices, light);
        if (region.equals("nagdaar")) draw("pauldrons", matrices, vertices, light);
        matrices.pop();

        limb(model.leg(true), "boot", matrices, vertices, light);
        limb(model.leg(false), "boot", matrices, vertices, light);
        if ((choice & 64) != 0) {
            limb(model.arm(true), "bracer", matrices, vertices, light);
            limb(model.arm(false), "left_bracer", matrices, vertices, light);
        }

        // Só cobre a cabeça de quem não usa outro chapéu, capuz, chifres ou orelhas de urso.
        ResidentPeople people = ResidentPeople.of(entity);
        boolean bareHead = !look.equals("local_3") && !look.equals("traveler") && !look.equals("market_vendor")
                && people != ResidentPeople.TAUREN && people != ResidentPeople.PANDAREN;
        if (bareHead && (choice & 128) != 0) {
            matrices.push();
            model.head().rotate(matrices);
            switch (region) {
                case "flerin" -> draw("turban", matrices, vertices, light);
                case "jord" -> {
                    draw("brim", matrices, vertices, light);
                    draw("crown", matrices, vertices, light);
                }
                default -> draw("fur_hat", matrices, vertices, light);
            }
            matrices.pop();
        }
    }

    private void limb(ModelPart limb, String part, MatrixStack matrices, VertexConsumer vertices, int light) {
        matrices.push();
        limb.rotate(matrices);
        draw(part, matrices, vertices, light);
        matrices.pop();
    }

    private void draw(String part, MatrixStack matrices, VertexConsumer vertices, int light) {
        root.getChild(part).render(matrices, vertices, light, OverlayTexture.DEFAULT_UV);
    }
}
