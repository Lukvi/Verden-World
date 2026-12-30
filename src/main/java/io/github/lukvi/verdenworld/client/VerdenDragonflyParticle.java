package io.github.lukvi.verdenworld.client;

import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;

/** Libélula: paira, dispara para outro ponto perto de onde surgiu e paira de novo. */
public final class VerdenDragonflyParticle extends SpriteBillboardParticle {
    private final SpriteProvider sprites;
    private final double homeX, homeY, homeZ;
    private double goalX, goalY, goalZ;

    public VerdenDragonflyParticle(ClientWorld world, double x, double y, double z, SpriteProvider sprites) {
        super(world, x, y, z);
        this.sprites = sprites;
        homeX = goalX = x;
        homeY = goalY = y;
        homeZ = goalZ = z;
        setSprite(sprites.getSprite(0, 1));
        velocityX = velocityY = velocityZ = 0;
        collidesWithWorld = false;
        scale = 0.16F;
        maxAge = 160 + random.nextInt(160);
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
        if (random.nextInt(25) == 0) {
            goalX = homeX + random.nextDouble() * 4 - 2;
            goalY = homeY + random.nextDouble() * 0.7;
            goalZ = homeZ + random.nextDouble() * 4 - 2;
        }
        x += (goalX - x) * 0.18;
        y += (goalY - y) * 0.18 + MathHelper.sin(age * 0.6F) * 0.008;
        z += (goalZ - z) * 0.18;
        setSprite(sprites.getSprite(age % 2, 1));
        setAlpha(Math.min(1F, Math.min(age, maxAge - age) / 10F));
    }

    @Override public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }
}
