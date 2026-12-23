package io.github.lukvi.verdenworld.client.cinematic;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.LysCinematicEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

/** Recursos GeckoLib do modelo cinematográfico original de Lys. */
public final class LysCinematicModel extends GeoModel<LysCinematicEntity> {
    private static final Identifier MODEL = VerdenWorldMod.id("geo/cinematic/lys.geo.json");
    private static final Identifier TEXTURE = VerdenWorldMod.id("textures/cinematic/lys/lys_base.png");
    private static final Identifier ANIMATION = VerdenWorldMod.id("animations/cinematic/lys.animation.json");

    @Override
    public Identifier getModelResource(LysCinematicEntity animatable) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(LysCinematicEntity animatable) {
        return TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(LysCinematicEntity animatable) {
        return ANIMATION;
    }
}
