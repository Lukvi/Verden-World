package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.event.LegendService;
import io.github.lukvi.verdenworld.event.MagicVfx;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** Marie Chilgster e suas névoas carmesim. Só luta se atacada, e nunca morre: some na névoa. */
public class VerdenMarieEntity extends VerdenBossEntity {
    private static final float YIELD = 0.2F;
    private int lonely;

    public VerdenMarieEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(2, new MeleeAttackGoal(this, 1.15, false));
        goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 16.0F));
        goalSelector.add(7, new LookAroundGoal(this));
        targetSelector.add(1, new RevengeGoal(this));
    }

    @Override
    protected int computePhase() {
        return getHealth() > getMaxHealth() * 0.6F ? 1 : 2;
    }

    @Override
    protected String weakness() {
        return "storm";
    }

    /** As névoas são carmesim. */
    @Override
    protected String school() {
        return "blood";
    }

    @Override
    protected String barKey(boolean shielded) {
        return shielded ? "bossbar.verden_world.marie" : "bossbar.verden_world.marie.broken";
    }

    @Override
    protected String loot() {
        return "marie";
    }

    @Override
    protected int cooldown() {
        return phase == 1 ? 50 : 32;
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND || getTarget() != null) return ActionResult.PASS;
        if (!getWorld().isClient)
            player.sendMessage(net.minecraft.text.Text.translatable("message.verden_world.marie.greeting"), false);
        return ActionResult.success(getWorld().isClient);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean forced = source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY);
        // Antes de cair, ela se desfaz em névoa e deixa a presilha.
        if (!forced) amount = Math.min(amount, Math.max(0.0F, getHealth() - 1.0F));
        boolean hurt = super.damage(source, amount);
        if (hurt && !forced && getHealth() <= getMaxHealth() * YIELD && isAlive()
                && getWorld() instanceof ServerWorld world) {
            speak(world, "message.verden_world.marie.yield");
            MagicVfx.construct(world, getPos(), "pillar", "blood", 1.6F, 60);
            MagicVfx.burst(world, getPos().add(0, 1, 0), "blood", 80, 0.9D);
            LegendService.marieYielded(world, this);
            discard();
        }
        return hurt;
    }

    @Override
    protected void onPhase(ServerWorld world) {
        speak(world, "message.verden_world.marie.phase");
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        // Vai embora se ninguém a procura por alguns minutos.
        lonely = getTarget() == null ? lonely + 1 : 0;
        if (lonely > 3600 && getWorld() instanceof ServerWorld world) {
            MagicVfx.burst(world, getPos().add(0, 1, 0), "blood", 50, 0.7D);
            discard();
        }
    }

    @Override
    protected void attack(ServerWorld world, LivingEntity target, double squaredDistance) {
        int move = random.nextInt(phase == 1 ? 5 : 6);
        if (move == 4) mistStep(world, target);
        else if (move == 5) crimsonRing(world, target);
        else if (move == 0) beam(world, target);
        else if (move == 1 && squaredDistance < 36.0D) push(world, target);
        else if (move == 3) bind(world, target);
        else spikes(world, target, "blood", 10.0F);
    }

    private void beam(ServerWorld world, LivingEntity target) {
        MagicVfx.cast(this, "blood");
        MagicVfx.during(14, tick -> {
            if (tick != 13 || !isAlive() || !target.isAlive() || !canSee(target)) return;
            MagicVfx.travel(world, getEyePos(), target.getPos().add(0.0D, target.getHeight() * 0.5D, 0.0D), "blood",
                    () -> target.damage(getDamageSources().indirectMagic(this, this), 11.0F));
        });
    }

    /** Desfaz-se em névoa, reaparece às costas do alvo e corta. */
    private void mistStep(ServerWorld world, LivingEntity target) {
        MagicVfx.burst(world, getPos().add(0, 1, 0), "blood", 50, 0.7D);
        addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 24, 0, false, false));
        MagicVfx.during(18, tick -> {
            if (tick != 17 || !isAlive() || !target.isAlive()) return;
            net.minecraft.util.math.Vec3d behind = target.getPos()
                    .subtract(net.minecraft.util.math.Vec3d.fromPolar(0.0F, target.getYaw()).multiply(1.8D));
            if (world.isSpaceEmpty(this, getBoundingBox().offset(behind.subtract(getPos()))))
                requestTeleport(behind.x, behind.y, behind.z);
            MagicVfx.burst(world, getPos().add(0, 1, 0), "blood", 40, 0.6D);
            MagicVfx.slash(world, this, "blood");
            if (squaredDistanceTo(target) < 12.0D) target.damage(getDamageSources().mobAttack(this), 12.0F);
        });
    }

    /** Anel de névoa em volta do alvo, com uma única fresta para escapar. */
    private void crimsonRing(ServerWorld world, LivingEntity target) {
        net.minecraft.util.math.Vec3d center = target.getPos();
        int gap = random.nextInt(8);
        MagicVfx.cast(this, "blood");
        for (int i = 0; i < 8; i++) {
            if (i == gap) continue;
            double angle = i * Math.PI / 4.0D;
            MagicVfx.construct(world, center.add(Math.cos(angle) * 3.0D, 0.05D, Math.sin(angle) * 3.0D),
                    "circle", "blood", 1.2F, 30);
        }
        MagicVfx.during(30, tick -> {
            if (tick != 29 || !isAlive()) return;
            MagicVfx.shockwave(world, center, "blood", 4.0D);
            double dx = target.getX() - center.x, dz = target.getZ() - center.z;
            double angle = Math.atan2(dz, dx) - gap * Math.PI / 4.0D;
            boolean escaped = dx * dx + dz * dz > 25.0D
                    || dx * dx + dz * dz > 6.0D && Math.cos(angle) > 0.85D;
            if (!escaped && target.damage(getDamageSources().indirectMagic(this, this), 13.0F))
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 40, 0));
        });
    }

    private void push(ServerWorld world, LivingEntity target) {
        MagicVfx.shockwave(world, getPos(), "blood", 6.0D);
        target.takeKnockback(1.8D, getX() - target.getX(), getZ() - target.getZ());
        target.velocityModified = true;
        target.damage(getDamageSources().mobAttack(this), 4.0F);
    }

    /** O círculo de névoa que prende. */
    private void bind(ServerWorld world, LivingEntity target) {
        MagicVfx.construct(world, target.getPos().add(0, 0.05, 0), "circle", "blood", 1.6F, 30);
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 3));
        target.damage(getDamageSources().indirectMagic(this, this), 3.0F);
    }

    @Override
    public boolean cannotDespawn() {
        return false;
    }
}
