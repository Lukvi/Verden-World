package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.WindPolicy;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;

/** Folha, semente ou névoa levada pelo vento. */
public final class VerdenWindParticle extends SpriteBillboardParticle {
    public enum Style { LEAF, SEED, MIST }

    private final Style style;
    private final float phase;

    public VerdenWindParticle(ClientWorld world, double x, double y, double z, SpriteProvider sprites, Style style) {
        super(world, x, y, z);
        this.style = style;
        setSprite(sprites.getSprite(random));
        phase = random.nextFloat() * MathHelper.TAU;
        velocityX = velocityY = velocityZ = 0;
        collidesWithWorld = style == Style.LEAF;
        gravityStrength = 0;
        scale = switch (style) {
            case LEAF -> 0.11F + random.nextFloat() * 0.05F;
            case SEED -> 0.09F;
            case MIST -> 1.6F + random.nextFloat();
        };
        maxAge = switch (style) {
            case LEAF -> 160 + random.nextInt(80);
            case SEED -> 120 + random.nextInt(80);
            case MIST -> 180 + random.nextInt(60);
        };
        setAlpha(style == Style.MIST ? 0F : 1F);
    }

    @Override public void tick() {
        prevPosX = x;
        prevPosY = y;
        prevPosZ = z;
        prevAngle = angle;
        if (age++ >= maxAge) {
            markDead();
            return;
        }
        double windX = WindPolicy.windX(world.getTime()), windZ = WindPolicy.windZ(world.getTime());
        float sway = MathHelper.sin(age * 0.11F + phase);
        switch (style) {
            case LEAF -> {
                if (onGround) { // descansa no chão e some aos poucos
                    setAlpha(Math.min(1F, (maxAge - age) / 40F));
                    return;
                }
                move(windX + sway * 0.03, -0.035 + Math.abs(sway) * 0.012, windZ + MathHelper.cos(age * 0.09F + phase) * 0.03);
                angle += 0.08F * sway + 0.03F;
            }
            case SEED -> {
                move(windX * 1.3 + sway * 0.008, 0.004 + sway * 0.012, windZ * 1.3);
                angle = sway * 0.25F;
                setAlpha(Math.min(1F, (maxAge - age) / 30F));
            }
            case MIST -> {
                move(windX * 0.25, 0, windZ * 0.25);
                setAlpha(0.2F * MathHelper.sin(MathHelper.PI * age / maxAge));
            }
        }
    }

    @Override public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }
}
