package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

/**
 * Licantropo baseado nas descrições de Prelúdio e Agouro.
 * O modelo de lobo é provisório; a transformação de aldeões após a mordida
 * representa a propagação imediata descrita no livro.
 */
public final class VerdenLycanthropeEntity extends WolfEntity {
    public VerdenLycanthropeEntity(EntityType<? extends WolfEntity> type, World world) {
        super(type, world);
        setAttacking(true);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        targetSelector.add(2, new ActiveTargetGoal<>(this, VillagerEntity.class, true));
    }

    @Override
    public boolean tryAttack(Entity target) {
        boolean hit = super.tryAttack(target);
        if (!hit || getWorld().isClient || !(getWorld() instanceof ServerWorld serverWorld)) {
            return hit;
        }
        if (!(target instanceof VillagerEntity villager) || !villager.isAlive()) {
            return hit;
        }
        // NPCs nomeados de Verden não são substituídos por uma mecânica genérica.
        if (villager instanceof VerdenResidentEntity resident
                && !ResidentProfile.LOCAL.id().equals(resident.getProfileId())) {
            return hit;
        }

        VerdenLycanthropeEntity converted = VerdenWorldMod.LYCANTHROPE.create(serverWorld);
        if (converted == null) return hit;
        converted.refreshPositionAndAngles(villager.getX(), villager.getY(), villager.getZ(),
                villager.getYaw(), villager.getPitch());
        converted.setAttacking(true);
        if (serverWorld.spawnEntity(converted)) {
            villager.remove(Entity.RemovalReason.DISCARDED);
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (!getWorld().isClient && isAlive() && getHealth() < getMaxHealth() && age % 100 == 0) {
            heal(1.0F);
        }
    }
}
