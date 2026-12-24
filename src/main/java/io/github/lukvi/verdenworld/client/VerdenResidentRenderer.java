package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

/** Renderer dos habitantes com geometria cúbica própria e textura do perfil. */
public final class VerdenResidentRenderer extends MobEntityRenderer<VerdenResidentEntity, VerdenResidentModel> {
    public VerdenResidentRenderer(EntityRendererFactory.Context context) {
        super(context, new VerdenResidentModel(context.getPart(VerdenResidentModel.LAYER)), 0.5F);
    }

    @Override
    public Identifier getTexture(VerdenResidentEntity entity) {
        if (entity.getIntroductionCrowdOwner() != null) {
            // Variações puramente visuais reutilizam skins já existentes; não
            // atribuem nomes, profissões ou identidades dos moradores ao figurante.
            return switch (Math.floorMod(entity.getIntroductionCrowdSlot(), 5)) {
                case 0 -> VerdenWorldMod.id("textures/entity/residents/amalia.png");
                case 1 -> VerdenWorldMod.id("textures/entity/residents/tomas.png");
                case 2 -> VerdenWorldMod.id("textures/entity/residents/ivo.png");
                case 3 -> VerdenWorldMod.id("textures/entity/residents/market_vendor.png");
                default -> VerdenWorldMod.id("textures/entity/residents/local.png");
            };
        }
        return entity.getResidentProfile().skin();
    }
}
