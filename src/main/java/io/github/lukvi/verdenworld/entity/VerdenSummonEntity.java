package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.event.MagicVfx;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/** Criatura invocada por magia: serve quem a chamou e se desfaz quando o tempo acaba. */
public final class VerdenSummonEntity extends VerdenMercenaryEntity {
    private long expiresAt;
    private String school = "arcane";

    public VerdenSummonEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
    }

    public void summonedBy(PlayerEntity owner, int ticks, String school) {
        this.school = school;
        this.expiresAt = getWorld().getTime() + ticks;
        bind(owner.getUuid(), expiresAt);
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        return ActionResult.PASS;
    }

    @Override
    protected void mobTick() {
        if (getWorld().getTime() >= expiresAt) {
            if (getWorld() instanceof ServerWorld world) MagicVfx.burst(world, getPos().add(0, 1, 0), school, 30, 0.6);
            discard();
            return;
        }
        if (age % 10 == 0 && getWorld() instanceof ServerWorld world)
            MagicVfx.aura(world, this, school);
        // Ilusões chamam a atenção dos monstros em volta.
        if (getType() == io.github.lukvi.verdenworld.MedievalContent.SUMMON_ILLUSION && age % 20 == 0) {
            Box area = getBoundingBox().expand(16.0);
            for (var mob : getWorld().getEntitiesByClass(net.minecraft.entity.mob.HostileEntity.class, area,
                    hostile -> hostile.getTarget() instanceof PlayerEntity)) mob.setTarget(this);
        }
        if (age % 100 == 50 && getWorld() instanceof ServerWorld world) special(world);
        super.mobTick();
    }

    /** Golems e o troll esmagam o chão; espectros, demônios e succubus disparam magia. */
    private void special(ServerWorld world) {
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || !canSee(target)) return;
        var type = getType();
        if (type == io.github.lukvi.verdenworld.MedievalContent.SUMMON_GOLEM
                || type == io.github.lukvi.verdenworld.MedievalContent.SUMMON_MAGMA
                || type == io.github.lukvi.verdenworld.MedievalContent.SUMMON_ICEGOLEM
                || type == io.github.lukvi.verdenworld.MedievalContent.SUMMON_TITAN
                || type == io.github.lukvi.verdenworld.MedievalContent.SUMMON_TROLL) {
            if (squaredDistanceTo(target) > 16.0) return;
            swingHand(Hand.MAIN_HAND);
            MagicVfx.shockwave(world, getPos(), school, 4.0);
            for (var victim : world.getEntitiesByClass(net.minecraft.entity.mob.HostileEntity.class,
                    getBoundingBox().expand(3.0), LivingEntity::isAlive)) {
                if (!victim.damage(getDamageSources().mobAttack(this), 6.0F)) continue;
                victim.takeKnockback(1.0, getX() - victim.getX(), getZ() - victim.getZ());
                if (school.equals("fire")) victim.setOnFireFor(3);
                if (school.equals("frost"))
                    victim.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 2));
            }
        } else if (type == io.github.lukvi.verdenworld.MedievalContent.SUMMON_SPECTRE
                || type == io.github.lukvi.verdenworld.MedievalContent.SUMMON_DEMON
                || type == io.github.lukvi.verdenworld.MedievalContent.SUMMON_SUCCUBUS) {
            MagicVfx.cast(this, school);
            MagicVfx.travel(world, getEyePos(), target.getPos().add(0, target.getHeight() * 0.55, 0), school,
                    () -> target.damage(getDamageSources().mobAttack(this), 5.0F));
        }
    }

    @Override
    public boolean tryAttack(Entity target) {
        if (getType() == io.github.lukvi.verdenworld.MedievalContent.SUMMON_ILLUSION) return false;
        boolean hit = super.tryAttack(target);
        if (hit && target instanceof LivingEntity living && getWorld() instanceof ServerWorld world) {
            switch (school) {
                case "fire" -> living.setOnFireFor(3);
                case "frost" -> living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1));
                case "blood", "shadow" -> heal(1.0F);
                default -> { }
            }
            MagicVfx.burst(world, living.getPos().add(0, living.getHeight() * 0.6, 0), school, 8, 0.3);
        }
        return hit;
    }

    @Override
    protected void dropLoot(net.minecraft.entity.damage.DamageSource source, boolean causedByPlayer) { }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putLong("verden_expires", expiresAt);
        nbt.putString("verden_school", school);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        expiresAt = nbt.getLong("verden_expires");
        school = nbt.getString("verden_school");
    }
}
