package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/** Acampamento da caravana: tenda, mercadorias e fogueira. */
public final class CaravanCampEntity extends PathAwareEntity {
    public CaravanCampEntity(EntityType<? extends CaravanCampEntity> type, World world) {
        super(type, world);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld world) || age % 12 != 0) return;
        double yaw = Math.toRadians(getBodyYaw());
        double x = getX() - Math.sin(yaw) * 1.2;
        double z = getZ() + Math.cos(yaw) * 1.2;
        world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, getY() + 0.5, z, 0, 0.0, 1.0, 0.0, 0.04);
        if (age % 60 == 0) world.playSound(null, getBlockPos(), SoundEvents.BLOCK_CAMPFIRE_CRACKLE,
                SoundCategory.BLOCKS, 0.7F, 1.0F);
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
    public boolean cannotDespawn() {
        return true;
    }
}
