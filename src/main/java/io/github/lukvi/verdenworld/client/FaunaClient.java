package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.FaunaContent;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;

/** Aparência da fauna própria: modelos cúbicos e peles do mod. */
final class FaunaClient {
    private FaunaClient() { }

    static void register() {
        EntityModelLayerRegistry.registerModelLayer(FaunaModel.DEER, FaunaGeometry::deerData);
        EntityModelLayerRegistry.registerModelLayer(FaunaModel.BOAR, FaunaGeometry::boarData);
        EntityRendererRegistry.register(FaunaContent.DEER,
                context -> new Animal<>(context, FaunaModel.DEER, "deer", true, 0.5F));
        EntityRendererRegistry.register(FaunaContent.BOAR,
                context -> new Animal<>(context, FaunaModel.BOAR, "boar", false, 0.55F));
    }

    private static final class Animal<T extends MobEntity> extends MobEntityRenderer<T, FaunaModel<T>> {
        private final Identifier texture;

        Animal(EntityRendererFactory.Context context,
               net.minecraft.client.render.entity.model.EntityModelLayer layer, String name,
               boolean horned, float shadow) {
            super(context, new FaunaModel<>(context.getPart(layer), horned), shadow);
            this.texture = VerdenWorldMod.id("textures/entity/fauna/" + name + ".png");
        }

        @Override
        public Identifier getTexture(T entity) {
            return texture;
        }
    }
}
