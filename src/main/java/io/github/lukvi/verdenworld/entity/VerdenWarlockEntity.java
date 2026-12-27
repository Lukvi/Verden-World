package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.event.MagicVfx;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.EnumSet;

/**
 * Feiticeiro renegado: luta de longe e todo feitiço avisa antes de sair.
 * Números de dano e recarga são gameplay.
 */
public class VerdenWarlockEntity extends VerdenRaiderEntity {
    private int castCooldown = 40;
    private int heals = 2;

    public VerdenWarlockEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        experiencePoints = 14;
    }

    /** Em vez de correr para bater, mantém distância. */
    @Override
    protected void addAttackGoal() {
        goalSelector.add(2, new KeepDistanceGoal());
    }

    @Override
    protected void equip() {
        equipStack(EquipmentSlot.MAINHAND, new ItemStack(VerdenWorldMod.RUNE_STAFF));
        setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (!(getWorld() instanceof ServerWorld world)) return;
        if (age % 6 == 0) MagicVfx.aura(world, this, "shadow");
        if (castCooldown > 0) {
            castCooldown--;
            return;
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || !canSee(target) || squaredDistanceTo(target) > 324.0D) return;
        castCooldown = 60 + random.nextInt(30);
        if (heals > 0 && getHealth() < getMaxHealth() * 0.45F) {
            heals--;
            swingHand(Hand.MAIN_HAND);
            heal(12.0F);
            MagicVfx.dome(this, "nature", 30);
        } else if (squaredDistanceTo(target) < 16.0D) {
            nova(world);
        } else {
            switch (random.nextInt(3)) {
                case 0 -> bolt(world, target);
                case 1 -> rain(world, target);
                default -> roots(world, target);
            }
        }
    }

    private void bolt(ServerWorld world, LivingEntity target) {
        MagicVfx.cast(this, "shadow");
        MagicVfx.during(16, age -> {
            if (age != 15 || !isAlive() || !target.isAlive() || !canSee(target)) return;
            MagicVfx.travel(world, getEyePos(), target.getPos().add(0.0D, target.getHeight() * 0.55D, 0.0D), "shadow", () -> {
                if (target.damage(getDamageSources().mobAttack(this), 5.0F))
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 60));
            });
        });
    }

    /** O círculo marca o chão: quem sair dele a tempo não leva nada. */
    private void rain(ServerWorld world, LivingEntity target) {
        Vec3d spot = target.getPos();
        MagicVfx.cast(this, "fire");
        MagicVfx.during(31, age -> {
            if (age % 6 == 0) MagicVfx.shockwave(world, spot, "fire", 2.5D);
            if (age != 30 || !isAlive()) return;
            MagicVfx.rain(world, spot, "fire", 2.5D, 20);
            for (LivingEntity victim : victims(world, spot, 2.5D)) {
                if (victim.damage(getDamageSources().mobAttack(this), 8.0F)) victim.setOnFireFor(3);
            }
        });
    }

    private void roots(ServerWorld world, LivingEntity target) {
        MagicVfx.cast(this, "nature");
        MagicVfx.during(21, age -> {
            if (age != 20 || !isAlive() || !target.isAlive() || !canSee(target)) return;
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 3));
            MagicVfx.burst(world, target.getPos().add(0.0D, 0.2D, 0.0D), "nature", 30, 0.5D);
        });
    }

    private void nova(ServerWorld world) {
        swingHand(Hand.MAIN_HAND);
        MagicVfx.shockwave(world, getPos(), "frost", 4.0D);
        for (LivingEntity victim : victims(world, getPos(), 4.0D)) {
            if (!victim.damage(getDamageSources().mobAttack(this), 4.0F)) continue;
            victim.takeKnockback(1.4D, getX() - victim.getX(), getZ() - victim.getZ());
            victim.velocityModified = true;
        }
    }

    private java.util.List<LivingEntity> victims(ServerWorld world, Vec3d at, double radius) {
        return world.getEntitiesByClass(LivingEntity.class,
                net.minecraft.util.math.Box.of(at, radius * 2, radius * 2, radius * 2),
                other -> other != this && other.isAlive() && !(other instanceof HostileEntity)
                        && other.getPos().distanceTo(at) <= radius + 0.5D);
    }

    private final class KeepDistanceGoal extends Goal {
        private KeepDistanceGoal() {
            setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            return getTarget() != null && getTarget().isAlive();
        }

        @Override
        public void tick() {
            LivingEntity target = getTarget();
            if (target == null) return;
            getLookControl().lookAt(target, 30.0F, 30.0F);
            double distance = squaredDistanceTo(target);
            if (distance > 144.0D || !canSee(target)) {
                getNavigation().startMovingTo(target, 1.0D);
            } else if (distance < 49.0D) {
                Vec3d away = getPos().subtract(target.getPos()).normalize().multiply(6.0D).add(getPos());
                getNavigation().startMovingTo(away.x, away.y, away.z, 1.2D);
            } else {
                getNavigation().stop();
            }
        }
    }
}
