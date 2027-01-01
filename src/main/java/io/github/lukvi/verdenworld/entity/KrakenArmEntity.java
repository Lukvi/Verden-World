package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/** Algo enorme mora no golfo: um tentáculo emerge, balança e volta para o fundo. Não ataca. */
public final class KrakenArmEntity extends PathAwareEntity {
    public static final int LIFE = 200;

    public KrakenArmEntity(EntityType<? extends KrakenArmEntity> type, World world) {
        super(type, world);
        setNoGravity(true);
        noClip = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld world)) return;
        if (age == 2) playSound(SoundEvents.ENTITY_ELDER_GUARDIAN_AMBIENT, 4.0F, 0.5F);
        if (age % 4 == 0 && (age < 50 || age > LIFE - 40)) {
            world.spawnParticles(ParticleTypes.SPLASH, getX(), getY() + 3, getZ(), 40, 1.2, 0.2, 1.2, 0.3);
            playSound(SoundEvents.ENTITY_GENERIC_SPLASH, 1.5F, 0.6F);
        }
        if (age > LIFE) discard();
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.isSourceCreativePlayer() && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }
}
