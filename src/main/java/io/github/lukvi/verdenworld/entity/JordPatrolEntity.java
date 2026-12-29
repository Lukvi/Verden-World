package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.world.World;

/** Patrulha Real de Jord: faz a ronda de lanterna na mão. A que o mod solta só existe à noite. */
public final class JordPatrolEntity extends PathAwareEntity {
    private boolean wild;

    public JordPatrolEntity(EntityType<? extends JordPatrolEntity> type, World world) {
        super(type, world);
    }

    public void setWild() {
        wild = true;
        setPositionTarget(getBlockPos(), 14);
    }

    public boolean isWild() {
        return wild;
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(2, new WanderAroundFarGoal(this, 0.6));
        goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 7.0F));
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.isSourceCreativePlayer() && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean shouldSave() {
        return !wild;
    }
}
