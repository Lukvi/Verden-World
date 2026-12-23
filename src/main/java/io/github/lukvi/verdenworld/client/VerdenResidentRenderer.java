package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.util.Identifier;

/** Modelo humanoide de jogador, com a textura pertencente ao perfil do morador. */
public final class VerdenResidentRenderer extends MobEntityRenderer<VerdenResidentEntity, PlayerEntityModel<VerdenResidentEntity>> {
    public VerdenResidentRenderer(EntityRendererFactory.Context context) {
        super(context, new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER), false), 0.5F);
    }

    @Override
    public Identifier getTexture(VerdenResidentEntity entity) {
        String profileId = entity.getProfileId();
        if (!"amalia".equals(profileId) && !"tomas".equals(profileId) && !"ivo".equals(profileId)) {
            return DefaultSkinHelper.getTexture();
        }
        return entity.getResidentProfile().skin();
    }
}
