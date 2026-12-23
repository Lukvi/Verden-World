package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.Identifier;

/** Modelo humanoide de jogador, com a textura pertencente ao perfil do morador. */
public final class VerdenResidentRenderer extends MobEntityRenderer<VerdenResidentEntity, PlayerEntityModel<VerdenResidentEntity>> {
    public VerdenResidentRenderer(EntityRendererFactory.Context context) {
        super(context, new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER), false), 0.5F);
    }

    @Override
    public Identifier getTexture(VerdenResidentEntity entity) {
        // Todo perfil de Verden fornece uma textura própria; o fallback vanilla
        // escondia as skins de Lina, guardas, viajantes e comerciantes.
        return entity.getResidentProfile().skin();
    }
}
