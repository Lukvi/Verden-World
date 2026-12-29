package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.event.AcademyService;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.GoToWalkTargetGoal;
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
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;

/** Aluno ou professor da Academia do Norte; a variante decide quem é. */
public final class VerdenScholarEntity extends PathAwareEntity {
    private static final TrackedData<Integer> VARIANT =
            DataTracker.registerData(VerdenScholarEntity.class, TrackedDataHandlerRegistry.INTEGER);

    public VerdenScholarEntity(EntityType<? extends VerdenScholarEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(VARIANT, 0);
    }

    public int variant() {
        return dataTracker.get(VARIANT);
    }

    public void setVariant(int variant) {
        dataTracker.set(VARIANT, Math.floorMod(variant, AcademyService.PEOPLE.size()));
        setCustomName(Text.translatable("entity.verden_world.scholar." + AcademyService.PEOPLE.get(variant()).id()));
    }

    public void stayNear(BlockPos home) {
        setPositionTarget(home, 7);
    }

    @Override
    public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason reason,
                                 EntityData data) {
        if (reason == SpawnReason.SPAWN_EGG) {
            addCommandTag("verden_egg");
            setVariant(random.nextInt(AcademyService.PEOPLE.size()));
        }
        return super.initialize(world, difficulty, reason, data);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(2, new GoToWalkTargetGoal(this, 0.6D));
        goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        goalSelector.add(4, new WanderAroundFarGoal(this, 0.5D));
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (player instanceof ServerPlayerEntity server) AcademyService.talk(server, this);
        return ActionResult.success(getWorld().isClient);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("scholar", variant());
        if (hasPositionTarget()) nbt.putLong("scholar_home", getPositionTarget().asLong());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        dataTracker.set(VARIANT, Math.floorMod(nbt.getInt("scholar"), AcademyService.PEOPLE.size()));
        if (nbt.contains("scholar_home")) stayNear(BlockPos.fromLong(nbt.getLong("scholar_home")));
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
