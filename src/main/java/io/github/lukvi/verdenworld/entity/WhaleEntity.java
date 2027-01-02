package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.core.VerdenTerrain;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Nada em linha reta, sobe para respirar (jato d'água) e às vezes salta inteira para fora.
 * Não se fere, não empurra nada e não fica guardada no mundo: mergulha e some.
 */
public final class WhaleEntity extends MobEntity {
    private static final int LIFE = 2400, LEAP = 60;
    /** Altura dos pés ao nadar fundo e ao respirar (a água vai até SEA). */
    private static final double DEEP = VerdenTerrain.SEA - 8, BREATHING = VerdenTerrain.SEA - 1.6;

    private static final TrackedData<Boolean> CALF =
            DataTracker.registerData(WhaleEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private int time;

    public WhaleEntity(EntityType<? extends MobEntity> type, World world) {
        super(type, world);
        noClip = true;
        setNoGravity(true);
    }

    /** O filhote salta um pouco depois da mãe. */
    public void start(float yaw, boolean calf) {
        dataTracker.set(CALF, calf);
        this.time = calf ? -25 : 0;
        setYaw(yaw);
        setBodyYaw(yaw);
        setHeadYaw(yaw);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(CALF, false);
    }

    public boolean calf() {
        return dataTracker.get(CALF);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld world)) return;
        time++;
        double yaw = Math.toRadians(getYaw());
        double speed = 0.16;
        int beat = Math.floorMod(time, 400);
        double y;
        float pitch;
        if (time > LIFE) {
            y = getY() - 0.12;
            pitch = 25;
            if (y < DEEP - 6) {
                discard();
                return;
            }
        } else if (beat >= 60 && beat < 60 + LEAP) {
            // O salto: um arco de três segundos, com o focinho na frente.
            double k = (beat - 60) / (double) LEAP;
            double height = calf() ? 6 : 9;
            y = BREATHING - 2 + Math.sin(k * Math.PI) * height;
            pitch = (float) (-55 * Math.cos(k * Math.PI));
            speed = 0.35;
            if (beat == 63 || beat == 60 + LEAP - 4) splash(world);
        } else {
            boolean breathing = beat >= 220 && beat < 320;
            double goal = breathing ? BREATHING : beat < 60 ? BREATHING - 3 : DEEP + 3;
            y = getY() + MathHelper.clamp(goal - getY(), -0.1, 0.1);
            pitch = (float) MathHelper.clamp((getY() - goal) * 6, -18, 18);
            if (breathing && (beat == 240 || beat == 290)) spout(world);
        }
        setPitch(pitch);
        setBodyYaw(getYaw());
        setHeadYaw(getYaw());
        setVelocity(Vec3d.ZERO);
        setPosition(getX() - Math.sin(yaw) * speed, y, getZ() + Math.cos(yaw) * speed);
    }

    private void spout(ServerWorld world) {
        double yaw = Math.toRadians(getYaw());
        double x = getX() - Math.sin(yaw) * 2.5, z = getZ() + Math.cos(yaw) * 2.5;
        for (int i = 0; i < 14; i++)
            for (var viewer : world.getPlayers())
                world.spawnParticles(viewer, ParticleTypes.CLOUD, true, x, VerdenTerrain.SEA + 1.5 + i * 0.4, z,
                        4, 0.05 + i * 0.05, 0.1, 0.05 + i * 0.05, 0.01);
        world.playSound(null, getBlockPos(), SoundEvents.ENTITY_PLAYER_SPLASH_HIGH_SPEED, SoundCategory.NEUTRAL, 4.0F, 0.6F);
        if (random.nextBoolean())
            world.playSound(null, getBlockPos(), SoundEvents.ENTITY_ELDER_GUARDIAN_AMBIENT, SoundCategory.NEUTRAL, 5.0F, 0.5F);
    }

    private void splash(ServerWorld world) {
        for (var viewer : world.getPlayers()) {
            world.spawnParticles(viewer, ParticleTypes.SPLASH, true, getX(), VerdenTerrain.SEA + 1.2, getZ(), 400, 3.5, 0.5, 3.5, 0.5);
            world.spawnParticles(viewer, ParticleTypes.CLOUD, true, getX(), VerdenTerrain.SEA + 1.5, getZ(), 60, 2.5, 0.6, 2.5, 0.08);
        }
        world.playSound(null, getBlockPos(), SoundEvents.ENTITY_GENERIC_SPLASH, SoundCategory.NEUTRAL, 6.0F, 0.5F);
    }

    @Override
    public void travel(Vec3d input) {
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.damage(source, amount);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(Entity entity) {
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    public Box getVisibilityBoundingBox() {
        return getBoundingBox().expand(10);
    }
}
