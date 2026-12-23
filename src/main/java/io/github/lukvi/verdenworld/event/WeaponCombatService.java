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

    private WeaponCombatService() { }

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, target, hit) -> {
            if (!(world instanceof ServerWorld serverWorld)
                    || !(target instanceof LivingEntity living)
                    || !player.getStackInHand(hand).isOf(VerdenWorldMod.TRAVELER_DAGGER)
                    && !player.getStackInHand(hand).isOf(VerdenWorldMod.ASH_SPEAR)
                    && !player.getStackInHand(hand).isOf(VerdenWorldMod.SMITH_HAMMER)
                    && !player.getStackInHand(hand).isOf(VerdenWorldMod.RUNE_STAFF)) {
                return ActionResult.PASS;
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
}
