package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.MoonStagContent;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.MoonStagEntity;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Reaproveita o modelo do cervo, maior, com pele de luar e galhada que brilha no escuro. */
final class MoonStagClient {
    private MoonStagClient() { }

    static void register() {
        EntityRendererRegistry.register(MoonStagContent.MOON_STAG, Renderer::new);
    }

    private static final class Renderer extends MobEntityRenderer<MoonStagEntity, FaunaModel<MoonStagEntity>> {
        private static final Identifier SKIN = VerdenWorldMod.id("textures/entity/fauna/cervo_de_luar.png");
        private static final RenderLayer GLOW =
                RenderLayer.getEyes(VerdenWorldMod.id("textures/entity/fauna/cervo_de_luar_brilho.png"));

        Renderer(EntityRendererFactory.Context context) {
            super(context, new FaunaModel<>(context.getPart(FaunaModel.DEER), true), 0.8F);
            addFeature(new EyesFeatureRenderer<MoonStagEntity, FaunaModel<MoonStagEntity>>(this) {
                @Override
                public RenderLayer getEyesTexture() {
                    return GLOW;
                }
            });
        }

        @Override
        protected void scale(MoonStagEntity entity, MatrixStack matrices, float tickDelta) {
            matrices.scale(1.6F, 1.6F, 1.6F);
        }

        @Override
        public Identifier getTexture(MoonStagEntity entity) {
            return SKIN;
        }
    }
}
