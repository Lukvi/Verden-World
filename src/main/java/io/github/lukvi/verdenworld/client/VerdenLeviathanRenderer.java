package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenLeviathanEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.util.Identifier;

/** Renderizador exclusivo do Leviatã; a textura é gerada em pixel art pelo mod. */
public final class VerdenLeviathanRenderer
        extends MobEntityRenderer<VerdenLeviathanEntity, VerdenLeviathanModel> {
    public VerdenLeviathanRenderer(EntityRendererFactory.Context context) {
        super(context, new VerdenLeviathanModel(context.getPart(VerdenLeviathanModel.LAYER)), 1.35F);
        LeviathanTexture.register();
        // Olhos emissivos: continuam visíveis no escuro e debaixo d'água.
        addFeature(new EyesFeatureRenderer<VerdenLeviathanEntity, VerdenLeviathanModel>(this) {
            @Override
            public RenderLayer getEyesTexture() {
                return RenderLayer.getEyes(LeviathanTexture.EYES_ID);
            }
        });
    }

    @Override
    public Identifier getTexture(VerdenLeviathanEntity entity) {
        return LeviathanTexture.ID;
    }
}
