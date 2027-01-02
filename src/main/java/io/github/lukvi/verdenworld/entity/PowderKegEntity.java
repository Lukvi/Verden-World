package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/** Barril de pólvora da arena: um golpe acende o pavio; a explosão não quebra blocos. */
public final class PowderKegEntity extends PathAwareEntity {
    private int fuse;

    public PowderKegEntity(EntityType<? extends PowderKegEntity> type, World world) {
        super(type, world);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (getWorld().isClient) return false;
        if (source.isSourceCreativePlayer()) {
            discard();
            return true;
        }
        if (fuse == 0) {
            fuse = 30;
            playSound(SoundEvents.ENTITY_TNT_PRIMED, 1.5F, 1.0F);
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (fuse == 0 || !(getWorld() instanceof ServerWorld world)) return;
        world.spawnParticles(ParticleTypes.SMOKE, getX(), getY() + 1.1, getZ(), 3, 0.1, 0.1, 0.1, 0.01);
        if (--fuse > 0) return;
        discard();
        world.createExplosion(this, getX(), getY() + 0.5, getZ(), 3.5F, World.ExplosionSourceType.NONE);
    }

    @Override
    public boolean shouldSave() {
        return false;
    }
}
