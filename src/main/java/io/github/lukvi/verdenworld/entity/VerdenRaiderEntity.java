package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.MedievalContent;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/** Bandido, cavaleiro renegado e troll: a mesma mente, com corpo e armas conforme o tipo. */
public class VerdenRaiderEntity extends HostileEntity {
    public VerdenRaiderEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        experiencePoints = 8;
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        addAttackGoal();
        // Gente foge quando está perdendo; o troll e o cavaleiro lutam até o fim.
        goalSelector.add(1, new FleeEntityGoal<>(this, PlayerEntity.class, 12.0F, 1.1, 1.35,
                player -> isRoutedBandit()));
        goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 10.0F));
        goalSelector.add(7, new LookAroundGoal(this));
        targetSelector.add(1, new RevengeGoal(this));
        targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    private boolean isRoutedBandit() {
        return (getType() == MedievalContent.BANDIT || getType() == MedievalContent.BANDIT_ARCHER)
                && getHealth() < getMaxHealth() * 0.3F;
    }

    protected void addAttackGoal() {
        goalSelector.add(2, new MeleeAttackGoal(this, 1.15, false));
    }

    @Override
    public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty,
                                 SpawnReason reason, @Nullable EntityData data) {
        equip();
        return super.initialize(world, difficulty, reason, data);
    }

    protected void equip() {
        if (getType() == MedievalContent.BANDIT) {
            equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SWORD));
        } else if (getType() == MedievalContent.RENEGADE_KNIGHT) {
            equipStack(EquipmentSlot.MAINHAND, new ItemStack(MedievalContent.LONGSWORD));
            equipStack(EquipmentSlot.HEAD, new ItemStack(MedievalContent.KNIGHT_HELMET));
            equipStack(EquipmentSlot.CHEST, new ItemStack(MedievalContent.KNIGHT_CHESTPLATE));
        }
    }
}
