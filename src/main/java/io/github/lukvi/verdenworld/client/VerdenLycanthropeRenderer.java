package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenLycanthropeEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.util.Identifier;

/**
 * Renderizador provisório humanoide. Usa a geometria vanilla como placeholder
 * até recebermos o modelo e a textura próprios do licantropo.
 */
public final class VerdenLycanthropeRenderer extends MobEntityRenderer<VerdenLycanthropeEntity, BipedEntityModel<VerdenLycanthropeEntity>> {
    private static final Identifier TEXTURE =
            Identifier.ofVanilla("textures/entity/zombie/husk.png");

    public VerdenLycanthropeRenderer(EntityRendererFactory.Context context) {
        super(context, new BipedEntityModel<>(context.getPart(EntityModelLayers.ZOMBIE)), 0.65F);
    }

    @Override
    public Identifier getTexture(VerdenLycanthropeEntity entity) {
        return TEXTURE;
    }
}
