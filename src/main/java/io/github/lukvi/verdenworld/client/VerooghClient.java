package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.FlerinDecorEntity;
import io.github.lukvi.verdenworld.entity.PeacockEntity;
import io.github.lukvi.verdenworld.event.VerooghLife;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.entity.EntityType;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

public final class VerooghClient {
    private static final EntityModelLayer PEACOCK = layer("peacock");

    private VerooghClient() { }

    private static EntityModelLayer layer(String name) {
        return new EntityModelLayer(Identifier.of("verden_world", name), "main");
    }

    public static void register() {
        EntityModelLayerRegistry.registerModelLayer(PEACOCK, VerooghGeometry::peacock);
        EntityRendererRegistry.register(VerooghLife.PEACOCK, PeacockRenderer::new);
        decor(VerooghLife.BANNER, "peacock_banner", VerooghGeometry::banner, (root, time) -> {
            ModelPart top = root.getChild("cloth0");
            // Pano pesado: cada trecho acompanha o de cima com atraso.
            top.pitch = MathHelper.sin(time * 0.06F) * 0.1F;
            top.getChild("cloth1").pitch = MathHelper.sin(time * 0.06F - 0.9F) * 0.16F;
            top.getChild("cloth1").getChild("cloth2").pitch = MathHelper.sin(time * 0.06F - 1.8F) * 0.22F;
        });
        decor(VerooghLife.BONFIRE, "north_bonfire", VerooghGeometry::bonfire, (root, time) -> {
            root.getChild("flame_a").yScale = 0.85F + MathHelper.sin(time * 0.7F) * 0.2F;
            root.getChild("flame_b").yScale = 0.85F + MathHelper.sin(time * 1.1F + 2) * 0.3F;
            root.getChild("flame_b").yaw = time * 0.15F;
        });
        // Os soldados esfregam as mãos junto ao fogo.
        BiConsumer<ModelPart, Float> warming = (root, time) -> {
            float rub = MathHelper.sin(time * 0.5F) * 0.08F * (time % 120 < 60 ? 1 : 0);
            root.getChild("right_arm").pitch = -1.05F + rub;
            root.getChild("left_arm").pitch = -1.05F - rub;
            root.getChild("right_arm").yaw = -0.2F;
            root.getChild("left_arm").yaw = 0.2F;
            root.getChild("head").yaw = MathHelper.sin(time * 0.02F) * 0.5F;
            root.getChild("head").pitch = 0.15F;
        };
        decor(VerooghLife.SOLDIER, "north_soldier", VerooghGeometry::soldierMan, warming);
        decor(VerooghLife.SOLDIER_WOMAN, "north_soldier_woman", VerooghGeometry::soldierWoman,
                (root, time) -> warming.accept(root, time + 37));
    }

    private static void decor(EntityType<FlerinDecorEntity> type, String name, Supplier<TexturedModelData> data,
                              BiConsumer<ModelPart, Float> animation) {
        EntityModelLayer layer = layer(name);
        EntityModelLayerRegistry.registerModelLayer(layer, data::get);
        EntityRendererRegistry.register(type, context -> new DecorRenderer(context, layer, name, animation));
    }

    private static final class DecorModel extends SinglePartEntityModel<FlerinDecorEntity> {
        private final ModelPart root;
        private final BiConsumer<ModelPart, Float> animation;

        private DecorModel(ModelPart root, BiConsumer<ModelPart, Float> animation) {
            this.root = root;
            this.animation = animation;
        }

        @Override
        public ModelPart getPart() {
            return root;
        }

        @Override
        public void setAngles(FlerinDecorEntity entity, float limbAngle, float limbDistance,
                              float time, float headYaw, float headPitch) {
            animation.accept(root, time);
        }
    }

    private static final class DecorRenderer extends MobEntityRenderer<FlerinDecorEntity, DecorModel> {
        private final Identifier texture;

        private DecorRenderer(EntityRendererFactory.Context context, EntityModelLayer layer, String name,
                              BiConsumer<ModelPart, Float> animation) {
            super(context, new DecorModel(context.getPart(layer), animation), 0.4F);
            texture = Identifier.of("verden_world", "textures/entity/" + name + ".png");
        }

        @Override
        public Identifier getTexture(FlerinDecorEntity entity) {
            return texture;
        }
    }

    private static final class PeacockModel extends SinglePartEntityModel<PeacockEntity> {
        private final ModelPart root;

        private PeacockModel(ModelPart root) {
            this.root = root;
        }

        @Override
        public ModelPart getPart() {
            return root;
        }

        @Override
        public void setAngles(PeacockEntity peacock, float limbAngle, float limbDistance,
                              float time, float headYaw, float headPitch) {
            float stride = MathHelper.cos(limbAngle * 0.9F) * limbDistance;
            root.getChild("leg_r").pitch = stride;
            root.getChild("leg_l").pitch = -stride;
            root.getChild("neck").pitch = 0.2F + stride * 0.2F + MathHelper.sin(time * 0.08F) * 0.08F;
            root.getChild("neck").getChild("head").yaw = headYaw * MathHelper.RADIANS_PER_DEGREE * 0.6F;
            boolean open = peacock.isDisplaying();
            for (int i = 0; i < 9; i++) {
                ModelPart feather = root.getChild("feather" + i);
                // Aberta, a cauda vira um leque que treme; fechada, arrasta atrás.
                feather.pitch = open ? -0.15F : -1.45F;
                feather.roll = open ? (i - 4) * 0.36F + MathHelper.sin(time * 0.9F + i) * 0.03F : (i - 4) * 0.05F;
            }
        }
    }

    private static final class PeacockRenderer extends MobEntityRenderer<PeacockEntity, PeacockModel> {
        private PeacockRenderer(EntityRendererFactory.Context context) {
            super(context, new PeacockModel(context.getPart(PEACOCK)), 0.4F);
        }

        @Override
        public Identifier getTexture(PeacockEntity entity) {
            return Identifier.of("verden_world", "textures/entity/peacock.png");
        }
    }
}
