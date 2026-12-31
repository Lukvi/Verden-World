package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.MorkeistEntity;
import io.github.lukvi.verdenworld.morke.Morke;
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
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Mesmo corpo e mesmas peças dos moradores: cabelo, capuz, saia, capa e coroa. */
public final class MorkeistRenderer extends BipedEntityRenderer<MorkeistEntity, BipedEntityModel<MorkeistEntity>> {
    public static final EntityModelLayer HOODED = new EntityModelLayer(Identifier.of("verden_world", "morke"), "hooded");
    public static final EntityModelLayer FARK = new EntityModelLayer(Identifier.of("verden_world", "morke"), "fark");

    public static final EntityModelLayer SHADOW = new EntityModelLayer(Identifier.of("verden_world", "morke"), "shadow");

    public static TexturedModelData shadow() {
        ModelData data = base(false);
        ModelPartData body = data.getRoot().getChild("body");
        for (int side : new int[] {-1, 1})
            body.addChild("wing" + side, ModelPartBuilder.create().uv(0, 113).cuboid(side < 0 ? -12.0F : 0.0F,
                    -2.0F, 0.0F, 12.0F, 14.0F, 0.6F), ModelTransform.of(side * 3.0F, 1.0F, 3.0F, 0.0F, -side * 0.45F, side * -0.2F));
        return TexturedModelData.of(data, 128, 128);
    }

    public MorkeistRenderer(EntityRendererFactory.Context context, EntityModelLayer layer) {
        super(context, new BipedEntityModel<>(context.getPart(layer)), 0.5F);
    }

    public MorkeistRenderer(EntityRendererFactory.Context context, boolean fark) {
        super(context, new BipedEntityModel<>(context.getPart(fark ? FARK : HOODED)), 0.5F);
    }

    public static TexturedModelData hooded() { return data(false); }

    public static TexturedModelData fark() { return data(true); }

    private static TexturedModelData data(boolean fark) { return TexturedModelData.of(base(fark), 128, 128); }

    private static ModelData base(boolean fark) {
        ModelData data = BipedEntityModel.getModelData(Dilation.NONE, 0.0F);
        ModelPartData root = data.getRoot();
        root.addChild("left_arm", ModelPartBuilder.create().uv(32, 48).cuboid(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(5.0F, 2.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(16, 48).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                ModelTransform.pivot(1.9F, 12.0F, 0.0F));
        ModelPartData head = root.getChild("head"), body = root.getChild("body");
        if (fark) {
            head.addChild("hair_long", ModelPartBuilder.create().uv(52, 83).cuboid(-4.4F, -7.0F, 3.2F, 8.8F, 11.0F, 1.6F), ModelTransform.NONE);
            head.addChild("hair_sides", ModelPartBuilder.create().uv(36, 97).cuboid(-4.5F, -8.4F, -3.8F, 9.0F, 3.0F, 8.4F), ModelTransform.NONE);
            body.addChild("collar", ModelPartBuilder.create().uv(0, 110).cuboid(-4.4F, -0.4F, -2.5F, 8.8F, 1.8F, 5.0F), ModelTransform.NONE);
        } else {
            head.addChild("hood", ModelPartBuilder.create().uv(0, 64).cuboid(-4.6F, -9.0F, -3.6F, 9.2F, 9.6F, 8.6F), ModelTransform.NONE);
        }
        head.addChild("crown", ModelPartBuilder.create().uv(72, 97).cuboid(-4.4F, -10.6F, -4.4F, 8.8F, 2.4F, 8.8F,
                new Dilation(0.35F)), ModelTransform.NONE);
        body.addChild("skirt", ModelPartBuilder.create().uv(38, 64).cuboid(-4.6F, 9.0F, -2.8F, 9.2F, 8.5F, 5.6F), ModelTransform.NONE);
        body.addChild("cape", ModelPartBuilder.create().uv(70, 64).cuboid(-4.5F, 0.0F, 2.2F, 9.0F, 14.0F, 0.7F), ModelTransform.NONE);
        return data;
    }

    @Override
    public Identifier getTexture(MorkeistEntity entity) {
        String name = entity.getType() == Morke.SHADOW ? "sombra" : entity.getType() == Morke.FARK ? "fark" : entity.getType() == Morke.CONJURER ? "conjurador"
                : entity.getType() == Morke.GUARDIAN ? "guardiao" : "acolito";
        return VerdenWorldMod.id("textures/entity/morke/" + name + ".png");
    }

    @Override
    protected void scale(MorkeistEntity entity, MatrixStack matrices, float amount) {
        float size = entity.getType() == Morke.FARK ? 1.18F : entity.getType() == Morke.GUARDIAN ? 1.12F : 0.95F;
        matrices.scale(size, size, size);
    }
}
