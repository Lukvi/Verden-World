package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

/** Aventureiro contratado pela caravana: acompanha o mercador e enfrenta o que ameaçar o grupo. */
public final class CaravanGuardEntity extends PathAwareEntity {
    public CaravanGuardEntity(EntityType<? extends CaravanGuardEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new MeleeAttackGoal(this, 1.1, true));
        goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        targetSelector.add(1, new RevengeGoal(this, PlayerEntity.class));
        targetSelector.add(2, new ActiveTargetGoal<>(this, HostileEntity.class, 10, true, false,
                target -> !(target instanceof CreeperEntity)));
    }

    @Override
    public void tickMovement() {
        tickHandSwing();
        super.tickMovement();
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient || age % 20 != 0) return;
        if (getHealth() < getMaxHealth()) heal(1.0F);
        if (getTarget() != null) return;
        CaravanMerchantEntity leader = getWorld().getEntitiesByClass(CaravanMerchantEntity.class,
                getBoundingBox().expand(32), merchant -> true).stream().findFirst().orElse(null);
        // Cada um guarda a uma distância, para não andarem um em cima do outro.
        if (leader != null && squaredDistanceTo(leader) > 9 + getId() % 2 * 12) {
            getNavigation().startMovingTo(leader, 0.9);
        }
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }
}
