package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.VerdenAmalgamEntity;
import io.github.lukvi.verdenworld.entity.VerdenRazorEntity;
import io.github.lukvi.verdenworld.entity.VerdenTentacleEntity;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Desenho dos chefes das masmorras dos livros. */
final class DungeonClient {
    private static final EntityModelLayer AMALGAM = layer("amalgam");
    private static final EntityModelLayer TENTACLE = layer("tentacle");
    private static final EntityModelLayer RAZOR = layer("razor");

    private DungeonClient() { }

    static void register() {
        EntityModelLayerRegistry.registerModelLayer(AMALGAM, DungeonModels::amalgam);
        EntityModelLayerRegistry.registerModelLayer(TENTACLE, DungeonModels::tentacle);
        EntityModelLayerRegistry.registerModelLayer(RAZOR, DungeonModels::razor);
        EntityRendererRegistry.register(MedievalContent.AMALGAM, Amalgam::new);
        EntityRendererRegistry.register(MedievalContent.TENTACLE, Tentacle::new);
        EntityRendererRegistry.register(MedievalContent.RAZOR, Razor::new);
    }

    private static EntityModelLayer layer(String name) {
        return new EntityModelLayer(VerdenWorldMod.id(name), "main");
    }

    private static Identifier skin(String name) {
        return VerdenWorldMod.id("textures/entity/v2/" + name + ".png");
    }

    private static final class Amalgam extends MobEntityRenderer<VerdenAmalgamEntity, DungeonModels.Amalgam> {
        Amalgam(EntityRendererFactory.Context context) {
            super(context, new DungeonModels.Amalgam(context.getPart(AMALGAM)), 1.8F);
        }

        @Override
        protected void scale(VerdenAmalgamEntity entity, MatrixStack matrices, float amount) {
            matrices.scale(2.2F, 2.2F, 2.2F);
        }

        @Override
        public Identifier getTexture(VerdenAmalgamEntity entity) {
            return skin("amalgam");
        }
    }

    private static final class Tentacle extends MobEntityRenderer<VerdenTentacleEntity,
            DungeonModels.Tentacle<VerdenTentacleEntity>> {
        Tentacle(EntityRendererFactory.Context context) {
            super(context, new DungeonModels.Tentacle<>(context.getPart(TENTACLE)), 0.4F);
        }

        @Override
        public Identifier getTexture(VerdenTentacleEntity entity) {
            return skin("tentacle");
        }
    }

    /** O eco é translúcido; o Razor desperto, sólido. */
    private static final class Razor extends BipedEntityRenderer<VerdenRazorEntity, BipedEntityModel<VerdenRazorEntity>> {
        Razor(EntityRendererFactory.Context context) {
            super(context, new BipedEntityModel<>(context.getPart(RAZOR)), 0.5F);
        }

        @Override
        protected RenderLayer getRenderLayer(VerdenRazorEntity entity, boolean showBody, boolean translucent,
                                             boolean showOutline) {
            return !entity.awake() && showBody ? RenderLayer.getEntityTranslucent(getTexture(entity))
                    : super.getRenderLayer(entity, showBody, translucent, showOutline);
        }

        @Override
        public Identifier getTexture(VerdenRazorEntity entity) {
            return skin(entity.awake() ? "razor" : "razor_echo");
        }
    }
}
