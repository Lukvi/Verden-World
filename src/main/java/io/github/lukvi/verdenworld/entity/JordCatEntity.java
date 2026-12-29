package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.event.JordLife;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/** Gato preto de Jord: dorme enroscado de dia e ronda as ruas à noite. */
public final class JordCatEntity extends PathAwareEntity {
    private boolean wild;

    public JordCatEntity(EntityType<? extends JordCatEntity> type, World world) {
        super(type, world);
    }

    public void setWild() {
        wild = true;
        setPositionTarget(getBlockPos(), 10);
    }

    public boolean isWild() {
        return wild;
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(2, new WanderAroundFarGoal(this, 0.8) {
            @Override
            public boolean canStart() {
                return JordLife.isNight(getWorld()) && super.canStart();
            }
        });
        goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F) {
            @Override
            public boolean canStart() {
                return JordLife.isNight(getWorld()) && super.canStart();
            }
        });
    }

    @Override
    public void tick() {
        super.tick();
        if (!getWorld().isClient && age % 40 == 0 && !JordLife.isNight(getWorld())) getNavigation().stop();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return JordLife.isNight(getWorld()) ? SoundEvents.ENTITY_CAT_AMBIENT : SoundEvents.ENTITY_CAT_PURR;
    }

    @Override
    public boolean shouldSave() {
        return !wild;
    }
}
