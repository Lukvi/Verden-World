package io.github.lukvi.verdenworld.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ShieldItem;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Aparo perfeito: recompensa o jogador por erguer um escudo pouco antes do impacto.
 * O bloqueio e o desgaste do escudo continuam sendo processados pelo Minecraft.
 */
public final class ShieldParryService {
    private static final long PARRY_WINDOW_TICKS = 8L;
    private static final long COUNTER_COOLDOWN_TICKS = 40L;
    private static final Map<UUID, Long> BLOCK_STARTED = new HashMap<>();
    private static final Map<UUID, Long> LAST_COUNTER = new HashMap<>();

    private ShieldParryService() { }

    public static void register() {
        ServerTickEvents.START_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                UUID id = player.getUuid();
                if (player.isBlocking() && player.getActiveItem().getItem() instanceof ShieldItem) {
                    BLOCK_STARTED.putIfAbsent(id, player.getServerWorld().getTime());
                } else {
                    BLOCK_STARTED.remove(id);
                }
            }
        });

        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
            if (!blocked || !(entity instanceof ServerPlayerEntity defender)) return;
            if (!(source.getAttacker() instanceof LivingEntity attacker) || !attacker.isAlive() || source.getSource() != attacker) return;

            long now = defender.getServerWorld().getTime();
            Long started = BLOCK_STARTED.get(defender.getUuid());
            if (started == null || now - started > PARRY_WINDOW_TICKS) return;

            long previous = LAST_COUNTER.getOrDefault(defender.getUuid(), Long.MIN_VALUE / 2);
            if (now - previous < COUNTER_COOLDOWN_TICKS || attacker.squaredDistanceTo(defender) > 25.0) return;
            LAST_COUNTER.put(defender.getUuid(), now);
            Vec3d away = attacker.getPos().subtract(defender.getPos());
            if (away.lengthSquared() < 1.0E-5) away = defender.getRotationVec(1.0F).negate();
            away = away.normalize().multiply(0.82);

            attacker.addVelocity(away.x, 0.22, away.z);
            attacker.velocityModified = true;
            attacker.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 24, 0, false, true));

            ServerWorld world = defender.getServerWorld();
            world.spawnParticles(ParticleTypes.CRIT, attacker.getX(), attacker.getBodyY(0.55),
                    attacker.getZ(), 12, 0.28, 0.3, 0.28, 0.12);
            world.spawnParticles(ParticleTypes.FLASH, defender.getX(), defender.getBodyY(0.7),
                    defender.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
            world.playSound(null, defender.getX(), defender.getY(), defender.getZ(),
                    SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.PLAYERS, 0.9F, 1.35F);
            defender.sendMessage(Text.literal("Aparo perfeito! Contra-ataque!"), true);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            BLOCK_STARTED.keySet().removeIf(id -> server.getPlayerManager().getPlayer(id) == null);
            LAST_COUNTER.keySet().removeIf(id -> server.getPlayerManager().getPlayer(id) == null);
        });
    }
}
