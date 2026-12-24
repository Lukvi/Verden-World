package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.core.LeviathanSurgePolicy;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.ai.control.AquaticMoveControl;
import net.minecraft.entity.ai.control.YawAdjustingLookControl;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.ai.pathing.SwimNavigation;
import net.minecraft.entity.mob.Monster;
import net.minecraft.util.math.Vec3d;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimAroundGoal;
import net.minecraft.entity.mob.WaterCreatureEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

/**
 * Leviatã descrito em Prelúdio e Agouro como serpente marinha de escamas,
 * pescoço longo, olhos brilhantes, rugido e ondas fortes.
 *
 * A entidade é uma adaptação de gameplay; sua presença não é fixada em uma
 * localidade ou cena que os livros não confirmem.
 */
public final class VerdenLeviathanEntity extends WaterCreatureEntity implements Monster {
    private int waveSurgeCooldown;
    public VerdenLeviathanEntity(EntityType<? extends WaterCreatureEntity> type, World world) {
        super(type, world);
        experiencePoints = 35;
        moveControl = new AquaticMoveControl(this, 85, 10, 0.1F, 0.5F, true);
        lookControl = new YawAdjustingLookControl(this, 10);
    }

    /** Sem navegação aquática a serpente não encontrava caminho dentro d'água. */
    @Override
    protected EntityNavigation createNavigation(World world) {
        return new SwimNavigation(this, world);
    }

    @Override
    public void travel(Vec3d movementInput) {
        if (canMoveVoluntarily() && isTouchingWater()) {
            updateVelocity(getMovementSpeed(), movementInput);
            move(MovementType.SELF, getVelocity());
            setVelocity(getVelocity().multiply(0.9));
        } else {
            super.travel(movementInput);
        }
    }

    @Override
    protected boolean isDisallowedInPeaceful() {
        return true;
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimAroundGoal(this, 1.0, 24));
        goalSelector.add(1, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 18.0F));
        targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (waveSurgeCooldown > 0) waveSurgeCooldown--;
        if (getWorld().isClient || !isAlive() || !(getTarget() instanceof PlayerEntity player)
                || !LeviathanSurgePolicy.canSurge(isTouchingWater(), true,
                        squaredDistanceTo(player), waveSurgeCooldown)) return;

        // Adaptação de gameplay da descrição literária de ondas fortes:
        // uma descarga de água afasta quem se aproxima, sem criar dano arbitrário.
        double dx = player.getX() - getX();
        double dz = player.getZ() - getZ();
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 0.001) {
            dx = 1.0;
            dz = 0.0;
            length = 1.0;
        }
        player.takeKnockback(LeviathanSurgePolicy.KNOCKBACK_STRENGTH, -dx / length, -dz / length);
        if (getWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(ParticleTypes.SPLASH, getX(), getY() + 0.5, getZ(),
                    42, 2.8, 0.45, 2.8, 0.12);
        }
        waveSurgeCooldown = LeviathanSurgePolicy.COOLDOWN_TICKS;
    }

}
