package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.MaroonEntity;
import net.minecraft.client.util.math.MatrixStack;
import io.github.lukvi.verdenworld.event.MaarizLife;
import io.github.lukvi.verdenworld.event.MaarizSouls;
import net.minecraft.entity.mob.MobEntity;
import io.github.lukvi.verdenworld.entity.FlerinDecorEntity;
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
    private static final EntityModelLayer OON = layer("oon_statue");

    private BossClient() { }

    private static EntityModelLayer layer(String name) {
        return new EntityModelLayer(Identifier.of("verden_world", name), "main");
    }

    public static void register() {
        EntityModelLayerRegistry.registerModelLayer(HUMAN, BossGeometry::maroon);
        EntityModelLayerRegistry.registerModelLayer(FUSED, BossGeometry::fused);
        EntityRendererRegistry.register(MaarizBoss.MAROON, Renderer::new);
        EntityModelLayerRegistry.registerModelLayer(OON, BossGeometry::oon);
        JordClient.add(MaarizBoss.KEG, "powder_keg", KegGeometry::keg, false, (root, entity, time, a, d, yaw) -> { });
        EntityRendererRegistry.register(MaarizLife.GOVERNOR, context -> new OonRenderer<>(context, 0.5F, 0.045F));
        // Os ecos são Oon em miniatura, com o metal agitado.
        EntityRendererRegistry.register(MaarizSouls.ECHO, context -> new OonRenderer<>(context, 0.27F, 0.2F));
        JordClient.add(MaarizSouls.REST, "north_bonfire", VerooghGeometry::bonfire, true, (root, entity, time, a, d, yaw) -> {
            root.getChild("flame_a").yScale = 0.85F + MathHelper.sin(time * 0.7F) * 0.2F;
            root.getChild("flame_b").yScale = 0.85F + MathHelper.sin(time * 1.1F + 2) * 0.3F;
        });
        JordClient.add(MaarizSouls.MESSAGE, "clue_letter", ClueGeometry::letter, true, (root, entity, time, a, d, yaw) ->
                root.pivotY = MathHelper.sin(time * 0.1F) * 1.2F);
        JordClient.add(MaarizBoss.LETTER, "clue_letter", ClueGeometry::letter, true, (root, entity, time, a, d, yaw) -> { });
        JordClient.add(MaarizBoss.SHAVINGS, "clue_shavings", ClueGeometry::shavings, true, (root, entity, time, a, d, yaw) -> {
            // A limalha se mexe sozinha.
            for (int i = 0; i < 5; i++) root.getChild("bit" + i).yScale = 1 + MathHelper.sin(time * 0.15F + i * 1.7F) * 0.45F;
        });
        JordClient.add(MaarizBoss.LOGBOOK, "clue_logbook", ClueGeometry::logbook, true, (root, entity, time, a, d, yaw) -> { });
    }

    /** Percorre uma cadeia de gomos, soma a ondulação à pose desenhada e a ponta vai atrás da base. */
    private static void wave(ModelPart root, String name, int count, float phase, float roll, float pitch) {
        ModelPart part = root.getChild(name + "_0");
        for (int k = 0; k < count; k++) {
            part.resetTransform();
            part.roll += MathHelper.sin(phase - k * 0.75F) * roll * (0.4F + k * 0.35F);
            part.pitch += MathHelper.cos(phase * 0.8F - k * 0.6F) * pitch * (0.4F + k * 0.3F);
            if (k < count - 1) part = part.getChild(name + "_" + (k + 1));
        }
    }

    /** Tentáculos e juba de Oon (e da forma fundida): o metal nunca para. */
    static void flow(ModelPart root, float time, float speed) {
        for (int i = 0; i < 14; i++) wave(root, "t" + i, 7, time * speed + i * 0.9F, 0.07F, 0.05F);
        for (int i = 0; i < 16; i++) wave(root, "h" + i, 6, time * speed * 0.8F + i * 0.7F, 0.035F, 0.04F);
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
            current.yaw = 0;
            current.pitch = 0;
            float strike = 0;
            float turn = headYaw * MathHelper.RADIANS_PER_DEGREE;
            if (merged) {
                flow(fused, time, 0.14F);
                fused.pivotY = MathHelper.sin(time * 0.09F) * 2.4F;
                fused.getChild("head").yaw = turn;
                fused.getChild("right_arm").pitch = -0.35F - strike * 1.9F;
                fused.getChild("right_arm").roll = 0.5F;
                fused.getChild("left_arm").pitch = -0.3F + MathHelper.sin(time * 0.1F) * 0.2F;
                fused.getChild("left_arm").roll = -0.65F;
                pose(boss, fused, time, true);
                return;
            }
            boolean spider = boss.stage() != MaroonEntity.CAPTAIN;
            float stride = MathHelper.cos(limbAngle * 0.6662F) * limbDistance;
            for (int i = 0; i < 8; i++) {
                ModelPart leg = human.getChild("leg" + i + "_0");
                leg.visible = spider;
                wave(human, "leg" + i, 6, time * 0.09F + i * 1.9F, 0.012F, 0.012F);
                // Passo de aranha: cada pata se ergue num momento diferente.
                float step = MathHelper.sin(limbAngle * 1.1F + i * 2.4F) * limbDistance;
                leg.pitch += Math.max(0, step) * 0.35F;
                leg.yaw += step * 0.18F;
            }
            for (int i = 0; i < 14; i++) wave(human, "h" + i, 4, time * 0.07F + i, 0.03F, 0.03F);
            for (int i = 0; i < 2; i++) wave(human, "franja" + i, 3, time * 0.08F + i * 2, 0.04F, 0.03F);
            // Suspenso pelas patas de metal.
            human.pivotY = spider ? -16 + MathHelper.sin(time * 0.12F) * 1.6F : 0;
            human.getChild("head").yaw = turn;
            human.getChild("head").pitch = headPitch * MathHelper.RADIANS_PER_DEGREE;
            human.getChild("right_leg").pitch = spider ? 0.15F : stride * 1.2F;
            human.getChild("left_leg").pitch = spider ? -0.1F : -stride * 1.2F;
            human.getChild("right_arm").pitch = spider ? -0.7F - strike * 1.8F : -stride * 0.6F;
            human.getChild("left_arm").pitch = spider ? -0.7F : stride * 0.6F;
            if (spider) pose(boss, human, time, false);
        }
    }

    /** A postura de cada golpe: o corpo avisa o que vem antes de acertar. */
    private static void pose(MaroonEntity boss, ModelPart root, float time, boolean merged) {
        int action = boss.action();
        ModelPart right = root.getChild("right_arm");
        ModelPart left = root.getChild("left_arm");
        root.roll = 0;
        root.pitch = 0;
        if (action == MaroonEntity.NONE) return;
        float t = boss.actionProgress(time) * MaroonEntity.DURATION[action];
        switch (action) {
            case MaroonEntity.COMBO -> {
                // Ergue, desce; ergue do outro lado; segura no alto e desce com tudo.
                float r = t < 13 ? -2.6F * t / 13 : t < 18 ? -2.6F + (t - 13) * 0.6F : t < 23 ? 0.4F
                        : t < 27 ? -1.4F : t < 42 ? -3.0F : t < 46 ? -3.0F + (t - 42) * 0.9F : 0.5F;
                right.pitch = r;
                right.roll = t >= 18 && t < 27 ? 1.2F : 0.25F;
                if (t >= 30 && t < 42) left.pitch = -2.9F;
            }
            case MaroonEntity.LEAP -> {
                root.pitch = t < 16 ? 0.35F * t / 16 : t < 30 ? -0.25F : 0.5F;
                right.pitch = t < 30 ? -3.0F : -0.3F;
                left.pitch = right.pitch;
            }
            case MaroonEntity.SPIKES -> {
                right.pitch = t < 22 ? -3.1F * t / 22 : -0.2F;
                left.pitch = right.pitch;
                root.pitch = t >= 22 ? 0.4F : 0;
            }
            case MaroonEntity.MAGNET -> {
                right.roll = t < 40 ? 1.5F : 0;
                left.roll = t < 40 ? -1.5F : 0;
                right.pitch = t < 40 ? -0.3F + MathHelper.sin(time * 1.6F) * 0.1F : -1.6F;
                left.pitch = right.pitch;
                if (t >= 40) root.yaw = (t - 40) * 0.8F;
            }
            case MaroonEntity.RAIN -> {
                left.pitch = -3.0F;
                right.pitch = -3.0F + MathHelper.sin(time * 0.8F) * 0.2F;
            }
            case MaroonEntity.TIDE -> {
                right.pitch = t < 20 ? -3.1F * t / 20 : -0.6F;
                left.pitch = right.pitch;
                root.pitch = t >= 20 ? 0.55F : -0.2F * t / 20;
            }
            default -> {
                // Postura quebrada: curvado, braços largados.
                root.pitch = 0.6F + MathHelper.sin(time * 0.3F) * 0.05F;
                root.roll = MathHelper.sin(time * 0.2F) * 0.08F;
                right.pitch = 0.4F;
                left.pitch = 0.4F;
            }
        }
    }

    private static final class OonModel<T extends MobEntity> extends SinglePartEntityModel<T> {
        private final ModelPart root;
        private final float speed;

        private OonModel(ModelPart root, float speed) {
            this.root = root;
            this.speed = speed;
        }

        @Override
        public ModelPart getPart() {
            return root;
        }

        @Override
        public void setAngles(T entity, float limbAngle, float limbDistance, float time, float headYaw, float headPitch) {
            flow(root, time, speed);
            float strike = MathHelper.sin(entity.handSwingProgress * MathHelper.PI);
            root.getChild("right_arm").roll = 1.38F + MathHelper.sin(time * 0.03F) * 0.07F - strike * 1.2F;
            root.getChild("left_arm").roll = -1.38F - MathHelper.sin(time * 0.03F) * 0.07F;
            root.getChild("right_arm").pitch = -strike * 1.4F;
            root.getChild("head").yaw = MathHelper.sin(time * 0.012F) * 0.3F;
        }
    }

    private static final class OonRenderer<T extends MobEntity> extends MobEntityRenderer<T, OonModel<T>> {
        private final float size;

        private OonRenderer(EntityRendererFactory.Context context, float size, float speed) {
            super(context, new OonModel<T>(context.getPart(OON), speed), size * 1.6F);
            this.size = size;
        }

        @Override
        protected void scale(T entity, MatrixStack matrices, float amount) {
            matrices.scale(size, size, size);
        }

        @Override
        public Identifier getTexture(T entity) {
            return Identifier.of("verden_world", "textures/entity/oon_statue.png");
        }
    }

    private static final class Renderer extends MobEntityRenderer<MaroonEntity, Model> {
        private Renderer(EntityRendererFactory.Context context) {
            super(context, new Model(context.getPart(HUMAN), context.getPart(FUSED)), 0.8F);
        }

        /** Os modelos são desenhados no dobro do tamanho, para terem mais detalhe. */
        @Override
        protected void scale(MaroonEntity boss, MatrixStack matrices, float amount) {
            matrices.scale(0.5F, 0.5F, 0.5F);
        }

        @Override
        public Identifier getTexture(MaroonEntity boss) {
            return Identifier.of("verden_world", boss.stage() == MaroonEntity.FUSED
                    ? "textures/entity/maroon_fused.png" : "textures/entity/maroon.png");
        }
    }
}
