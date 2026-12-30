package io.github.lukvi.verdenworld.client;

import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;

/** Mariposa que circula uma luz, ou faísca que sobe de uma fogueira. */
public final class VerdenNightLightParticle extends SpriteBillboardParticle {
    private final SpriteProvider sprites;
    private final boolean moth;
    private final double centreX, centreY, centreZ;
    private final float phase;

    public VerdenNightLightParticle(ClientWorld world, double x, double y, double z, SpriteProvider sprites,
                                    boolean moth) {
        super(world, x, y, z);
        this.sprites = sprites;
        this.moth = moth;
        centreX = x;
        centreY = y;
        centreZ = z;
        phase = random.nextFloat() * MathHelper.TAU;
        setSprite(sprites.getSprite(0, 1));
        velocityX = velocityY = velocityZ = 0;
        collidesWithWorld = false;
        scale = moth ? 0.09F : 0.05F + random.nextFloat() * 0.03F;
        maxAge = moth ? 100 + random.nextInt(100) : 25 + random.nextInt(30);
        setAlpha(moth ? 0F : 1F);
    }

    @Override public void tick() {
        prevPosX = x;
        prevPosY = y;
        prevPosZ = z;
        if (age++ >= maxAge) {
            markDead();
            return;
        }
        if (moth) {
            // Voltas irregulares em torno da luz, com as asas batendo.
            float turn = phase + age * 0.23F;
            double radius = 0.45 + 0.2 * MathHelper.sin(age * 0.07F + phase);
            x = centreX + MathHelper.cos(turn) * radius;
            z = centreZ + MathHelper.sin(turn) * radius;
            y = centreY + MathHelper.sin(age * 0.19F + phase) * 0.25;
            setSprite(sprites.getSprite(age / 2 % 2, 1));
            setAlpha(Math.min(1F, Math.min(age, maxAge - age) / 12F));
        } else {
            x += MathHelper.sin(age * 0.3F + phase) * 0.012;
            y += 0.06 * (1F - age / (float) maxAge) + 0.015;
            z += MathHelper.cos(age * 0.27F + phase) * 0.012;
            setAlpha(1F - age / (float) maxAge);
        }
    }

    @Override protected int getBrightness(float tickDelta) {
        return moth ? super.getBrightness(tickDelta) : 0xF000F0;
    }

    @Override public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }
}
