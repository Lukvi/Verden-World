package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.FaunaContent;
import io.github.lukvi.verdenworld.core.FaunaBehaviorPolicy;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.NoPenaltyTargeting;
import net.minecraft.entity.ai.goal.AnimalMateGoal;
import net.minecraft.entity.ai.goal.EatGrassGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/** Cervo arisco: pasta, anda em grupo e, quando um se assusta, o rebanho inteiro foge. */
public final class VerdenDeerEntity extends AnimalEntity {
    private Vec3d threat;
    private int alarmTicks;

    public VerdenDeerEntity(EntityType<? extends AnimalEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new FleeAlarmGoal());
        goalSelector.add(2, new FleeEntityGoal<>(this, PlayerEntity.class,
                (float) FaunaBehaviorPolicy.DEER_ALERT_DISTANCE, 1.1, 1.6, this::isScaredOf));
        goalSelector.add(2, new FleeEntityGoal<>(this, WolfEntity.class, 14.0F, 1.2, 1.6));
        goalSelector.add(2, new FleeEntityGoal<>(this, HostileEntity.class, 10.0F, 1.1, 1.5));
        goalSelector.add(3, new AnimalMateGoal(this, 1.0));
        goalSelector.add(4, new TemptGoal(this, 1.0, this::isBreedingItem, true));
        goalSelector.add(5, new FollowParentGoal(this, 1.15));
        goalSelector.add(6, new EatGrassGoal(this));
        goalSelector.add(7, new WanderAroundFarGoal(this, 0.8));
        goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 16.0F));
        goalSelector.add(9, new LookAroundGoal(this));
    }

    private boolean isScaredOf(LivingEntity entity) {
        if (!(entity instanceof PlayerEntity player) || player.isCreative() || player.isSpectator()) return false;
        return FaunaBehaviorPolicy.deerShouldFlee(squaredDistanceTo(player), player.isSneaking(),
                isBreedingItem(player.getMainHandStack()) || isBreedingItem(player.getOffHandStack()));
    }

    /** Marca uma ameaça; usado por dano sofrido e pelo berrante de caça. */
    public void alarm(Vec3d source) {
        threat = source;
        alarmTicks = 100;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean hurt = super.damage(source, amount);
        Vec3d origin = source.getPosition();
        if (hurt && !getWorld().isClient && origin != null) {
            alarm(origin);
            getWorld().getEntitiesByClass(VerdenDeerEntity.class, getBoundingBox().expand(16.0, 6.0, 16.0),
                    other -> other != this).forEach(other -> other.alarm(origin));
        }
        return hurt;
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (alarmTicks > 0) alarmTicks--;
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack.isOf(Items.APPLE) || stack.isOf(Items.WHEAT);
    }

    @Override
    @Nullable
    public PassiveEntity createChild(ServerWorld world, PassiveEntity mate) {
        return FaunaContent.DEER.create(world);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_GOAT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_GOAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_GOAT_DEATH;
    }

    private final class FleeAlarmGoal extends Goal {
        private FleeAlarmGoal() {
            setControls(EnumSet.of(Control.MOVE));
        }

        @Override
        public boolean canStart() {
            return alarmTicks > 0 && threat != null;
        }

        @Override
        public boolean shouldContinue() {
            return alarmTicks > 0;
        }

        @Override
        public void tick() {
            if (!getNavigation().isIdle()) return;
            Vec3d away = NoPenaltyTargeting.findFrom(VerdenDeerEntity.this, 16, 7, threat);
            if (away != null) getNavigation().startMovingTo(away.x, away.y, away.z, 1.7);
        }

        @Override
        public void stop() {
            getNavigation().stop();
        }
    }
}
