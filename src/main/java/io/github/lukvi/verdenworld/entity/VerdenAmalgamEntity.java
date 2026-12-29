package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.core.BossPolicy;
import io.github.lukvi.verdenworld.core.GuardianPolicy;
import io.github.lukvi.verdenworld.event.MagicVfx;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * O Amálgama dos livros: centenas de corpos fundidos num licantropo colossal de tentáculos.
 * Fases, números e o núcleo exposto são adaptação de gameplay.
 */
public class VerdenAmalgamEntity extends VerdenBossEntity {
    private static final TrackedData<Boolean> CORE =
            DataTracker.registerData(VerdenAmalgamEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private int coreTicks;

    public VerdenAmalgamEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(CORE, false);
    }

    /** Se o núcleo está à mostra (o modelo se ajoelha). */
    public boolean coreOpen() {
        return dataTracker.get(CORE);
    }

    @Override
    protected int computePhase() {
        return GuardianPolicy.phase(getHealth() / getMaxHealth());
    }

    @Override
    protected String weakness() {
        return BossPolicy.amalgamWeakness(phase);
    }

    @Override
    protected String barKey(boolean shielded) {
        if (coreOpen()) return "bossbar.verden_world.amalgam.core";
        return shielded ? "bossbar.verden_world.amalgam." + phase : "bossbar.verden_world.amalgam.broken";
    }

    @Override
    protected String loot() {
        return "amalgam";
    }

    @Override
    protected float damageScale() {
        if (phase < 3) return super.damageScale();
        if (coreOpen()) return BossPolicy.CORE_EXPOSED;
        return shielded() ? BossPolicy.CORE_HIDDEN : SHIELDED * 2;
    }

    @Override
    protected void onPhase(ServerWorld world) {
        playSound(SoundEvents.ENTITY_WOLF_GROWL, 4.0F, 0.4F);
        speak(world, "message.verden_world.amalgam.phase." + phase);
    }

    @Override
    protected void onReset() {
        coreTicks = 0;
        dataTracker.set(CORE, false);
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (phase < 3 || !(getWorld() instanceof ServerWorld world)) return;
        boolean open = BossPolicy.coreExposed(++coreTicks);
        if (open != coreOpen()) {
            dataTracker.set(CORE, open);
            if (open) {
                speak(world, "message.verden_world.amalgam.plea");
                MagicVfx.construct(world, getPos(), "pillar", "blood", 1.6F, 60);
            }
        }
        if (open) addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 5, 10, false, false));
    }

    @Override
    protected void attack(ServerWorld world, LivingEntity target, double squaredDistance) {
        if (coreOpen()) return;
        int move = random.nextInt(4);
        if (squaredDistance < 56.0D) {
            if (phase >= 2 && move == 0) howl(world);
            else slam(world, "shadow", 7.0D, 18.0F);
        } else if (move == 0) {
            leap(world, target, "shadow", 16.0F);
        } else if (move == 1) {
            // Puxa as vítimas para dentro do alcance e esmaga em seguida.
            drag(world, "blood", 18.0D);
            slam(world, "blood", 7.0D, 16.0F);
        } else if (phase >= 2 && move == 2) {
            howl(world);
        } else {
            spikes(world, target, "shadow", 13.0F);
        }
        if (random.nextInt(phase == 1 ? 2 : 3) == 0) tentacles(world, target.getBlockPos());
    }

    /** O uivo de mil vozes: quem estiver exposto é jogado para trás. */
    private void howl(ServerWorld world) {
        playSound(SoundEvents.ENTITY_WARDEN_ROAR, 3.0F, 0.6F);
        MagicVfx.shockwave(world, getPos(), "sound", 12.0D);
        for (PlayerEntity player : world.getPlayers()) {
            if (squaredDistanceTo(player) > 196.0D || !canSee(player)) continue;
            player.takeKnockback(1.6D, getX() - player.getX(), getZ() - player.getZ());
            player.velocityModified = true;
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1));
            player.damage(getDamageSources().sonicBoom(this), 9.0F);
        }
    }

    private void tentacles(ServerWorld world, BlockPos near) {
        if (world.getEntitiesByClass(VerdenTentacleEntity.class, getBoundingBox().expand(32.0D),
                tentacle -> tentacle.isAlive()).size() >= 6) return;
        for (int side = -2; side <= 2; side += 4) {
            VerdenTentacleEntity tentacle = MedievalContent.TENTACLE.create(world);
            if (tentacle == null) continue;
            tentacle.refreshPositionAndAngles(near.getX() + side + 0.5, near.getY(), near.getZ() + 0.5, 0.0F, 0.0F);
            if (!world.isSpaceEmpty(tentacle)) continue;
            tentacle.initialize(world, world.getLocalDifficulty(near), SpawnReason.MOB_SUMMONED, null);
            world.spawnEntity(tentacle);
        }
    }
}
