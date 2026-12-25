package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.TavernSeatEntity;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;

/** Renderer vazio: a entidade só transporta o passageiro e nunca possui geometria visível. */
public final class TavernSeatRenderer extends EntityRenderer<TavernSeatEntity> {
    public TavernSeatRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(TavernSeatEntity entity) {
        return Identifier.of("verden_world", "textures/entity/tavern_seat.png");
    }
}
