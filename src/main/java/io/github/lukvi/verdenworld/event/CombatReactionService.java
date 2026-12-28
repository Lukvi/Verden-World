package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.AbilityEffectPolicy;
import io.github.lukvi.verdenworld.core.CombatPolicy;
import io.github.lukvi.verdenworld.particle.VerdenParticles;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.registry.Registries;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Aplica no servidor a postura e as reações elementais de CombatPolicy. */
public final class CombatReactionService {
    private static final class Target {
        final LivingEntity entity;
        CombatPolicy.State state = CombatPolicy.State.EMPTY;

        Target(LivingEntity entity) { this.entity = entity; }
    }

    private static final Map<UUID, Target> TARGETS = new HashMap<>();

    private CombatReactionService() { }

    public static void register() {
        // Golpes corpo a corpo carregados pressionam a postura.
        AttackEntityCallback.EVENT.register((attacker, world, hand, entity, hit) -> {
            if (attacker instanceof ServerPlayerEntity player && !player.isSpectator()
                    && entity instanceof LivingEntity target && target.isAlive()
                    && canAffect(player, target)) {
                float charge = player.getAttackCooldownProgress(0.5F);
                if (charge > 0.8F) pressure(player, target, (float) player.getAttributeValue(
                        EntityAttributes.GENERIC_ATTACK_DAMAGE) * charge * charge
                        * CombatPolicy.weaponPosture(Registries.ITEM
                                .getId(player.getMainHandStack().getItem()).getPath()));
            }
            return ActionResult.PASS;
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 10 != 0) return;
            long now = server.getOverworld().getTime();
            TARGETS.values().removeIf(target -> !target.entity.isAlive()
                    || target.entity.isRemoved() || target.state.idle(now));
            for (Target target : TARGETS.values()) showMark(target, now);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> TARGETS.clear());
    }

    /** Dano de uma magia ofensiva, com bônus de guarda quebrada e reação. */
    static boolean strike(ServerPlayerEntity player, LivingEntity entity, String effect, float damage) {
        long now = player.getServerWorld().getServer().getOverworld().getTime();
        Target target = TARGETS.getOrDefault(entity.getUuid(), new Target(entity));
        CombatPolicy.Magic magic = CombatPolicy.magicHit(
                target.state, CombatPolicy.elementOf(effect), now);
        float weakness = CombatPolicy.elementOf(effect) != CombatPolicy.Element.NONE
                && CombatPolicy.elementOf(effect) == foe(entity).weakness()
                ? CombatPolicy.WEAKNESS_MULTIPLIER : 1.0F;
        if (entity instanceof io.github.lukvi.verdenworld.entity.VerdenGuardianEntity guardian)
            guardian.elementHit(io.github.lukvi.verdenworld.core.SpellCombos.element(effect));
        if (!entity.damage(player.getDamageSources().magic(), damage * magic.multiplier() * weakness)) return false;
        target.state = magic.next();
        TARGETS.put(entity.getUuid(), target);
        react(player, entity, magic.reaction(), damage);
        ComboService.touch(player, entity, effect);
        // A nota sonora também abala a guarda.
        if (effect.equals("sonic_note")) pressure(player, entity, 8.0F);
        return true;
    }

    private static CombatPolicy.Foe foe(LivingEntity entity) {
        return CombatPolicy.foe(Registries.ENTITY_TYPE.getId(entity.getType()).getPath());
    }

    private static boolean canAffect(ServerPlayerEntity player, LivingEntity target) {
        if (target instanceof PlayerEntity other && !player.shouldDamagePlayer(other)) return false;
        return AbilityEffectPolicy.canSelectCombatTarget(target instanceof Monster,
                target instanceof PlayerEntity, player.isTeammate(target));
    }

    static void pressure(ServerPlayerEntity player, LivingEntity entity, float amount) {
        long now = player.getServerWorld().getServer().getOverworld().getTime();
        Target target = TARGETS.computeIfAbsent(entity.getUuid(), id -> new Target(entity));
        CombatPolicy.Posture result = CombatPolicy.postureHit(target.state, amount,
                CombatPolicy.maxPosture(entity.getMaxHealth()) * foe(entity).postureScale(), now);
        target.state = result.next();
        if (!result.justBroke()) return;
        entity.addStatusEffect(new StatusEffectInstance(
                StatusEffects.SLOWNESS, CombatPolicy.BREAK_TICKS, 6));
        entity.addStatusEffect(new StatusEffectInstance(
                StatusEffects.WEAKNESS, CombatPolicy.BREAK_TICKS, 1));
        burst(player.getServerWorld(), entity, VerdenParticles.LIGHT_SHARD, 30);
        player.getServerWorld().playSound(null, entity.getBlockPos(), SoundEvents.ITEM_SHIELD_BREAK,
                SoundCategory.PLAYERS, 0.9F, 0.8F);
        player.sendMessage(Text.translatable("message.verden_world.combat.posture_broken")
                .formatted(Formatting.GOLD), true);
    }

    private static void react(ServerPlayerEntity player, LivingEntity target,
                              CombatPolicy.Reaction reaction, float damage) {
        if (reaction == CombatPolicy.Reaction.NONE) return;
        ServerWorld world = player.getServerWorld();
        switch (reaction) {
            case FLASH -> {
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 100, 0));
                burst(world, target, VerdenParticles.LIGHT_SHARD, 36);
            }
            case RESONANT_BURST -> {
                burst(world, target, VerdenParticles.FIRE_SPARK, 48);
                for (LivingEntity near : world.getEntitiesByClass(LivingEntity.class,
                        target.getBoundingBox().expand(3.0),
                        other -> other != target && other != player && other.isAlive()
                                && canAffect(player, other) && target.canSee(other))) {
                    near.damage(player.getDamageSources().magic(), damage * 0.5F);
                }
            }
            case PRISM -> {
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 2));
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 80, 0));
                burst(world, target, VerdenParticles.LIGHT_SHARD, 24);
            }
            case THERMAL_SHOCK -> {
                target.setFrozenTicks(0);
                burst(world, target, VerdenParticles.FIRE_SPARK, 36);
            }
            case SHATTER -> {
                target.setFrozenTicks(0);
                burst(world, target, VerdenParticles.LIGHT_SHARD, 40);
                pressure(player, target, 15.0F);
            }
            default -> { }
        }
        world.playSound(null, target.getBlockPos(), SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK,
                SoundCategory.PLAYERS, 1.0F, 0.7F);
        player.sendMessage(Text.translatable("message.verden_world.combat.reaction."
                + reaction.name().toLowerCase(java.util.Locale.ROOT)).formatted(Formatting.AQUA), true);
    }

    /** Partículas discretas indicam a marca ativa sobre o alvo. */
    private static void showMark(Target target, long now) {
        if (!(target.entity.getWorld() instanceof ServerWorld world)) return;
        SimpleParticleType particle = switch (target.state.markAt(now)) {
            case FIRE -> VerdenParticles.FIRE_SPARK;
            case LIGHT -> VerdenParticles.LIGHT_SHARD;
            case SOUND -> VerdenParticles.HEALING_MOTE;
            case ICE -> net.minecraft.particle.ParticleTypes.SNOWFLAKE;
            case NONE -> null;
        };
        if (particle != null) world.spawnParticles(particle, target.entity.getX(),
                target.entity.getBodyY(1.1), target.entity.getZ(), 2, 0.2, 0.08, 0.2, 0.005);
    }

    private static void burst(ServerWorld world, LivingEntity target,
                              SimpleParticleType particle, int count) {
        world.spawnParticles(particle, target.getX(), target.getBodyY(0.6), target.getZ(),
                count, 0.45, 0.5, 0.45, 0.07);
    }
}
