package io.github.lukvi.verdenworld.client.cinematic;

import io.github.lukvi.verdenworld.entity.LysCinematicEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Renderer GeckoLib do ator 3D de Lys. */
public final class LysCinematicRenderer extends GeoEntityRenderer<LysCinematicEntity> {
    public LysCinematicRenderer(EntityRendererFactory.Context context) {
        super(context, new LysCinematicModel());
        this.shadowRadius = 0.25F;
    }
}
