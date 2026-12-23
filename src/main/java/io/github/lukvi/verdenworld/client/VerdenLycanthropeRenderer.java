package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.VerdenLycanthropeEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

/** Renderização do licantropo com geometria cúbica e textura próprias do mod. */
public final class VerdenLycanthropeRenderer extends MobEntityRenderer<VerdenLycanthropeEntity, VerdenLycanthropeModel> {
    public VerdenLycanthropeRenderer(EntityRendererFactory.Context context) {
        super(context, new VerdenLycanthropeModel(context.getPart(VerdenLycanthropeModel.LAYER)), 0.65F);
    }

    @Override
    public Identifier getTexture(VerdenLycanthropeEntity entity) {
        return VerdenWorldMod.id("textures/entity/lycanthrope.png");
    }
}
