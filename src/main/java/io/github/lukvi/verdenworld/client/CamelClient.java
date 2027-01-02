package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.TransportContent;
import io.github.lukvi.verdenworld.entity.CaravanCamelEntity;
import io.github.lukvi.verdenworld.entity.VerdenRidingCamelEntity;
import io.github.lukvi.verdenworld.event.FlerinCaravan;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import java.util.function.Predicate;

public final class CamelClient {
    private static final EntityModelLayer LAYER =
            new EntityModelLayer(Identifier.of("verden_world", "caravan_camel"), "main");
    private static final Identifier TEXTURE = Identifier.of("verden_world", "textures/entity/caravan_camel.png");

    private CamelClient() { }

    public static void register() {
        EntityModelLayerRegistry.registerModelLayer(LAYER, CamelGeometry::camel);
        EntityRendererRegistry.register(FlerinCaravan.CAMEL, context ->
                new Renderer<CaravanCamelEntity>(context, CaravanCamelEntity::isResting, true));
        // A montaria do jogador é o mesmo camelo sem os fardos, para caber o cavaleiro.
        EntityRendererRegistry.register(TransportContent.RIDING_CAMEL, context ->
                new Renderer<VerdenRidingCamelEntity>(context, VerdenRidingCamelEntity::isSitting, false));
    }

    private static final class Model<T extends MobEntity> extends SinglePartEntityModel<T> {
        private final ModelPart root;

        private final Predicate<T> sitting;

        private Model(ModelPart root, Predicate<T> sitting, boolean cargo) {
            this.root = root;
            this.sitting = sitting;
            for (String load : new String[]{"bale_r", "bale_l", "jar_r", "jar_l", "roll"})
                root.getChild(load).visible = cargo;
        }

        @Override
        public ModelPart getPart() {
            return root;
        }

        @Override
        public void setAngles(T camel, float limbAngle, float limbDistance,
                              float time, float headYaw, float headPitch) {
            boolean resting = sitting.test(camel);
            float stride = MathHelper.cos(limbAngle * 0.5F) * 0.9F * limbDistance;
            // Passo de camelo: as duas patas do mesmo lado avançam juntas. Deitado, elas se dobram.
            root.getChild("leg_fr").pitch = resting ? -1.55F : stride;
            root.getChild("leg_br").pitch = resting ? 1.55F : stride;
            root.getChild("leg_fl").pitch = resting ? -1.55F : -stride;
            root.getChild("leg_bl").pitch = resting ? 1.55F : -stride;
            root.pivotY = resting ? 11.5F : Math.abs(MathHelper.sin(limbAngle * 0.5F)) * limbDistance * -0.8F;
            ModelPart neck = root.getChild("neck");
            neck.pitch = 0.35F + MathHelper.sin(time * 0.05F) * 0.08F + stride * 0.15F;
            neck.yaw = MathHelper.clamp(headYaw, -40, 40) * MathHelper.RADIANS_PER_DEGREE * 0.6F;
            ModelPart head = neck.getChild("head");
            // Rumina de vez em quando.
            boolean chewing = time % 120 < 45;
            head.pitch = -0.35F + (chewing ? MathHelper.sin(time * 0.6F) * 0.08F : 0);
            head.getChild("ear_r").roll = -0.35F - (time % 90 < 6 ? 0.4F : 0);
            head.getChild("ear_l").roll = 0.35F + (time % 130 < 6 ? 0.4F : 0);
            neck.getChild("bell").roll = stride * 0.6F;
            root.getChild("tail").roll = MathHelper.sin(time * 0.12F) * 0.3F;
        }
    }

    private static final class Renderer<T extends MobEntity> extends MobEntityRenderer<T, Model<T>> {
        private Renderer(EntityRendererFactory.Context context, Predicate<T> sitting, boolean cargo) {
            super(context, new Model<T>(context.getPart(LAYER), sitting, cargo), 0.8F);
        }

        @Override
        public Identifier getTexture(T camel) {
            return TEXTURE;
        }
    }
}
