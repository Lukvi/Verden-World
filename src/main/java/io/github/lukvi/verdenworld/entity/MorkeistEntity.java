package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.morke.Morke;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Seguidores de Mörk. Conjuradores lançam círculos avisados; Fark se protege enquanto eles vivem. */
public class MorkeistEntity extends HostileEntity {
    private final ServerBossBar bar = new ServerBossBar(Text.literal("Fark, o coroado de Mörk"),
            BossBar.Color.PURPLE, BossBar.Style.NOTCHED_10);
    private Vec3d circle;
    private int windup, cooldown = 60, phase;

    public MorkeistEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        experiencePoints = type == Morke.FARK ? 80 : 8;
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(2, new MeleeAttackGoal(this, 1.0, false));
        goalSelector.add(6, new WanderAroundGoal(this, 0.6));
        goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 10.0F));
        goalSelector.add(8, new LookAroundGoal(this));
        targetSelector.add(1, new RevengeGoal(this));
        targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    private boolean crownedAlive() {
        return !getWorld().getEntitiesByClass(MorkeistEntity.class, getBoundingBox().expand(24.0),
                other -> other.getType() == Morke.CONJURER && other.isAlive()).isEmpty();
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (getType() == Morke.FARK && !getWorld().isClient && crownedAlive()) {
            amount *= 0.2F;
            if (source.getAttacker() instanceof ServerPlayerEntity player)
                player.sendMessage(Text.literal("As coroas dos conjuradores protegem Fark."), true);
        }
        return super.damage(source, amount);
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (!(getWorld() instanceof ServerWorld world)) return;
        boolean fark = getType() == Morke.FARK;
        if (fark) {
            bar.setPercent(getHealth() / getMaxHealth());
            if (phase == 0 && getHealth() < getMaxHealth() * 0.66F) {
                phase = 1;
                for (int side : new int[] {-3, 3})
                    Morke.ACOLYTE.spawn(world, getBlockPos().add(side, 0, 2), SpawnReason.MOB_SUMMONED);
            } else if (phase == 1 && getHealth() < getMaxHealth() * 0.33F) {
                phase = 2;
                for (ServerPlayerEntity player : bar.getPlayers())
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 200));
                playSound(SoundEvents.ENTITY_WARDEN_ROAR, 1.5F, 1.4F);
            }
        }
        if (!fark && getType() != Morke.CONJURER) return;
        LivingEntity target = getTarget();
        if (windup > 0) {
            // O círculo aparece antes do golpe: dá tempo de sair.
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI / 8;
                world.spawnParticles(ParticleTypes.WITCH, circle.x + Math.cos(a) * 2.2, circle.y + 0.15,
                        circle.z + Math.sin(a) * 2.2, 1, 0, 0, 0, 0);
            }
            if (--windup == 0) {
                world.spawnParticles(ParticleTypes.REVERSE_PORTAL, circle.x, circle.y + 1, circle.z, 80, 1.0, 1.0, 1.0, 0.1);
                for (PlayerEntity player : world.getPlayers())
                    if (player.squaredDistanceTo(circle) < 5.8)
                        player.damage(world.getDamageSources().indirectMagic(this, this), fark ? 9.0F : 5.0F);
                playSound(SoundEvents.ENTITY_EVOKER_CAST_SPELL, 1.0F, 0.7F);
            }
        } else if (--cooldown <= 0 && target != null && squaredDistanceTo(target) < 196 && canSee(target)) {
            circle = target.getPos();
            windup = 30;
            cooldown = fark ? 90 : 70;
        }
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        if (getType() == Morke.FARK) bar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        bar.removePlayer(player);
    }
}
