package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/** Um eco de Oon: pedaço de metal que Maroon manda atrás de quem sabe demais. Derrete depois de um tempo. */
public final class OonEchoEntity extends PathAwareEntity {
    public OonEchoEntity(EntityType<? extends OonEchoEntity> type, World world) {
        super(type, world);
        experiencePoints = 12;
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new MeleeAttackGoal(this, 1.1, true));
        targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tickMovement() {
        tickHandSwing();
        super.tickMovement();
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean weak = source.isIn(DamageTypeTags.IS_FIRE) || source.isIn(DamageTypeTags.IS_EXPLOSION);
        return super.damage(source, weak ? amount * 3 : amount);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld world)) return;
        if (age == 1) playSound(SoundEvents.BLOCK_ANVIL_PLACE, 1.0F, 1.6F);
        if (age < 30) world.spawnParticles(ParticleTypes.SQUID_INK, getX(), getY() + 0.2, getZ(), 4, 0.3, 0.1, 0.3, 0.02);
        if (age > 1800) discard();
    }

    @Override
    public boolean shouldSave() {
        return false;
    }
}
