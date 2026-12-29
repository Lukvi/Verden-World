package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.WindPolicy;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

/** Reflexo de sol, espuma de queda d'água ou folha boiando. */
public final class VerdenWaterParticle extends SpriteBillboardParticle {
    public enum Style { GLINT, FOAM, LEAF }

    private final Style style;

    public VerdenWaterParticle(ClientWorld world, double x, double y, double z, SpriteProvider sprites, Style style) {
        super(world, x, y, z);
        this.style = style;
        setSprite(sprites.getSprite(random));
        velocityX = velocityY = velocityZ = 0;
        collidesWithWorld = false;
        switch (style) {
            case GLINT -> {
                scale = 0.09F + random.nextFloat() * 0.07F;
                maxAge = 14 + random.nextInt(14);
            }
            case FOAM -> {
                scale = 0.16F + random.nextFloat() * 0.14F;
                maxAge = 16 + random.nextInt(14);
                velocityX = (random.nextDouble() - 0.5) * 0.09;
                velocityY = 0.04 + random.nextDouble() * 0.07;
                velocityZ = (random.nextDouble() - 0.5) * 0.09;
            }
            case LEAF -> {
                scale = 0.13F;
                maxAge = 240 + random.nextInt(120);
            }
        }
        setAlpha(0F);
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
        float life = MathHelper.sin(MathHelper.PI * age / maxAge);
        switch (style) {
            case GLINT -> setAlpha(life);
            case FOAM -> {
                velocityY -= 0.008;
                x += velocityX;
                y += velocityY;
                z += velocityZ;
                setAlpha(0.85F * (1F - age / (float) maxAge));
                scale *= 1.02F;
            }
            case LEAF -> {
                // Deriva com o vento e some se sair da água.
                x += WindPolicy.windX(world.getTime()) * 0.2;
                z += WindPolicy.windZ(world.getTime()) * 0.2;
                angle += 0.008F;
                setAlpha(Math.min(1F, life * 4F));
                if (!world.getFluidState(BlockPos.ofFloored(x, y - 0.2, z)).isIn(FluidTags.WATER)) markDead();
            }
        }
    }

    @Override protected int getBrightness(float tickDelta) {
        return style == Style.GLINT ? 0xF000F0 : super.getBrightness(tickDelta);
    }

    @Override public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }
}
