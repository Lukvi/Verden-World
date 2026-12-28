package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.particle.ParticleTypes;
import io.github.lukvi.verdenworld.event.FlerinDecor;
import io.github.lukvi.verdenworld.event.VerooghLife;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.world.World;

/** Enfeite animado de rua (poste de lanternas ou varal). Fica parado onde foi colocado. */
public final class FlerinDecorEntity extends PathAwareEntity {
    public FlerinDecorEntity(EntityType<? extends FlerinDecorEntity> type, World world) {
        super(type, world);
    }

    /** Vapor da panela, fumaça da fogueira e respiração no frio. */
    @Override
    public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld world)) return;
        if (getType() == VerooghLife.BONFIRE) {
            if (age % 12 == 0) world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + 0.7, getZ(), 0, 0.0, 1.0, 0.0, 0.04);
            return;
        }
        if (getType() == VerooghLife.SOLDIER || getType() == VerooghLife.SOLDIER_WOMAN) {
            // Vapor da respiração no ar frio.
            if ((age + getId() * 13) % 50 == 0) world.spawnParticles(ParticleTypes.CLOUD, getX(), getEyeY() - 0.1, getZ(), 1, 0.05, 0.02, 0.05, 0.005);
            return;
        }
        if (getType() != FlerinDecor.FOOD_STALL || age % 8 != 0) return;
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
