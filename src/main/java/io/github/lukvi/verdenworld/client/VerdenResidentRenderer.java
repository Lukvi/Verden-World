package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

/** Renderer dos habitantes com geometria cúbica própria e textura do perfil. */
public final class VerdenResidentRenderer extends MobEntityRenderer<VerdenResidentEntity, VerdenResidentModel> {
    private static final Identifier[] LOCALS = {
            Identifier.of("verden_world", "textures/entity/residents/local.png"),
            Identifier.of("verden_world", "textures/entity/residents/local_2.png"),
            Identifier.of("verden_world", "textures/entity/residents/local_3.png"),
            Identifier.of("verden_world", "textures/entity/residents/local_4.png")};

    public VerdenResidentRenderer(EntityRendererFactory.Context context) {
        super(context, new VerdenResidentModel(context.getPart(VerdenResidentModel.LAYER)), 0.5F);
    }

    @Override
    public Identifier getTexture(VerdenResidentEntity entity) {
        Identifier skin = entity.getResidentProfile().skin();
        if (!skin.getPath().endsWith("/local.png")) return skin;
        // Gente comum varia de aparência; o UUID mantém cada pessoa sempre igual.
        return LOCALS[Math.floorMod(entity.getUuid().hashCode(), LOCALS.length)];
    }
}
