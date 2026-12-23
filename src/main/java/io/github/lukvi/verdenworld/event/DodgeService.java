package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.network.VerdenCombatActionPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Esquiva física da adaptação Minecraft. Não consome Aura nem altera atributos RPG.
 * O servidor valida estado, direção e intervalo para impedir spam de pacotes.
 */
public final class DodgeService {
    private static final int COOLDOWN_TICKS = 30;
    private static final Map<UUID, Long> LAST_DODGE = new HashMap<>();

    private DodgeService() { }

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(VerdenCombatActionPayload.ID, (payload, context) ->
                context.server().execute(() -> {
                    if ("dodge".equals(payload.action())) dodge(context.player());
                    else if ("technique".equals(payload.action())) WeaponCombatService.armTechnique(context.player());
                }));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            long now = server.getOverworld().getTime();
            LAST_DODGE.entrySet().removeIf(entry -> now - entry.getValue() > 24000L
                    || server.getPlayerManager().getPlayer(entry.getKey()) == null);
        });
    }

    private static void dodge(ServerPlayerEntity player) {
        if (!player.isAlive() || player.isSpectator() || !player.isOnGround()
                || player.hasVehicle() || player.isSleeping()) return;

        long now = player.getServerWorld().getTime();
        long previous = LAST_DODGE.getOrDefault(player.getUuid(), Long.MIN_VALUE / 2);
        if (now - previous < COOLDOWN_TICKS) {
            player.sendMessage(Text.literal("Você ainda está recuperando o fôlego."), true);
            return;
        }

        Vec3d look = player.getRotationVec(1.0F);
        Vec3d horizontal = new Vec3d(look.x, 0.0, look.z);
        if (horizontal.lengthSquared() < 1.0E-5) return;
        Vec3d impulse = horizontal.normalize().multiply(1.12);
        player.addVelocity(impulse.x, 0.16, impulse.z);
        player.velocityModified = true;
        LAST_DODGE.put(player.getUuid(), now);

        var world = player.getServerWorld();
        world.spawnParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.15,
                player.getZ(), 10, 0.22, 0.08, 0.22, 0.025);
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 0.45F, 1.45F);
    }
}
