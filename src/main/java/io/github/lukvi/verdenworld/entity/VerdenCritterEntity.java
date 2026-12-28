package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.LifeContent;
import io.github.lukvi.verdenworld.core.WildLife;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** Passarinho, gaivota ou borboleta. Vive só perto de jogadores e não é salvo no mundo. */
public final class VerdenCritterEntity extends AmbientEntity {
    private static final TrackedData<Integer> VARIANT =
            DataTracker.registerData(VerdenCritterEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> PERCHED =
            DataTracker.registerData(VerdenCritterEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private BlockPos home;
    private Vec3d goal;
    private int perchTicks;
    private int goalTicks;
    /** Criado por ovo ou comando: fica no mundo e é salvo. */
    private boolean kept;

    public VerdenCritterEntity(EntityType<? extends VerdenCritterEntity> type, World world) {
        super(type, world);
        setNoGravity(true);
    }

    public WildLife.Variant variant() {
        return WildLife.Variant.byIndex(dataTracker.get(VARIANT));
    }

    public boolean perched() {
        return dataTracker.get(PERCHED);
    }

    public void setUp(WildLife.Variant variant, BlockPos home) {
        dataTracker.set(VARIANT, variant.ordinal());
        this.home = home;
    }

    @Override protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(VARIANT, 0);
        builder.add(PERCHED, false);
    }

    @Override protected void mobTick() {
        super.mobTick();
        if (home == null) home = getBlockPos();
        if (!kept && age % 40 == 0 && getWorld().getClosestPlayer(this, 72) == null) {
            discard();
            return;
        }
        WildLife.Kind kind = variant().kind;
        PlayerEntity near = getWorld().getClosestPlayer(this, kind == WildLife.Kind.BUTTERFLY ? 1.5 : 5);
        boolean scared = near != null && !near.isSpectator() && !near.isSneaking();
        if (perched()) {
            setVelocity(Vec3d.ZERO);
            // Assusta-se, cansa de esperar ou perde o apoio: volta a voar.
            if (scared || --perchTicks <= 0 || getWorld().getBlockState(getBlockPos().down()).isAir()) {
                dataTracker.set(PERCHED, false);
                goal = null;
                if (scared && kind == WildLife.Kind.SONGBIRD) playSound(SoundEvents.ENTITY_PARROT_FLY, 0.3F, 1.6F);
            }
            return;
        }
        if (goal == null || --goalTicks <= 0 || goal.squaredDistanceTo(getPos()) < 1.0) pickGoal(kind);
        Vec3d target = goal;
        if (scared) target = getPos().add(getPos().subtract(near.getPos()).normalize().multiply(8)).add(0, 4, 0);
        double speed = switch (kind) {
            case SONGBIRD -> scared ? 0.42 : 0.22;
            case GULL -> 0.26;
            case BUTTERFLY -> 0.07;
        };
        Vec3d wanted = target.subtract(getPos()).normalize().multiply(speed);
        if (kind == WildLife.Kind.BUTTERFLY) {
            wanted = wanted.add((random.nextDouble() - 0.5) * 0.08, Math.sin(age * 0.5) * 0.05,
                    (random.nextDouble() - 0.5) * 0.08);
        }
        Vec3d velocity = getVelocity().lerp(wanted, 0.18);
        setVelocity(velocity);
        if (velocity.horizontalLengthSquared() > 1.0E-4) {
            float yaw = (float) (MathHelper.atan2(velocity.z, velocity.x) * MathHelper.DEGREES_PER_RADIAN) - 90F;
            setYaw(getYaw() + MathHelper.wrapDegrees(yaw - getYaw()));
            bodyYaw = headYaw = getYaw();
        }
        // Pousa quando já desceu até perto do chão ou das folhas.
        if (!scared && kind != WildLife.Kind.GULL && velocity.y <= 0 && age > 60
                && random.nextInt(kind == WildLife.Kind.BUTTERFLY ? 90 : 25) == 0
                && !getWorld().getBlockState(getBlockPos().down()).isAir()
                && getWorld().getFluidState(getBlockPos().down()).isEmpty()) {
            dataTracker.set(PERCHED, true);
            perchTicks = 50 + random.nextInt(120);
            setVelocity(Vec3d.ZERO);
        }
    }

    private void pickGoal(WildLife.Kind kind) {
        goalTicks = 40 + random.nextInt(60);
        if (kind == WildLife.Kind.GULL) {
            // Círculos largos sobre o ponto onde surgiu.
            double angle = age * 0.035 + getId();
            goal = new Vec3d(home.getX() + Math.cos(angle) * 12, home.getY() + 11 + Math.sin(angle * 0.5) * 3,
                    home.getZ() + Math.sin(angle) * 12);
            goalTicks = 10;
            return;
        }
        int range = kind == WildLife.Kind.BUTTERFLY ? 5 : 12;
        int x = home.getX() + random.nextInt(range * 2 + 1) - range;
        int z = home.getZ() + random.nextInt(range * 2 + 1) - range;
        int ground = getWorld().getTopY(Heightmap.Type.MOTION_BLOCKING, x, z);
        // Um alvo rente ao chão de vez em quando leva ao pouso.
        double lift = kind == WildLife.Kind.BUTTERFLY ? 0.2 + random.nextDouble() * 1.6
                : random.nextInt(3) == 0 ? 0.0 : 3 + random.nextDouble() * 6;
        goal = new Vec3d(x + 0.5, ground + lift, z + 0.5);
    }

    @Override protected SoundEvent getAmbientSound() {
        // Só os passarinhos cantam.
        return variant().kind == WildLife.Kind.SONGBIRD && random.nextInt(3) == 0
                ? SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME : null;
    }

    @Override protected float getSoundVolume() { return 0.25F; }

    @Override public float getSoundPitch() { return 1.7F + random.nextFloat() * 0.3F; }

    @Override public boolean shouldSave() { return kept; }

    @Override public boolean cannotDespawn() { return kept || super.cannotDespawn(); }

    @Override public ItemStack getPickBlockStack() {
        return new ItemStack(LifeContent.egg(variant()));
    }

    @Override public boolean isPushable() { return false; }

    @Override protected void pushAway(Entity entity) { }

    @Override protected void tickCramming() { }

    @Override public boolean handleFallDamage(float distance, float multiplier, DamageSource source) { return false; }

    @Override public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("variante", dataTracker.get(VARIANT));
        nbt.putBoolean("fixo", kept);
        if (home != null) nbt.putLong("casa", home.asLong());
    }

    /** Também usado pelos ovos e por /summon verden_world:bichinho ~ ~2 ~ {variante:3,fixo:1b}. */
    @Override public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("variante")) dataTracker.set(VARIANT, nbt.getInt("variante"));
        kept = nbt.getBoolean("fixo");
        if (nbt.contains("casa")) home = BlockPos.fromLong(nbt.getLong("casa"));
    }
}
