package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.MaroonEntity;
import io.github.lukvi.verdenworld.event.MaarizBoss;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public final class BossClient {
    private static final EntityModelLayer HUMAN = layer("maroon");
    private static final EntityModelLayer FUSED = layer("maroon_fused");

    private BossClient() { }

    private static EntityModelLayer layer(String name) {
        return new EntityModelLayer(Identifier.of("verden_world", name), "main");
    }

    public static void register() {
        EntityModelLayerRegistry.registerModelLayer(HUMAN, BossGeometry::maroon);
        EntityModelLayerRegistry.registerModelLayer(FUSED, BossGeometry::fused);
        EntityRendererRegistry.register(MaarizBoss.MAROON, Renderer::new);
        JordClient.add(MaarizBoss.LETTER, "clue_letter", ClueGeometry::letter, true, (root, entity, time, a, d, yaw) -> { });
        JordClient.add(MaarizBoss.SHAVINGS, "clue_shavings", ClueGeometry::shavings, true, (root, entity, time, a, d, yaw) -> {
            // A limalha se mexe sozinha.
            for (int i = 0; i < 5; i++) root.getChild("bit" + i).yScale = 1 + MathHelper.sin(time * 0.15F + i * 1.7F) * 0.45F;
        });
        JordClient.add(MaarizBoss.LOGBOOK, "clue_logbook", ClueGeometry::logbook, true, (root, entity, time, a, d, yaw) -> { });
    }

    /** Ondula os tentáculos de Oon e da forma fundida. */
    static void tentacles(ModelPart root, float time, float speed) {
        for (int i = 0; i < 10; i++) {
            ModelPart top = root.getChild("t" + i);
            float wave = MathHelper.sin(time * speed + i * 0.63F);
            top.yaw = wave * 0.18F;
            ModelPart middle = top.getChild("t" + i + "a");
            middle.roll = MathHelper.sin(time * speed - 1 + i * 0.63F) * 0.28F;
            middle.getChild("t" + i + "b").roll = MathHelper.sin(time * speed - 2 + i * 0.63F) * 0.45F;
        }
    }

    private static final class Model extends SinglePartEntityModel<MaroonEntity> {
        private final ModelPart human;
        private final ModelPart fused;
        private ModelPart current;

        private Model(ModelPart human, ModelPart fused) {
            this.human = human;
            this.fused = fused;
            this.current = human;
        }

        @Override
        public ModelPart getPart() {
            return current;
        }

        @Override
        public void setAngles(MaroonEntity boss, float limbAngle, float limbDistance,
                              float time, float headYaw, float headPitch) {
            boolean merged = boss.stage() == MaroonEntity.FUSED;
            current = merged ? fused : human;
            float strike = MathHelper.sin(boss.handSwingProgress * MathHelper.PI);
            float turn = headYaw * MathHelper.RADIANS_PER_DEGREE;
            if (merged) {
                tentacles(fused, time, 0.16F);
                // Flutua sobre os tentáculos, cabelo de metal ao vento.
                fused.pivotY = MathHelper.sin(time * 0.09F) * 1.2F;
                fused.getChild("head").yaw = turn;
                fused.getChild("right_arm").pitch = -0.5F - strike * 1.7F;
                fused.getChild("right_arm").roll = 0.5F;
                fused.getChild("left_arm").pitch = -0.3F + MathHelper.sin(time * 0.1F) * 0.2F;
                fused.getChild("left_arm").roll = -0.6F;
                for (int i = 0; i < 6; i++) {
                    fused.getChild("lock" + i).pitch = MathHelper.sin(time * 0.14F + i) * 0.35F;
                }
                return;
            }
            boolean spider = boss.stage() != MaroonEntity.CAPTAIN;
            float stride = MathHelper.cos(limbAngle * 0.6662F) * limbDistance;
            for (int i = 0; i < 8; i++) {
                ModelPart leg = human.getChild("leg" + i);
                leg.visible = spider;
                float step = MathHelper.sin(limbAngle * 1.2F + i * 1.9F) * limbDistance;
                float side = i < 4 ? -1 : 1;
                leg.roll = side * (1.0F + (i % 4) * 0.13F) + side * Math.max(0, step) * 0.35F;
                leg.pitch = ((i % 4) * 1.6F - 2.4F) * 0.09F + step * 0.4F + MathHelper.sin(time * 0.08F + i) * 0.05F;
            }
            // Como aranha, as patas de metal o suspendem do chão.
            human.pivotY = spider ? -6 + MathHelper.sin(time * 0.12F) * 0.8F : 0;
            human.getChild("head").yaw = turn;
            human.getChild("head").pitch = headPitch * MathHelper.RADIANS_PER_DEGREE;
            human.getChild("right_leg").pitch = spider ? 0.15F : stride * 1.2F;
            human.getChild("left_leg").pitch = spider ? -0.1F : -stride * 1.2F;
            human.getChild("right_arm").pitch = spider ? -0.7F - strike * 1.8F : -stride * 0.6F;
            human.getChild("left_arm").pitch = spider ? -0.7F : stride * 0.6F;
        }
    }

    private static final class Renderer extends MobEntityRenderer<MaroonEntity, Model> {
        private Renderer(EntityRendererFactory.Context context) {
            super(context, new Model(context.getPart(HUMAN), context.getPart(FUSED)), 0.8F);
        }

        @Override
        public Identifier getTexture(MaroonEntity boss) {
            return Identifier.of("verden_world", boss.stage() == MaroonEntity.FUSED
                    ? "textures/entity/maroon_fused.png" : "textures/entity/maroon.png");
        }
    }
}
