package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.particle.ParticleTypes;
import io.github.lukvi.verdenworld.event.FlerinDecor;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.world.World;

/** Enfeite animado de rua (poste de lanternas ou varal). Fica parado onde foi colocado. */
public final class FlerinDecorEntity extends PathAwareEntity {
    public FlerinDecorEntity(EntityType<? extends FlerinDecorEntity> type, World world) {
        super(type, world);
    }

    /** Só a banca de comida solta vapor. */
    @Override
    public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld world) || getType() != FlerinDecor.FOOD_STALL || age % 8 != 0) return;
        // A panela fica à frente e à direita da cozinheira.
        double yaw = Math.toRadians(getBodyYaw());
        double x = getX() - Math.sin(yaw) * 0.2 - Math.cos(yaw) * 0.38;
        double z = getZ() + Math.cos(yaw) * 0.2 - Math.sin(yaw) * 0.38;
        world.spawnParticles(ParticleTypes.CLOUD, x, getY() + 1.15, z, 0, 0.0, 1.0, 0.0, 0.03);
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
