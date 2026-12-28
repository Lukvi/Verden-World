package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.EnumSet;

/** Camelo de caravana: anda devagar perto de onde chegou e, de tempos em tempos, deita para descansar. */
public final class CaravanCamelEntity extends PathAwareEntity {
    private static final TrackedData<Boolean> RESTING =
            DataTracker.registerData(CaravanCamelEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final int CYCLE = 1600;
    private static final int REST = 500;
    private BlockPos home;

    public CaravanCamelEntity(EntityType<? extends CaravanCamelEntity> type, World world) {
        super(type, world);
    }

    public boolean isResting() {
        return dataTracker.get(RESTING);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(RESTING, false);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new Goal() {
            {
                setControls(EnumSet.of(Control.MOVE, Control.JUMP));
            }

            @Override
            public boolean canStart() {
                return isResting();
            }

            @Override
            public void start() {
                getNavigation().stop();
            }
        });
        goalSelector.add(2, new WanderAroundFarGoal(this, 0.7));
        goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;
        if (home == null) home = getBlockPos();
        if (!hasPositionTarget()) setPositionTarget(home, 10);
        CaravanMerchantEntity leader = getWorld().getEntitiesByClass(CaravanMerchantEntity.class,
                getBoundingBox().expand(32), merchant -> true).stream().findFirst().orElse(null);
        boolean rest;
        if (leader == null) {
            rest = (age + getId() * 137) % CYCLE < REST;
        } else {
            // Com o mercador por perto, segue atrás dele e só deita quando a caravana para.
            boolean far = squaredDistanceTo(leader) > 16 + getId() % 3 * 6;
            rest = !leader.isTravelling() && !far;
            setPositionTarget(leader.getBlockPos(), 10);
            if (far && age % 20 == 0) getNavigation().startMovingTo(leader, 0.95);
        }
        if (rest != isResting()) dataTracker.set(RESTING, rest);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (home != null) nbt.putLong("Home", home.asLong());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Home")) home = BlockPos.fromLong(nbt.getLong("Home"));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_CAMEL_AMBIENT;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.isSourceCreativePlayer() && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }
}
