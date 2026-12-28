package io.github.lukvi.verdenworld.client;

import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;

/** Cortina de aurora ou rastro de estrela cadente, sempre com luz própria. */
public final class VerdenSkyParticle extends SpriteBillboardParticle {
    private final boolean aurora;

    public VerdenSkyParticle(ClientWorld world, double x, double y, double z, double vx, double vy, double vz,
                             SpriteProvider sprites, boolean aurora) {
        super(world, x, y, z);
        this.aurora = aurora;
        setSprite(sprites.getSprite(random));
        velocityX = aurora ? 0 : vx;
        velocityY = aurora ? 0 : vy;
        velocityZ = aurora ? 0 : vz;
        collidesWithWorld = false;
        scale = aurora ? 5F + random.nextFloat() * 3F : 0.55F;
        maxAge = aurora ? 200 + random.nextInt(80) : 22;
        setAlpha(aurora ? 0F : 1F);
    }

    @Override public void tick() {
        prevPosX = x;
        prevPosY = y;
        prevPosZ = z;
        if (age++ >= maxAge) {
            markDead();
            return;
        }
        if (aurora) {
            x += MathHelper.sin((world.getTime() + (float) z) * 0.01F) * 0.03;
            setAlpha(0.45F * MathHelper.sin(MathHelper.PI * age / maxAge));
        } else {
            x += velocityX;
            y += velocityY;
            z += velocityZ;
            setAlpha(1F - age / (float) maxAge);
            scale *= 0.96F;
        }
    }

    @Override protected int getBrightness(float tickDelta) {
        return 0xF000F0;
    }

    @Override public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }
}
