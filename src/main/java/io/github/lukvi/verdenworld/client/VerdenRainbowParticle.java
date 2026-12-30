package io.github.lukvi.verdenworld.client;

import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;

/** Um pedaço macio e parado de uma faixa do arco-íris. */
public final class VerdenRainbowParticle extends SpriteBillboardParticle {
    public VerdenRainbowParticle(ClientWorld world, double x, double y, double z, SpriteProvider sprites,
                                 float red, float green, float blue) {
        super(world, x, y, z);
        setSprite(sprites.getSprite(random));
        setColor(red, green, blue);
        velocityX = velocityY = velocityZ = 0;
        collidesWithWorld = false;
        scale = 1.7F;
        maxAge = 120 + random.nextInt(40);
        setAlpha(0F);
    }

    @Override public void tick() {
        prevPosX = x;
        prevPosY = y;
        prevPosZ = z;
        if (age++ >= maxAge) markDead();
        else setAlpha(0.22F * MathHelper.sin(MathHelper.PI * age / maxAge));
    }

    @Override protected int getBrightness(float tickDelta) {
        return 0xF000F0;
    }

    @Override public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }
}
