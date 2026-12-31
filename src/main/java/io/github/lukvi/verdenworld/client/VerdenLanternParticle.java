package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.WindPolicy;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;

/** Lanterna de papel que sobe devagar, levada pelo vento, com a chama tremulando. */
public final class VerdenLanternParticle extends SpriteBillboardParticle {
    private final SpriteProvider sprites;
    private final int colour;
    private final float phase;

    public VerdenLanternParticle(ClientWorld world, double x, double y, double z, SpriteProvider sprites) {
        super(world, x, y, z);
        this.sprites = sprites;
        // As texturas vêm em pares (dois quadros por cor); âmbar é a mais comum.
        colour = random.nextInt(5) < 2 ? 0 : random.nextInt(4);
        phase = random.nextFloat() * MathHelper.TAU;
        setSprite(sprites.getSprite(colour * 2, 7));
        velocityX = velocityY = velocityZ = 0;
        collidesWithWorld = false;
        scale = 0.42F + random.nextFloat() * 0.12F;
        maxAge = 700 + random.nextInt(300);
        setAlpha(0F);
    }

    @Override public void tick() {
        prevPosX = x;
        prevPosY = y;
        prevPosZ = z;
        if (age++ >= maxAge) {
            markDead();
            return;
        }
        x += WindPolicy.windX(world.getTime()) * 0.35 + MathHelper.sin(age * 0.021F + phase) * 0.008;
        y += 0.045 + MathHelper.sin(age * 0.05F + phase) * 0.006;
        z += WindPolicy.windZ(world.getTime()) * 0.35 + MathHelper.cos(age * 0.017F + phase) * 0.008;
        setSprite(sprites.getSprite(colour * 2 + (age / 5 + (int) phase) % 2, 7));
        setAlpha(Math.min(1F, Math.min(age / 25F, (maxAge - age) / 120F)));
    }

    @Override protected int getBrightness(float tickDelta) {
        return 0xF000F0;
    }

    @Override public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }
}
