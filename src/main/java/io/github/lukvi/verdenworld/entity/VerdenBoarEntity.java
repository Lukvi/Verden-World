package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.FaunaContent;
import io.github.lukvi.verdenworld.core.FaunaBehaviorPolicy;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.AnimalMateGoal;
import net.minecraft.entity.ai.goal.EatGrassGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/** Javali territorial: ignora quem passa longe, investe contra quem chega perto e defende o bando. */
public final class VerdenBoarEntity extends AnimalEntity {
    public VerdenBoarEntity(EntityType<? extends AnimalEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new MeleeAttackGoal(this, 1.35, false));
        goalSelector.add(2, new AnimalMateGoal(this, 1.0));
        goalSelector.add(3, new TemptGoal(this, 1.1, this::isBreedingItem, false));
        goalSelector.add(4, new FollowParentGoal(this, 1.15));
        goalSelector.add(5, new EatGrassGoal(this));
        goalSelector.add(6, new WanderAroundFarGoal(this, 0.8));
        goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        goalSelector.add(8, new LookAroundGoal(this));
        targetSelector.add(1, new RevengeGoal(this).setGroupRevenge());
        targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, 10, true, false,
                this::isIntruder));
    }

    private boolean isIntruder(LivingEntity entity) {
        return !isBaby() && entity instanceof PlayerEntity player
                && FaunaBehaviorPolicy.boarShouldCharge(squaredDistanceTo(player), player.isSneaking(),
                isBreedingItem(player.getMainHandStack()) || isBreedingItem(player.getOffHandStack()));
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        LivingEntity target = getTarget();
        if (!getWorld().isClient && target != null
                && FaunaBehaviorPolicy.boarShouldGiveUp(squaredDistanceTo(target))) {
            setTarget(null);
            setAttacker(null);
        }
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack.isOf(Items.CARROT) || stack.isOf(Items.POTATO) || stack.isOf(Items.BEETROOT);
    }

    @Override
    @Nullable
    public PassiveEntity createChild(ServerWorld world, PassiveEntity mate) {
        return FaunaContent.BOAR.create(world);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_PIG_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_PIG_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_PIG_DEATH;
    }

    @Override
    public float getSoundPitch() {
        return super.getSoundPitch() * 0.7F;
    }
}
