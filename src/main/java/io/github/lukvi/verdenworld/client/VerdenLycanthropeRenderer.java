package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenLycanthropeEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.WolfEntityModel;
import net.minecraft.util.Identifier;

/** Renderização provisória com o modelo agressivo de lobo; arte própria fica para etapa visual. */
public final class VerdenLycanthropeRenderer extends MobEntityRenderer<VerdenLycanthropeEntity, WolfEntityModel<VerdenLycanthropeEntity>> {
    private static final Identifier TEXTURE = Identifier.ofVanilla("textures/entity/wolf/wolf_angry.png");

    public VerdenLycanthropeRenderer(EntityRendererFactory.Context context) {
        super(context, new WolfEntityModel<>(context.getPart(EntityModelLayers.WOLF)), 0.65F);
    }

    @Override
    public Identifier getTexture(VerdenLycanthropeEntity entity) {
        return TEXTURE;
    }
}
