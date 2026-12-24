package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.ArmorEntityModel;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;

/** Aparência dos inimigos medievais: corpo humanoide com pele própria. */
final class MedievalClient {
    private MedievalClient() { }

    static void register() {
        register(MedievalContent.BANDIT, "bandit", 1.0F);
        register(MedievalContent.BANDIT_ARCHER, "bandit_archer", 1.0F);
        register(MedievalContent.RENEGADE_KNIGHT, "renegade_knight", 1.05F);
        register(MedievalContent.TROLL, "troll", 1.6F);
    }

    private static <T extends MobEntity> void register(EntityType<T> type, String name, float scale) {
        EntityRendererRegistry.register(type, context -> new Raider<>(context, name, scale));
    }

    private static final class Raider<T extends MobEntity> extends BipedEntityRenderer<T, BipedEntityModel<T>> {
        private final Identifier texture;
        private final float scale;

        Raider(EntityRendererFactory.Context context, String name, float scale) {
            super(context, new BipedEntityModel<>(context.getPart(EntityModelLayers.ZOMBIE)), 0.5F * scale);
            this.texture = VerdenWorldMod.id("textures/entity/medieval/" + name + ".png");
            this.scale = scale;
            addFeature(new ArmorFeatureRenderer<>(this,
                    new ArmorEntityModel<>(context.getPart(EntityModelLayers.ZOMBIE_INNER_ARMOR)),
                    new ArmorEntityModel<>(context.getPart(EntityModelLayers.ZOMBIE_OUTER_ARMOR)),
                    context.getModelManager()));
        }

        @Override
        protected void scale(T entity, MatrixStack matrices, float amount) {
            matrices.scale(scale, scale, scale);
        }

        @Override
        public Identifier getTexture(T entity) {
            return texture;
        }
    }
}
