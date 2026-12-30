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

    private static final EntityModelLayer CHIEF = layer("bandit_chief");
    private static final EntityModelLayer GOLEM = layer("stone_golem");
    private static final EntityModelLayer WOLF = layer("dire_wolf");

    private static final EntityModelLayer MERCENARY = layer("mercenary");
    private static final EntityModelLayer MERCENARY_ARCHER = layer("mercenary_archer");

    private static final EntityModelLayer WARLOCK = layer("renegade_warlock");

    private MedievalClient() { }

    static void register() {
        EntityModelLayerRegistry.registerModelLayer(BANDIT, MedievalModels::bandit);
        EntityModelLayerRegistry.registerModelLayer(ARCHER, MedievalModels::archer);
        EntityModelLayerRegistry.registerModelLayer(KNIGHT, MedievalModels::knight);
        EntityModelLayerRegistry.registerModelLayer(TROLL, MedievalModels::troll);
        register(MedievalContent.BANDIT, BANDIT, "bandit", 1.0F);
        register(MedievalContent.BANDIT_ARCHER, ARCHER, "bandit_archer", 1.0F);
        register(MedievalContent.RENEGADE_KNIGHT, KNIGHT, "renegade_knight", 1.05F);
        EntityRendererRegistry.register(MedievalContent.TROLL,
                context -> new Heavy<>(context, TROLL, "troll", 1.45F));
        EntityModelLayerRegistry.registerModelLayer(CHIEF, MedievalModels::chief);
        EntityModelLayerRegistry.registerModelLayer(GOLEM, MedievalModels::golem);
        EntityModelLayerRegistry.registerModelLayer(WOLF, FaunaGeometry::wolfData);
        EntityModelLayerRegistry.registerModelLayer(MERCENARY, MedievalModels::mercenary);
        EntityModelLayerRegistry.registerModelLayer(MERCENARY_ARCHER, MedievalModels::mercenaryArcher);
        register(MedievalContent.MERCENARY, MERCENARY, "mercenary", 1.0F);
        register(MedievalContent.MERCENARY_ARCHER, MERCENARY_ARCHER, "mercenary_archer", 1.0F);
        register(MedievalContent.BANDIT_CHIEF, CHIEF, "bandit_chief", 1.12F);
        DungeonClient.register();
        MentorClient.register();
        LegendClient.register();
        PlacedItemClient.register();
        EntityRendererRegistry.register(MedievalContent.SEAL_SENTINEL,
                context -> new Heavy<>(context, GOLEM, "seal_sentinel", 1.7F));
        EntityRendererRegistry.register(MedievalContent.SEALED_GUARDIAN,
                context -> new Heavy<>(context, GOLEM, "sealed_guardian", 1.7F));
        EntityRendererRegistry.register(MedievalContent.STONE_GOLEM,
                context -> new Heavy<>(context, GOLEM, "stone_golem", 1.35F));
        EntityRendererRegistry.register(MedievalContent.DIRE_WOLF,
                context -> new Wolf<>(context, "dire_wolf"));
        register(MedievalContent.SUMMON_SPECTRE, KNIGHT, "summon_spectre", 1.0F);
        register(MedievalContent.SUMMON_DEMON, CHIEF, "summon_demon", 1.0F);
        register(MedievalContent.SUMMON_SUCCUBUS, MERCENARY, "summon_succubus", 0.98F);
        register(MedievalContent.SUMMON_BONES, BANDIT, "summon_bones", 0.95F);
        register(MedievalContent.SUMMON_ILLUSION, MERCENARY, "summon_illusion", 1.0F);
        EntityRendererRegistry.register(MedievalContent.SUMMON_GOLEM,
                context -> new Heavy<>(context, GOLEM, "summon_golem", 1.0F));
        EntityRendererRegistry.register(MedievalContent.SUMMON_MAGMA,
                context -> new Heavy<>(context, GOLEM, "summon_magma", 1.0F));
        EntityRendererRegistry.register(MedievalContent.SUMMON_ICEGOLEM,
                context -> new Heavy<>(context, GOLEM, "summon_ice_golem", 1.0F));
        EntityRendererRegistry.register(MedievalContent.SUMMON_TITAN,
                context -> new Heavy<>(context, GOLEM, "summon_titan", 1.8F));
        EntityRendererRegistry.register(MedievalContent.SUMMON_TROLL,
                context -> new Heavy<>(context, TROLL, "summon_troll", 1.35F));
        EntityRendererRegistry.register(MedievalContent.SUMMON_GOLEMITE,
                context -> new Heavy<>(context, GOLEM, "summon_golemite", 0.45F));
        EntityRendererRegistry.register(MedievalContent.SUMMON_WOLF,
                context -> new Wolf<>(context, "summon_wolf"));
        EntityRendererRegistry.register(MedievalContent.SPELL_EFFECT, SpellRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(WARLOCK, WarlockModel::warlock);
        register(MedievalContent.RENEGADE_WARLOCK, WARLOCK, "renegade_warlock", 1.05F);
        EntityRendererRegistry.register(MedievalContent.KNIFE_ENTITY,
                context -> new net.minecraft.client.render.entity.FlyingItemEntityRenderer<>(context));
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

    private static final class Heavy<T extends MobEntity> extends MobEntityRenderer<T, TrollModel<T>> {
        private final Identifier texture;
        private final float scale;

        Heavy(EntityRendererFactory.Context context, EntityModelLayer layer, String name, float scale) {
            super(context, new TrollModel<>(context.getPart(layer)), 0.9F);
            this.texture = skin(name);
            this.scale = scale;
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

    private static final class Wolf<T extends MobEntity> extends MobEntityRenderer<T, FaunaModel<T>> {
        private final Identifier texture;

        Wolf(EntityRendererFactory.Context context, String name) {
            super(context, new FaunaModel<>(context.getPart(WOLF), false), 0.6F);
            this.texture = skin(name);
        }

        @Override
        protected void scale(T entity, MatrixStack matrices, float amount) {
            matrices.scale(1.2F, 1.2F, 1.2F);
        }

        @Override
        public Identifier getTexture(T entity) {
            return texture;
        }
    }
}
