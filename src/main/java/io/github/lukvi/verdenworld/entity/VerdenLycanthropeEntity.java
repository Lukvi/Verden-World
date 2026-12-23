package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Licantropo de Verden. A silhueta e o comportamento são uma primeira
 * adaptação jogável; o modelo/texture próprios serão substituídos por arte
 * específica. Não é um lobo vanilla renomeado.
 */
public final class VerdenLycanthropeEntity extends HostileEntity {
    private static final long POUNCE_COOLDOWN_TICKS = 60L;
    private long nextPounceAt;

    public VerdenLycanthropeEntity(EntityType<? extends VerdenLycanthropeEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 12;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 44.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.34)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 8.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.55);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.28, true));
        this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 12.0F));
        this.goalSelector.add(3, new LookAroundGoal(this));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient || !isAlive()) return;

        // A criatura não abandona a caça por estar em chamas.
        if (isOnFire() && getTarget() != null) setSprinting(true);

        PlayerEntity target = getTarget() instanceof PlayerEntity player ? player : null;
        if (target == null || !target.isAlive() || !isOnGround()) return;

        double distanceSquared = squaredDistanceTo(target);
        long now = getWorld().getTime();
        if (distanceSquared < 9.0 || distanceSquared > 36.0 || now < nextPounceAt) return;

        Vec3d direction = target.getPos().subtract(getPos());
        Vec3d horizontal = new Vec3d(direction.x, 0.0, direction.z);
        if (horizontal.lengthSquared() < 1.0E-5) return;

        horizontal = horizontal.normalize();
        setVelocity(horizontal.x * 0.92, 0.43, horizontal.z * 0.92);
        setSprinting(true);
        nextPounceAt = now + POUNCE_COOLDOWN_TICKS;
    }

    @Override
    protected boolean shouldDropXp() {
        return true;
    }
}
