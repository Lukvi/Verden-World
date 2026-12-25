package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;

/** Aparência dos inimigos medievais: cada um com modelo e pele próprios. */
final class MedievalClient {
    private static final EntityModelLayer BANDIT = layer("bandit");
    private static final EntityModelLayer ARCHER = layer("bandit_archer");
    private static final EntityModelLayer KNIGHT = layer("renegade_knight");
    private static final EntityModelLayer TROLL = layer("troll");

    private MedievalClient() { }

    static void register() {
        EntityModelLayerRegistry.registerModelLayer(BANDIT, MedievalModels::bandit);
        EntityModelLayerRegistry.registerModelLayer(ARCHER, MedievalModels::archer);
        EntityModelLayerRegistry.registerModelLayer(KNIGHT, MedievalModels::knight);
        EntityModelLayerRegistry.registerModelLayer(TROLL, MedievalModels::troll);
        register(MedievalContent.BANDIT, BANDIT, "bandit", 1.0F);
        register(MedievalContent.BANDIT_ARCHER, ARCHER, "bandit_archer", 1.0F);
        register(MedievalContent.RENEGADE_KNIGHT, KNIGHT, "renegade_knight", 1.05F);
        EntityRendererRegistry.register(MedievalContent.TROLL, Troll::new);
    }

    private static EntityModelLayer layer(String name) {
        return new EntityModelLayer(VerdenWorldMod.id(name), "main");
    }

    private static Identifier skin(String name) {
        return VerdenWorldMod.id("textures/entity/v2/" + name + ".png");
    }

    private static <T extends MobEntity> void register(EntityType<T> type, EntityModelLayer layer,
                                                       String name, float scale) {
        EntityRendererRegistry.register(type, context -> new Raider<>(context, layer, skin(name), scale));
    }

    private static final class Raider<T extends MobEntity> extends BipedEntityRenderer<T, BipedEntityModel<T>> {
        private final Identifier texture;
        private final float scale;

        Raider(EntityRendererFactory.Context context, EntityModelLayer layer, Identifier texture, float scale) {
            super(context, new BipedEntityModel<>(context.getPart(layer)), 0.5F * scale);
            this.texture = texture;
            this.scale = scale;
        }

        @Override
        public void render(T entity, float yaw, float tickDelta, MatrixStack matrices,
                           VertexConsumerProvider vertices, int light) {
            model.rightArmPose = entity.getMainHandStack().isEmpty() ? BipedEntityModel.ArmPose.EMPTY
                    : entity.isUsingItem() ? BipedEntityModel.ArmPose.BOW_AND_ARROW
                    : BipedEntityModel.ArmPose.ITEM;
            super.render(entity, yaw, tickDelta, matrices, vertices, light);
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

    private static final class Troll<T extends MobEntity> extends MobEntityRenderer<T, TrollModel<T>> {
        private final Identifier texture = skin("troll");

        Troll(EntityRendererFactory.Context context) {
            super(context, new TrollModel<>(context.getPart(TROLL)), 0.9F);
        }

        @Override
        protected void scale(T entity, MatrixStack matrices, float amount) {
            matrices.scale(1.45F, 1.45F, 1.45F);
        }

        @Override
        public Identifier getTexture(T entity) {
            return texture;
        }
    }
}
