package io.github.lukvi.verdenworld.client;

import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;

/** Partícula pixel-art com deriva, expansão e desaparecimento suaves. */
public final class VerdenMagicParticle extends SpriteBillboardParticle {
    private final float baseScale;

    public VerdenMagicParticle(ClientWorld world, double x, double y, double z,
                               double velocityX, double velocityY, double velocityZ,
                               SpriteProvider sprites, int rgb, float size, int lifetime) {
        super(world, x, y, z, velocityX, velocityY, velocityZ);
        setSprite(sprites);
        setColor(((rgb >> 16) & 0xFF) / 255.0F,
                ((rgb >> 8) & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F);
        this.baseScale = size;
        this.scale = size;
        this.maxAge = lifetime;
        this.gravityStrength = -0.018F;
        this.velocityMultiplier = 0.91F;
        this.collidesWithWorld = false;
    }

    @Override
    public void tick() {
        super.tick();
        if (age < maxAge) {
            float progress = age / (float) maxAge;
            this.scale = baseScale * (0.72F + progress * 0.48F);
            setAlpha(1.0F - progress * progress);
            this.velocityX += Math.sin(age * 0.62) * 0.0018;
            this.velocityZ += Math.cos(age * 0.62) * 0.0018;
        }
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }
}
