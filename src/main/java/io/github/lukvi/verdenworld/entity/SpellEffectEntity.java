package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.core.SpellFeedback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

import java.util.function.BiConsumer;
import java.util.function.Predicate;

/** Modelo 3D de um feitiço: projétil, círculo, cúpula e afins. Não é salvo no mundo. */
public final class SpellEffectEntity extends Entity {
    private static final TrackedData<String> FORM =
            DataTracker.registerData(SpellEffectEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<String> SCHOOL =
            DataTracker.registerData(SpellEffectEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<Float> SCALE =
            DataTracker.registerData(SpellEffectEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Integer> LIFE =
            DataTracker.registerData(SpellEffectEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> FOLLOW =
            DataTracker.registerData(SpellEffectEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private Vec3d motion = Vec3d.ZERO;
    private Entity caster;
    private LivingEntity homing;
    private Predicate<LivingEntity> canHit;
    private BiConsumer<LivingEntity, Vec3d> impact;
    private int lived;

    public SpellEffectEntity(EntityType<? extends SpellEffectEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.ignoreCameraFrustum = true;
        setNoGravity(true);
    }

    public void setup(String form, String school, float scale, int life) {
        dataTracker.set(FORM, form);
        dataTracker.set(SCHOOL, school);
        dataTracker.set(SCALE, scale);
        dataTracker.set(LIFE, life);
    }

    public void follow(Entity target) {
        dataTracker.set(FOLLOW, target.getId());
    }

    /** Movimento puramente visual: quem chama resolve o acerto. */
    public void fly(Vec3d velocity) {
        this.motion = velocity;
        face(velocity);
    }

    /** Projétil que acerta criaturas e blocos; "impact" recebe null quando não pega ninguém. */
    public void launch(Entity caster, Vec3d velocity, LivingEntity homing, Predicate<LivingEntity> canHit,
                       BiConsumer<LivingEntity, Vec3d> impact) {
        this.caster = caster;
        this.homing = homing;
        this.canHit = canHit;
        this.impact = impact;
        fly(velocity);
    }

    public String form() { return dataTracker.get(FORM); }

    public String school() { return dataTracker.get(SCHOOL); }

    public float scale() { return dataTracker.get(SCALE); }

    public int life() { return dataTracker.get(LIFE); }

    public int followId() { return dataTracker.get(FOLLOW); }

    private void face(Vec3d way) {
        if (way.lengthSquared() < 1.0E-6) return;
        setYaw((float) (MathHelper.atan2(-way.x, way.z) * 180.0 / Math.PI));
        setPitch((float) (MathHelper.atan2(-way.y, way.horizontalLength()) * 180.0 / Math.PI));
    }

    @Override
    public void tick() {
        super.tick();
        int followed = followId();
        if (followed >= 0) {
            Entity target = getWorld().getEntityById(followed);
            if (target != null) setPosition(target.getX(), target.getY(), target.getZ());
            else if (!getWorld().isClient) discard();
        }
        if (getWorld().isClient) feedback(followed);
        if (getWorld().isClient || isRemoved()) return;
        if (motion != Vec3d.ZERO) move();
        if (++lived >= life() && !isRemoved()) finish(null, getPos());
    }

    /** Gestos de quem conjura e tremor dos impactos, só na tela. */
    private void feedback(int followed) {
        String form = form();
        if (followed >= 0 && form.startsWith("circle:"))
            SpellFeedback.pose(followed, form.substring(7), age / (float) Math.max(1, life()), getWorld().getTime());
        if (age == 1 && form.equals("wave"))
            SpellFeedback.shake(getX(), getY(), getZ(), Math.min(1.4F, scale() * 0.3F), System.currentTimeMillis());
    }

    private void move() {
        if (homing != null && homing.isAlive()) {
            Vec3d wanted = homing.getPos().add(0, homing.getHeight() * 0.55, 0).subtract(getPos());
            double speed = motion.length();
            motion = motion.normalize().add(wanted.normalize().multiply(0.6)).normalize().multiply(speed);
            face(motion);
        }
        Vec3d from = getPos();
        Vec3d to = from.add(motion);
        if (impact != null) {
            BlockHitResult block = getWorld().raycast(new RaycastContext(from, to,
                    RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, this));
            if (block.getType() != HitResult.Type.MISS) to = block.getPos();
            LivingEntity struck = null;
            double nearest = Double.MAX_VALUE;
            Box path = new Box(from, to).expand(1.0);
            for (LivingEntity entity : getWorld().getEntitiesByClass(LivingEntity.class, path,
                    entity -> entity != caster && entity.isAlive() && canHit.test(entity))) {
                Box body = entity.getBoundingBox().expand(0.45);
                if (!body.contains(from) && body.raycast(from, to).isEmpty()) continue;
                double distance = entity.squaredDistanceTo(from);
                if (distance < nearest) {
                    nearest = distance;
                    struck = entity;
                }
            }
            if (struck != null) {
                finish(struck, struck.getPos().add(0, struck.getHeight() * 0.55, 0));
                return;
            }
            if (block.getType() != HitResult.Type.MISS) {
                finish(null, to);
                return;
            }
        }
        setPosition(to.x, to.y, to.z);
    }

    private void finish(LivingEntity struck, Vec3d at) {
        BiConsumer<LivingEntity, Vec3d> action = impact;
        impact = null;
        discard();
        if (action != null && getWorld() instanceof ServerWorld) action.accept(struck, at);
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(FORM, "arcane");
        builder.add(SCHOOL, "arcane");
        builder.add(SCALE, 1.0F);
        builder.add(LIFE, 20);
        builder.add(FOLLOW, -1);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) { }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) { }
}
