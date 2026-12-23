package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

/**
 * Licantropo baseado nas descrições de Prelúdio e Agouro.
 * A silhueta usa provisoriamente o modelo de lobo do Minecraft; atributos,
 * agressividade e regeneração são adaptações de gameplay.
 */
public final class VerdenLycanthropeEntity extends WolfEntity {
    public VerdenLycanthropeEntity(EntityType<? extends WolfEntity> type, World world) {
        super(type, world);
        setAngry(true);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        // A regeneração é deliberadamente gradual para não tornar o encontro invencível.
        if (!getWorld().isClient && isAlive() && getHealth() < getMaxHealth() && age % 100 == 0) {
            heal(1.0F);
        }
    }
}
