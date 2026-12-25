package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.BowAttackGoal;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/** Arqueiro de emboscada. */
public final class VerdenArcherEntity extends VerdenRaiderEntity implements RangedAttackMob {
    public VerdenArcherEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void addAttackGoal() {
        goalSelector.add(2, new BowAttackGoal<>(this, 1.0, 35, 15.0F));
    }

    @Override
    protected void equip() {
        equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
    }

    @Override
    public void shootAt(LivingEntity target, float pullProgress) {
        ItemStack bow = getStackInHand(ProjectileUtil.getHandPossiblyHolding(this, Items.BOW));
        ItemStack arrow = getProjectileType(bow);
        if (arrow.isEmpty()) arrow = new ItemStack(Items.ARROW);
        PersistentProjectileEntity shot = ProjectileUtil.createArrowProjectile(this, arrow, pullProgress, bow);
        double dx = target.getX() - getX();
        double dy = target.getBodyY(0.333) - shot.getY();
        double dz = target.getZ() - getZ();
        shot.setVelocity(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.2, dz, 1.6F, 10.0F);
        playSound(SoundEvents.ENTITY_SKELETON_SHOOT, 1.0F, 1.0F);
        getWorld().spawnEntity(shot);
    }
}
