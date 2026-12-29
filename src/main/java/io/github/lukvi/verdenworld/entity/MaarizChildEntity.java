package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.world.World;

/** Criança de Maariz brincando: corre em tiros curtos, pula e olha quem chega. */
public final class MaarizChildEntity extends PathAwareEntity {
    private boolean wild;

    public MaarizChildEntity(EntityType<? extends MaarizChildEntity> type, World world) {
        super(type, world);
    }

    public void setWild() {
        wild = true;
        setPositionTarget(getBlockPos(), 8);
    }

    public boolean isWild() {
        return wild;
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(2, new WanderAroundGoal(this, 1.2, 30));
        goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
    }

    @Override
    public void tick() {
        super.tick();
        if (!getWorld().isClient && isOnGround() && !getNavigation().isIdle() && random.nextInt(25) == 0) jump();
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
