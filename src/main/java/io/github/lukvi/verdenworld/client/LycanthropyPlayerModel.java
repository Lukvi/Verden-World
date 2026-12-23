package io.github.lukvi.verdenworld.client;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.util.Identifier;

/** Cabeça bestial cúbica usada como camada visual sobre jogadores transformados. */
public final class LycanthropyPlayerModel {
    public static final net.minecraft.client.render.entity.model.EntityModelLayer LAYER =
            new net.minecraft.client.render.entity.model.EntityModelLayer(
                    Identifier.of("verden_world", "lycanthropy_player"), "main");

    private LycanthropyPlayerModel() { }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData head = root.addChild("head", ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-5.0F, -9.0F, -5.0F, 10.0F, 9.0F, 10.0F),
                ModelTransform.NONE);
        head.addChild("muzzle", ModelPartBuilder.create().uv(40, 0)
                        .cuboid(-2.5F, -2.0F, -3.5F, 5.0F, 3.0F, 4.0F),
                ModelTransform.pivot(0.0F, -1.0F, -4.0F));
        head.addChild("left_ear", ModelPartBuilder.create().uv(64, 0)
                        .cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                ModelTransform.pivot(-3.0F, -8.0F, 0.0F));
        head.addChild("right_ear", ModelPartBuilder.create().uv(64, 0)
                        .cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                ModelTransform.pivot(3.0F, -8.0F, 0.0F));
        head.addChild("left_fang", ModelPartBuilder.create().uv(120, 8)
                        .cuboid(-0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                ModelTransform.pivot(-1.5F, -1.0F, -6.0F));
        head.addChild("right_fang", ModelPartBuilder.create().uv(120, 8)
                        .cuboid(-0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                ModelTransform.pivot(1.5F, -1.0F, -6.0F));
        return TexturedModelData.of(data, 128, 128);
    }
}
