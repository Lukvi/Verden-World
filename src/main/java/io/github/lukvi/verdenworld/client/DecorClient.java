package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.FlerinDecorEntity;
import io.github.lukvi.verdenworld.event.FlerinDecor;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public final class DecorClient {
    private static final EntityModelLayer POST =
            new EntityModelLayer(Identifier.of("verden_world", "lantern_post"), "main");
    private static final EntityModelLayer LINE =
            new EntityModelLayer(Identifier.of("verden_world", "cloth_line"), "main");

    private DecorClient() { }

    public static void register() {
        EntityModelLayerRegistry.registerModelLayer(POST, DecorGeometry::post);
        EntityModelLayerRegistry.registerModelLayer(LINE, DecorGeometry::line);
        EntityRendererRegistry.register(FlerinDecor.LANTERN_POST, context -> new Renderer(context, POST, true));
        EntityRendererRegistry.register(FlerinDecor.CLOTH_LINE, context -> new Renderer(context, LINE, false));
        StallClient.register();
    }

    private static boolean night(FlerinDecorEntity entity) {
        long time = entity.getWorld().getTimeOfDay() % 24000;
        return time > 12500 && time < 23500;
    }

    private static final class Model extends SinglePartEntityModel<FlerinDecorEntity> {
        private final ModelPart root;
        private final boolean lanterns;

        private Model(ModelPart root, boolean lanterns) {
            this.root = root;
            this.lanterns = lanterns;
        }

        @Override
        public ModelPart getPart() {
            return root;
        }

        @Override
        public void setAngles(FlerinDecorEntity entity, float limbAngle, float limbDistance,
                              float time, float headYaw, float headPitch) {
            if (lanterns) {
                root.getChild("lamp_r").roll = MathHelper.sin(time * 0.06F) * 0.15F;
                root.getChild("lamp_l").roll = MathHelper.sin(time * 0.06F + 1.7F) * 0.15F;
                return;
            }
            for (int i = 0; i < 5; i++) {
                // Cada pano pega o vento um pouco depois do vizinho.
                root.getChild("cloth" + i).pitch = 0.12F + MathHelper.sin(time * 0.11F - i * 0.9F) * 0.3F;
            }
        }
    }

    private static final class Renderer extends MobEntityRenderer<FlerinDecorEntity, Model> {
        private final boolean lanterns;

        private Renderer(EntityRendererFactory.Context context, EntityModelLayer layer, boolean lanterns) {
            super(context, new Model(context.getPart(layer), lanterns), 0.3F);
            this.lanterns = lanterns;
        }

        @Override
        public Identifier getTexture(FlerinDecorEntity entity) {
            String name = !lanterns ? "cloth_line" : night(entity) ? "lantern_post_lit" : "lantern_post";
            return Identifier.of("verden_world", "textures/entity/" + name + ".png");
        }

        @Override
        protected int getBlockLight(FlerinDecorEntity entity, BlockPos pos) {
            return lanterns && night(entity) ? 15 : super.getBlockLight(entity, pos);
        }
    }
}
