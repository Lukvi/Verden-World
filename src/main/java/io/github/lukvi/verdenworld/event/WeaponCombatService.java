package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Estilos de impacto das armas de Verden.
 * São efeitos complementares da adaptação Minecraft; o dano-base continua
 * vindo dos atributos e do combate vanilla, sem restringir equipamento por classe.
 */
public final class WeaponCombatService {
    private static final Map<UUID, Long> LAST_TECHNIQUE = new HashMap<>();
    private static final Map<UUID, Long> ARMED_UNTIL = new HashMap<>();
    private static final Map<UUID, Long> LAST_SPECIAL = new HashMap<>();

    private WeaponCombatService() { }

    public static void armTechnique(net.minecraft.entity.player.PlayerEntity player) {
        net.minecraft.item.Item weapon = player.getMainHandStack().getItem();
        if (weapon != VerdenWorldMod.VERDEN_GUARD_SWORD && weapon != VerdenWorldMod.TRAVELER_DAGGER
                && weapon != VerdenWorldMod.ASH_SPEAR && weapon != VerdenWorldMod.SMITH_HAMMER
                && weapon != VerdenWorldMod.RUNE_STAFF) {
            player.sendMessage(net.minecraft.text.Text.literal("Equipe uma arma de Verden na mão principal."), true);
            return;
        }
        long now = player.getWorld().getTime();
        if (now - LAST_SPECIAL.getOrDefault(player.getUuid(), Long.MIN_VALUE / 2) < 100) {
            player.sendMessage(net.minecraft.text.Text.literal("Sua técnica ainda está recarregando."), true);
            return;
        }
        ARMED_UNTIL.put(player.getUuid(), now + 60);
        player.sendMessage(net.minecraft.text.Text.literal("Técnica preparada: acerte um inimigo!"), true);
    }

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, target, hit) -> {
            if (!(world instanceof ServerWorld serverWorld)
                    || !(target instanceof LivingEntity living)
                    || !player.getStackInHand(hand).isOf(VerdenWorldMod.TRAVELER_DAGGER)
                    && !player.getStackInHand(hand).isOf(VerdenWorldMod.ASH_SPEAR)
                    && !player.getStackInHand(hand).isOf(VerdenWorldMod.SMITH_HAMMER)
                    && !player.getStackInHand(hand).isOf(VerdenWorldMod.RUNE_STAFF)
                    && !player.getStackInHand(hand).isOf(VerdenWorldMod.VERDEN_GUARD_SWORD)) {
                return ActionResult.PASS;
            }

            Long armedUntil = ARMED_UNTIL.get(player.getUuid());
            if (armedUntil != null) {
                ARMED_UNTIL.remove(player.getUuid());
                if (world.getTime() <= armedUntil) {
                    LAST_SPECIAL.put(player.getUuid(), world.getTime());
                    applySpecialTechnique(player, living, serverWorld);
                }
            }

            String style;
            int cooldown;
            if (player.getStackInHand(hand).isOf(VerdenWorldMod.TRAVELER_DAGGER)) {
                style = "dagger";
                cooldown = 8;
            } else if (player.getStackInHand(hand).isOf(VerdenWorldMod.ASH_SPEAR)) {
                style = "spear";
                cooldown = 14;
            } else if (player.getStackInHand(hand).isOf(VerdenWorldMod.SMITH_HAMMER)) {
                style = "hammer";
                cooldown = 24;
            } else {
                style = "staff";
                cooldown = 12;
            }

            long now = world.getTime();
            long previous = LAST_TECHNIQUE.getOrDefault(player.getUuid(), Long.MIN_VALUE / 2);
            if (now - previous < cooldown) return ActionResult.PASS;
            LAST_TECHNIQUE.put(player.getUuid(), now);

            switch (style) {
                case "dagger" -> {
                    living.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 18, 0, false, true));
                    serverWorld.spawnParticles(ParticleTypes.CRIT, living.getX(), living.getBodyY(0.55),
                            living.getZ(), 7, 0.22, 0.25, 0.22, 0.08);
                }
                case "spear" -> {
                    Vec3d push = living.getPos().subtract(player.getPos()).normalize().multiply(0.62);
                    living.addVelocity(push.x, 0.12, push.z);
                    living.velocityModified = true;
                    serverWorld.spawnParticles(ParticleTypes.SWEEP_ATTACK, living.getX(), living.getBodyY(0.5),
                            living.getZ(), 2, 0.2, 0.2, 0.2, 0.0);
                }
                case "hammer" -> {
                    living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 32, 1, false, true));
                    serverWorld.spawnParticles(ParticleTypes.CLOUD, living.getX(), living.getBodyY(0.45),
                            living.getZ(), 14, 0.3, 0.22, 0.3, 0.025);
                    serverWorld.playSound(null, living.getX(), living.getY(), living.getZ(),
                            SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.PLAYERS, 0.45F, 1.65F);
                }
                case "staff" -> {
                    serverWorld.spawnParticles(ParticleTypes.ENCHANT, living.getX(), living.getBodyY(0.55),
                            living.getZ(), 12, 0.3, 0.35, 0.3, 0.45);
                    serverWorld.playSound(null, living.getX(), living.getY(), living.getZ(),
                            SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.35F, 1.7F);
                }
                default -> { }
            }
            return ActionResult.PASS;
        });
    }
    private static void applySpecialTechnique(net.minecraft.entity.player.PlayerEntity player, LivingEntity target, ServerWorld world) {
        net.minecraft.item.Item weapon = player.getMainHandStack().getItem();
        if (weapon == VerdenWorldMod.TRAVELER_DAGGER) {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 50, 1));
            world.spawnParticles(ParticleTypes.CRIT, target.getX(), target.getBodyY(0.5), target.getZ(), 18, 0.3, 0.3, 0.3, 0.1);
        } else if (weapon == VerdenWorldMod.ASH_SPEAR || weapon == VerdenWorldMod.VERDEN_GUARD_SWORD) {
            Vec3d push = target.getPos().subtract(player.getPos()).normalize().multiply(1.0);
            target.addVelocity(push.x, 0.18, push.z);
            target.velocityModified = true;
            world.spawnParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getBodyY(0.5), target.getZ(), 8, 0.3, 0.3, 0.3, 0.0);
        } else if (weapon == VerdenWorldMod.SMITH_HAMMER) {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 70, 2));
            world.spawnParticles(ParticleTypes.CLOUD, target.getX(), target.getBodyY(0.5), target.getZ(), 24, 0.4, 0.3, 0.4, 0.04);
            world.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.PLAYERS, 0.8F, 1.2F);
        } else if (weapon == VerdenWorldMod.RUNE_STAFF) {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 60, 0));
            world.spawnParticles(ParticleTypes.ENCHANT, target.getX(), target.getBodyY(0.5), target.getZ(), 28, 0.45, 0.45, 0.45, 0.65);
            world.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.8F, 0.8F);
        }
    }
}
