package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimAroundGoal;
import net.minecraft.entity.mob.WaterCreatureEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/**
 * Leviatã descrito em Prelúdio e Agouro como serpente marinha de escamas,
 * pescoço longo, olhos brilhantes, rugido e ondas fortes.
 *
 * A entidade é uma adaptação de gameplay; sua presença não é fixada em uma
 * localidade ou cena que os livros não confirmem.
 */
public final class VerdenLeviathanEntity extends WaterCreatureEntity {
    public VerdenLeviathanEntity(EntityType<? extends WaterCreatureEntity> type, World world) {
        super(type, world);
        experiencePoints = 35;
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
        if (!getWorld().isClient && isAlive() && getTarget() != null
                && squaredDistanceTo(getTarget()) < 16.0
                && age % 80 == 0) {
            playSound(SoundEvents.ENTITY_ELDER_GUARDIAN_AMBIENT, 1.4F, 0.65F);
        }
    }

    @Override
    public boolean canBreatheInWater() {
        return true;
    }
}
