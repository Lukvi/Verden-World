package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/** Pomba da praça: cisca no chão e, quando alguém chega perto, voa em círculo e volta ao mesmo lugar. */
public final class FlerinDoveEntity extends PathAwareEntity {
    private static final TrackedData<Boolean> FLYING =
            DataTracker.registerData(FlerinDoveEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final int FLIGHT = 180;
    private double homeX;
    private double homeY;
    private double homeZ;
    private int flight;
    private boolean hasHome;
    private boolean flock;

    public FlerinDoveEntity(EntityType<? extends FlerinDoveEntity> type, World world) {
        super(type, world);
        setNoGravity(true);
        noClip = true;
    }

    public void setHome(double x, double y, double z) {
        homeX = x;
        homeY = y;
        homeZ = z;
        hasHome = true;
        flock = true;
        refreshPositionAndAngles(x, y, z, random.nextFloat() * 360, 0);
    }

    /** Verdadeiro para o bando que o mod cria na praça; falso para as criadas com ovo ou comando. */
    public boolean isFlock() {
        return flock;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (!hasHome) return;
        nbt.putDouble("HomeX", homeX);
        nbt.putDouble("HomeY", homeY);
        nbt.putDouble("HomeZ", homeZ);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (!nbt.contains("HomeX")) return;
        homeX = nbt.getDouble("HomeX");
        homeY = nbt.getDouble("HomeY");
        homeZ = nbt.getDouble("HomeZ");
        hasHome = true;
    }

    public boolean isFlying() {
        return dataTracker.get(FLYING);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(FLYING, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;
        if (!hasHome) {
            homeX = getX();
            homeY = getY();
            homeZ = getZ();
            hasHome = true;
        }
        if (flight == 0) {
            if (age % 5 != 0 || getWorld().getClosestPlayer(this, 6.0) == null) return;
            flight = 1;
            dataTracker.set(FLYING, true);
            playSound(SoundEvents.ENTITY_PARROT_FLY, 0.5F, 1.4F);
            return;
        }
        double k = flight / (double) FLIGHT;
        double arc = Math.sin(Math.PI * k);
        // Uma volta inteira: o raio e a altura crescem e encolhem, terminando em casa.
        double angle = k * Math.PI * 2 + (getId() % 8) * 0.25;
        double x = homeX + Math.cos(angle) * arc * 9;
        double y = homeY + arc * (6 + getId() % 3);
        double z = homeZ + Math.sin(angle) * arc * 9;
        float yaw = (float) Math.toDegrees(Math.atan2(-(x - getX()), z - getZ()));
        setPosition(x, y, z);
        setYaw(yaw);
        setBodyYaw(yaw);
        setHeadYaw(yaw);
        if (++flight > FLIGHT) {
            flight = 0;
            dataTracker.set(FLYING, false);
            setPosition(homeX, homeY, homeZ);
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.isSourceCreativePlayer() && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    /** O bando não é salvo: reaparece quando um jogador volta à praça. */
    @Override
    public boolean shouldSave() {
        return !flock;
    }
}
