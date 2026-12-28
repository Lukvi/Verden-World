package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** Mercador da caravana: parte do acampamento, vai até a estrada, volta e descansa. */
public final class CaravanMerchantEntity extends PathAwareEntity {
    private static final int CYCLE = 6000;
    private static final int LEG = 1200;
    private BlockPos camp;

    public CaravanMerchantEntity(EntityType<? extends CaravanMerchantEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
    }

    /** Verdadeiro enquanto ainda falta caminho; os camelos usam isso para saber quando deitar. */
    public boolean isTravelling() {
        return !getNavigation().isIdle();
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;
        if (camp == null) camp = getBlockPos();
        if (age % 40 != 0) return;
        long phase = getWorld().getTime() % CYCLE;
        int x = camp.getX() + (phase < LEG ? 28 : 0);
        int z = camp.getZ();
        BlockPos target = phase < LEG
                ? new BlockPos(x, getWorld().getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z) : camp;
        if (getBlockPos().getSquaredDistance(target) > 6) {
            getNavigation().startMovingTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 0.75);
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (camp != null) nbt.putLong("Camp", camp.asLong());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Camp")) camp = BlockPos.fromLong(nbt.getLong("Camp"));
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
