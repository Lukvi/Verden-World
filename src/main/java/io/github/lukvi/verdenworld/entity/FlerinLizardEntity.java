package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

/** Lagarto das pedras: passa o tempo parado ao sol e dispara quando alguém chega perto. */
public final class FlerinLizardEntity extends PathAwareEntity {
    /** Os que o mod solta na praça não são salvos; os de ovo ou comando ficam no mundo. */
    private boolean wild;

    public FlerinLizardEntity(EntityType<? extends FlerinLizardEntity> type, World world) {
        super(type, world);
    }

    public void setWild() {
        wild = true;
    }

    public boolean isWild() {
        return wild;
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new FleeEntityGoal<>(this, PlayerEntity.class, 4.0F, 1.2, 1.7));
        goalSelector.add(2, new WanderAroundGoal(this, 0.8, 200));
    }

    @Override
    public boolean shouldSave() {
        return !wild;
    }
}
