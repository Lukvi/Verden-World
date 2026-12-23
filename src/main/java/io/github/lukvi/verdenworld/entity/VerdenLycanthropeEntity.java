package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

/**
 * Licantropo inspirado nas descrições de Prelúdio e Agouro.
 * WolfEntity é usado somente como base técnica de navegação e seleção de alvos;
 * a aparência final é fornecida pelo modelo e textura próprios do mod.
 * A infecção é tratada por LycanthropyService: ferimentos transmitem a condição
 * e a transformação aguarda a lua cheia.
 */
public final class VerdenLycanthropeEntity extends WolfEntity {
    public VerdenLycanthropeEntity(EntityType<? extends WolfEntity> type, World world) {
        super(type, world);
        setAttacking(true);
    }

    /** Hitbox acompanha o porte humanoide do modelo; dimensão é adaptação de gameplay. */
    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        return EntityDimensions.fixed(1.15F, 2.25F);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        targetSelector.add(2, new ActiveTargetGoal<>(this, VillagerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (!getWorld().isClient && isAlive() && getHealth() < getMaxHealth()) {
            boolean night = getWorld().isNight();
            int interval = night ? 40 : 100;
            if (age % interval == 0) heal(night ? 2.0F : 1.0F);
        }
    }
}
