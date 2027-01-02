package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.event.JordLife;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

import java.util.function.Supplier;

public final class JordClient {
    private JordClient() { }

    /** Como animar: partes do modelo, a criatura, tempo, passada (ângulo e distância) e giro da cabeça. */
    interface Animation {
        void apply(ModelPart root, MobEntity entity, float time, float limbAngle, float limbDistance, float headYaw);
    }

    public static void register() {
        add(JordLife.GARGOYLE, "jord_gargoyle", JordGeometry::gargoyle, false, (root, entity, time, a, d, yaw) -> {
            boolean night = JordLife.isNight(entity.getWorld());
            root.getChild("head").getChild("eye_r").visible = night;
            root.getChild("head").getChild("eye_l").visible = night;
            // À noite a cabeça de pedra acompanha, bem devagar, quem passa.
            float turn = 0;
            var player = MinecraftClient.getInstance().player;
            if (night && player != null && player.squaredDistanceTo(entity) < 100) {
                float target = (float) Math.toDegrees(Math.atan2(-(player.getX() - entity.getX()), player.getZ() - entity.getZ()));
                turn = MathHelper.clamp(MathHelper.wrapDegrees(target - entity.bodyYaw), -55, 55);
            }
            root.getChild("head").yaw = turn * MathHelper.RADIANS_PER_DEGREE;
        });
        add(JordLife.LAMP, "jord_lamp", JordGeometry::lamp, true, (root, entity, time, a, d, yaw) ->
                root.getChild("lamp").roll = MathHelper.sin(time * 0.05F) * 0.12F);
        add(JordLife.STALL, "jord_stall", JordGeometry::stall, true, (root, entity, time, a, d, yaw) -> {
            boolean open = JordLife.isNight(entity.getWorld());
            for (String part : new String[]{"head", "body", "right_arm", "left_arm", "right_leg", "left_leg",
                    "good0", "good1", "good2", "good3", "glow"}) {
                root.getChild(part).visible = open;
            }
            root.getChild("tarp").visible = !open;
            root.getChild("right_arm").pitch = -0.6F + MathHelper.sin(time * 0.09F) * 0.25F;
            root.getChild("head").yaw = MathHelper.sin(time * 0.03F) * 0.45F;
        });
        add(JordLife.PATROL, "jord_patrol", JordGeometry::patrol, false, (root, entity, time, angle, distance, yaw) -> {
            float stride = MathHelper.cos(angle * 0.6662F) * distance;
            root.getChild("right_leg").pitch = stride * 1.3F;
            root.getChild("left_leg").pitch = -stride * 1.3F;
            root.getChild("right_arm").pitch = -0.15F - stride * 0.3F;
            // A lanterna vai erguida, balançando no passo.
            root.getChild("left_arm").pitch = -0.75F + stride * 0.25F + MathHelper.sin(time * 0.07F) * 0.05F;
            root.getChild("head").yaw = yaw * MathHelper.RADIANS_PER_DEGREE;
        });
        add(JordLife.BELL, "jord_bell", JordNightGeometry::bell, false, (root, entity, time, a, d, yaw) -> {
            long day = entity.getWorld().getTimeOfDay() % 24000;
            boolean ringing = day >= 12500 && day < 12680 || day >= 23500 && day < 23680;
            root.getChild("bell").roll = ringing ? MathHelper.sin(time * 0.21F) * 0.7F : MathHelper.sin(time * 0.02F) * 0.04F;
        });
        add(JordLife.MUSICIAN, "jord_musician", JordNightGeometry::musician, false, (root, entity, time, a, d, yaw) -> {
            boolean playing = JordLife.isNight(entity.getWorld());
            // De dia ficam só o caixote e a tigela.
            for (String part : new String[]{"head", "body", "right_arm", "left_arm", "right_leg", "left_leg", "lute"}) {
                root.getChild(part).visible = playing;
            }
            root.getChild("right_arm").pitch = -0.75F + MathHelper.sin(time * 0.7F) * 0.14F;
            root.getChild("right_arm").yaw = -0.35F;
            root.getChild("left_arm").pitch = -1.0F;
            root.getChild("left_arm").yaw = 0.3F;
            root.getChild("head").roll = MathHelper.sin(time * 0.09F) * 0.14F;
        });
        add(JordLife.CAT, "jord_cat", JordNightGeometry::cat, false, (root, entity, time, angle, distance, yaw) -> {
            boolean awake = JordLife.isNight(entity.getWorld()) || distance > 0.05F;
            float stride = MathHelper.cos(angle * 1.4F) * distance;
            for (String leg : new String[]{"leg_fr", "leg_fl", "leg_br", "leg_bl"}) root.getChild(leg).visible = awake;
            root.getChild("leg_fr").pitch = stride;
            root.getChild("leg_bl").pitch = stride;
            root.getChild("leg_fl").pitch = -stride;
            root.getChild("leg_br").pitch = -stride;
            // Dormindo: deita a barriga no chão, baixa a cabeça, enrola a cauda e respira.
            root.pivotY = awake ? 0 : 3.6F + MathHelper.sin(time * 0.05F) * 0.25F;
            ModelPart head = root.getChild("head");
            head.pivotY = awake ? 16.4F : 18.2F;
            head.pitch = awake ? 0 : 0.35F;
            head.yaw = awake ? yaw * MathHelper.RADIANS_PER_DEGREE : 0.5F;
            ModelPart tail = root.getChild("tail");
            tail.pitch = awake ? 0.5F + MathHelper.sin(time * 0.12F) * 0.3F : -0.05F;
            tail.yaw = awake ? MathHelper.sin(time * 0.09F) * 0.3F : 1.9F;
        });
        add(JordLife.RAT, "jord_rat", JordGeometry::rat, false, (root, entity, time, angle, distance, yaw) -> {
            float stride = MathHelper.cos(angle * 2.0F) * distance;
            root.getChild("leg_fr").pitch = stride;
            root.getChild("leg_bl").pitch = stride;
            root.getChild("leg_fl").pitch = -stride;
            root.getChild("leg_br").pitch = -stride;
            root.getChild("tail").yaw = MathHelper.sin(time * 0.2F) * 0.45F;
            // Fareja em tremidinhas.
            root.getChild("head").pitch = time % 60 < 20 ? MathHelper.sin(time * 1.6F) * 0.18F : 0;
        });
    }

    private static final java.util.Set<String> LAYERS = new java.util.HashSet<>();

    static <T extends MobEntity> void add(EntityType<T> type, String name, Supplier<TexturedModelData> data,
                                                  boolean glows, Animation animation) {
        // Camada própria deste método ("jord"), e uma vez só: registrar a mesma duas vezes derruba o jogo.
        EntityModelLayer layer = new EntityModelLayer(Identifier.of("verden_world", name), "jord");
        Identifier texture = Identifier.of("verden_world", "textures/entity/" + name + ".png");
        if (LAYERS.add(name)) EntityModelLayerRegistry.registerModelLayer(layer, data::get);
        EntityRendererRegistry.register(type, context ->
                new Renderer<T>(context, new Model<T>(context.getPart(layer), animation), texture, glows));
    }

    private static final class Model<T extends MobEntity> extends SinglePartEntityModel<T> {
        private final ModelPart root;
        private final Animation animation;

        private Model(ModelPart root, Animation animation) {
            this.root = root;
            this.animation = animation;
        }

        @Override
        public ModelPart getPart() {
            return root;
        }

        @Override
        public void setAngles(T entity, float limbAngle, float limbDistance, float time, float headYaw, float headPitch) {
            animation.apply(root, entity, time, limbAngle, limbDistance, headYaw);
        }
    }

    private static final class Renderer<T extends MobEntity> extends MobEntityRenderer<T, Model<T>> {
        private final Identifier texture;
        private final boolean glows;

        private Renderer(EntityRendererFactory.Context context, Model<T> model, Identifier texture, boolean glows) {
            super(context, model, 0.3F);
            this.texture = texture;
            this.glows = glows;
        }

        @Override
        public Identifier getTexture(T entity) {
            return texture;
        }

        @Override
        protected int getBlockLight(T entity, BlockPos pos) {
            return glows && JordLife.isNight(entity.getWorld()) ? 15 : super.getBlockLight(entity, pos);
        }
    }
}
