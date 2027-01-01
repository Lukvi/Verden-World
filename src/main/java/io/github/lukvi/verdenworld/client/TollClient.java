package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.VerdenMentorEntity;
import io.github.lukvi.verdenworld.event.TollService;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

/** O cobrador encapuzado, com manto, e Franklin Kurt, com óculos e a manopla de cilindros. */
final class TollClient {
    private static final EntityModelLayer COLLECTOR = layer("cobrador"), FRANKLIN = layer("franklin");

    private TollClient() { }

    private static EntityModelLayer layer(String name) {
        return new EntityModelLayer(VerdenWorldMod.id(name), "main");
    }

    static void register() {
        EntityModelLayerRegistry.registerModelLayer(COLLECTOR, TollClient::collector);
        EntityModelLayerRegistry.registerModelLayer(FRANKLIN, TollClient::franklin);
        EntityRendererRegistry.register(TollService.COLLECTOR, context -> new Actor(context, COLLECTOR, "cobrador"));
        EntityRendererRegistry.register(TollService.FRANKLIN, context -> new Actor(context, FRANKLIN, "franklin"));
    }

    private static TexturedModelData collector() {
        ModelData data = BipedEntityModel.getModelData(Dilation.NONE, 0.0F);
        ModelPartData body = data.getRoot().getChild("body");
        body.addChild("robe", ModelPartBuilder.create().uv(0, 48).cuboid(-4.5F, 10, -2.5F, 9, 11, 5), ModelTransform.NONE);
        body.addChild("cloak", ModelPartBuilder.create().uv(28, 48).cuboid(-5, 0, 2.2F, 10, 15, 1),
                ModelTransform.of(0, 0, 0, 0.1F, 0, 0));
        return TexturedModelData.of(data, 64, 64);
    }

    private static TexturedModelData franklin() {
        ModelData data = BipedEntityModel.getModelData(Dilation.NONE, 0.0F);
        ModelPartData arm = data.getRoot().getChild("right_arm");
        arm.addChild("gauntlet", ModelPartBuilder.create().uv(0, 32).cuboid(-3.5F, 4, -2.5F, 5, 7, 5), ModelTransform.NONE);
        for (int i = 0; i < 3; i++)
            arm.addChild("cylinder" + i, ModelPartBuilder.create().uv(24, 32).cuboid(-4.5F, 4.5F, -2 + i * 1.5F, 1, 5, 1),
                    ModelTransform.NONE);
        data.getRoot().getChild("body").addChild("coat",
                ModelPartBuilder.create().uv(0, 48).cuboid(-4.5F, 10, -2.5F, 9, 9, 5), ModelTransform.NONE);
        return TexturedModelData.of(data, 64, 64);
    }

    private static final class Actor extends BipedEntityRenderer<VerdenMentorEntity, BipedEntityModel<VerdenMentorEntity>> {
        private final Identifier skin;

        Actor(EntityRendererFactory.Context context, EntityModelLayer layer, String name) {
            super(context, new BipedEntityModel<>(context.getPart(layer)), 0.5F);
            skin = VerdenWorldMod.id("textures/entity/v2/" + name + ".png");
        }

        @Override
        public Identifier getTexture(VerdenMentorEntity entity) {
            return skin;
        }
    }
}
