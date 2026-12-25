package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenLeviathanEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

/** Renderizador exclusivo do Leviatã; a textura é gerada em pixel art pelo mod. */
public final class VerdenLeviathanRenderer
        extends MobEntityRenderer<VerdenLeviathanEntity, VerdenLeviathanModel> {
    public VerdenLeviathanRenderer(EntityRendererFactory.Context context) {
        super(context, new VerdenLeviathanModel(context.getPart(VerdenLeviathanModel.LAYER)), 1.35F);
        LeviathanTexture.register();
    }

    @Override
    public Identifier getTexture(VerdenLeviathanEntity entity) {
        return LeviathanTexture.ID;
    }
}
