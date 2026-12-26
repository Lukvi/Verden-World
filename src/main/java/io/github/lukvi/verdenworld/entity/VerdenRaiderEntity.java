package io.github.lukvi.verdenworld.entity;

import net.minecraft.util.math.Vec3d;
import net.minecraft.util.Hand;
import net.minecraft.sound.SoundEvents;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.ai.goal.PounceAtTargetGoal;
import net.minecraft.entity.LivingEntity;
import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.event.MagicVfx;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/** Bandido, cavaleiro renegado e troll: a mesma mente, com corpo e armas conforme o tipo. */
public class VerdenRaiderEntity extends HostileEntity {
    public VerdenRaiderEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        experiencePoints = 8;
    }

    private int specialCooldown;
    private int windup;

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        if (getType() == MedievalContent.DIRE_WOLF) goalSelector.add(1, new PounceAtTargetGoal(this, 0.45F));
        addAttackGoal();
        // Gente foge quando está perdendo; o troll e o cavaleiro lutam até o fim.
        goalSelector.add(1, new FleeEntityGoal<>(this, PlayerEntity.class, 12.0F, 1.1, 1.35,
                player -> isRoutedBandit()));
        goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 10.0F));
        goalSelector.add(7, new LookAroundGoal(this));
        targetSelector.add(1, new RevengeGoal(this));
        targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        targetSelector.add(3, new ActiveTargetGoal<>(this, VerdenMercenaryEntity.class, true));
    }

    private boolean isRoutedBandit() {
        return (getType() == MedievalContent.BANDIT || getType() == MedievalContent.BANDIT_ARCHER)
                && getHealth() < getMaxHealth() * 0.3F;
    }

    /** Golpes especiais: pancada no chão (troll e golem) e grito de guerra (chefe). */
    @Override
    protected void mobTick() {
        super.mobTick();
        if (!(getWorld() instanceof ServerWorld world)) return;
        if (specialCooldown > 0) specialCooldown--;
        if (getType() == MedievalContent.TROLL && age % 20 == 0 && !isOnFire() && getHealth() < getMaxHealth()) {
            heal(1.0F); // o troll se regenera; o fogo impede
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) {
            windup = 0;
            return;
        }
        if (getType() == MedievalContent.TROLL || getType() == MedievalContent.STONE_GOLEM) {
            tickSlam(world);
        } else if (getType() == MedievalContent.BANDIT_CHIEF && specialCooldown == 0) {
            warCry(world);
        } else if (specialCooldown == 0 && canSee(target)) {
            tickSpecial(world, target);
        }
    }

    /** Cavaleiro lança sombra, arqueiro atira fogo, bandido avança e lobo uiva. */
    private void tickSpecial(ServerWorld world, LivingEntity target) {
        double distance = squaredDistanceTo(target);
        if (getType() == MedievalContent.RENEGADE_KNIGHT && distance > 16.0D && distance < 196.0D) {
            spellShot(world, target, "shadow", 6.0F);
            specialCooldown = 140;
        } else if (getType() == MedievalContent.BANDIT_ARCHER && distance < 256.0D) {
            spellShot(world, target, "fire", 3.0F);
            specialCooldown = 220;
        } else if (getType() == MedievalContent.BANDIT && distance > 16.0D && distance < 64.0D && isOnGround()) {
            Vec3d way = target.getPos().subtract(getPos()).normalize();
            setVelocity(way.x * 0.9D, 0.38D, way.z * 0.9D);
            velocityModified = true;
            swingHand(Hand.MAIN_HAND);
            MagicVfx.burst(world, getPos().add(0.0D, 0.3D, 0.0D), "wind", 14, 0.3D);
            specialCooldown = 120;
        } else if (getType() == MedievalContent.DIRE_WOLF && distance < 100.0D) {
            playSound(SoundEvents.ENTITY_WOLF_GROWL, 2.0F, 0.6F);
            MagicVfx.shockwave(world, getPos(), "blood", 5.0D);
            for (VerdenRaiderEntity ally : world.getEntitiesByClass(VerdenRaiderEntity.class,
                    getBoundingBox().expand(12.0D), other -> other.getType() == MedievalContent.DIRE_WOLF)) {
                ally.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 120, 1));
                ally.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 120));
                if (ally.getTarget() == null) ally.setTarget(target);
            }
            specialCooldown = 300;
        }
    }

    /** Magia com aviso: o círculo aparece antes do disparo. */
    private void spellShot(ServerWorld world, LivingEntity target, String school, float damage) {
        MagicVfx.cast(this, school);
        MagicVfx.during(14, age -> {
            if (age != 13 || !isAlive() || !target.isAlive() || !canSee(target)) return;
            MagicVfx.travel(world, getEyePos(), target.getPos().add(0.0D, target.getHeight() * 0.55D, 0.0D), school, () -> {
                if (!target.damage(getDamageSources().mobAttack(this), damage)) return;
                if (school.equals("fire")) target.setOnFireFor(3);
                else target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 60));
            });
        });
    }

    /** A pancada avisa antes de cair: dá tempo de sair de perto. */
    private void tickSlam(ServerWorld world) {
        if (windup == 0) {
            if (specialCooldown == 0 && squaredDistanceTo(getTarget()) < 16.0D) {
                windup = 25;
                playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 1.0F, 0.6F);
            }
            return;
        }
        getNavigation().stop();
        world.spawnParticles(ParticleTypes.CRIT, getX(), getY() + 0.2D, getZ(), 6, 1.6D, 0.1D, 1.6D, 0.0D);
        if (--windup > 0) return;
        swingHand(Hand.MAIN_HAND);
        specialCooldown = 160;
        world.spawnParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.3D, getZ(), 12, 2.0D, 0.2D, 2.0D, 0.0D);
        playSound(SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 0.8F, 0.7F);
        MagicVfx.shockwave(world, getPos(), "earth", 4.0D);
        for (LivingEntity victim : world.getEntitiesByClass(LivingEntity.class,
                getBoundingBox().expand(3.0D, 1.0D, 3.0D),
                other -> other != this && other.isAlive() && !(other instanceof HostileEntity))) {
            if (victim.damage(getDamageSources().mobAttack(this), 8.0F)) {
                victim.takeKnockback(1.2D, getX() - victim.getX(), getZ() - victim.getZ());
                victim.velocityModified = true;
            }
        }
    }

    private void warCry(ServerWorld world) {
        specialCooldown = 300;
        playSound(SoundEvents.EVENT_RAID_HORN.value(), 2.0F, 1.0F);
        swingHand(Hand.MAIN_HAND);
        MagicVfx.shockwave(world, getPos(), "blood", 6.0D);
        for (VerdenRaiderEntity ally : world.getEntitiesByClass(VerdenRaiderEntity.class,
                getBoundingBox().expand(16.0D), LivingEntity::isAlive)) {
            ally.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 160));
            ally.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 160));
            if (ally.getTarget() == null) ally.setTarget(getTarget());
        }
    }

    /** O cavaleiro apara com a armadura quase todas as flechas que vêm de frente. */
    @Override
    public boolean damage(DamageSource source, float amount) {
        if (getType() == MedievalContent.RENEGADE_KNIGHT && source.isIn(DamageTypeTags.IS_PROJECTILE)
                && source.getPosition() != null) {
            Vec3d from = source.getPosition().subtract(getPos()).multiply(1.0D, 0.0D, 1.0D).normalize();
            if (from.dotProduct(Vec3d.fromPolar(0.0F, bodyYaw)) > 0.3D) {
                playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1.0F, 1.0F);
                amount *= 0.25F;
            }
        }
        return super.damage(source, amount);
    }

    protected void addAttackGoal() {
        goalSelector.add(2, new MeleeAttackGoal(this, 1.15, false));
    }

    @Override
    public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty,
                                 SpawnReason reason, @Nullable EntityData data) {
        equip();
        return super.initialize(world, difficulty, reason, data);
    }

    protected void equip() {
        if (getType() == MedievalContent.BANDIT_CHIEF) {
            equipStack(EquipmentSlot.MAINHAND, new ItemStack(io.github.lukvi.verdenworld.VerdenWorldMod.WAR_HAMMER));
            setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0F);
        } else if (getType() == MedievalContent.BANDIT) {
            equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SWORD));
        } else if (getType() == MedievalContent.RENEGADE_KNIGHT) {
            equipStack(EquipmentSlot.MAINHAND, new ItemStack(MedievalContent.LONGSWORD));
            equipStack(EquipmentSlot.HEAD, new ItemStack(MedievalContent.KNIGHT_HELMET));
            equipStack(EquipmentSlot.CHEST, new ItemStack(MedievalContent.KNIGHT_CHESTPLATE));
        }
    }
}
