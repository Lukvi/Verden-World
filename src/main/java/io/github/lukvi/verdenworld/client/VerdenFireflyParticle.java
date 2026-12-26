package io.github.lukvi.verdenworld.client;

import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;

/** Vagalume: luz própria, voo errante e brilho que pulsa. */
public final class VerdenFireflyParticle extends SpriteBillboardParticle {
    public VerdenFireflyParticle(ClientWorld world, double x, double y, double z, SpriteProvider sprites) {
        super(world, x, y, z, 0.0, 0.0, 0.0);
        setSprite(sprites);
        setColor(0.89F, 0.96F, 0.42F);
        scale = 0.055F;
        maxAge = 60 + random.nextInt(40);
        gravityStrength = 0.0F;
        collidesWithWorld = false;
        setAlpha(0.0F);
    }

    @Override
    public void tick() {
        super.tick();
        velocityX += (random.nextDouble() - 0.5) * 0.004;
        velocityY += (random.nextDouble() - 0.5) * 0.003;
        velocityZ += (random.nextDouble() - 0.5) * 0.004;
        float fade = (float) Math.sin(Math.PI * Math.min(1F, age / (float) maxAge));
        setAlpha(fade * (0.65F + 0.35F * (float) Math.sin(age * 0.3F)));
    }

    @Override
    protected int getBrightness(float tickDelta) {
        return 0xF000F0;
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }
}
