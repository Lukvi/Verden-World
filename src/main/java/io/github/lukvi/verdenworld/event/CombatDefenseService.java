package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.particle.VerdenParticles;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/** Absorve ataques por cargas explícitas de barreiras do Tomo. */
public final class CombatDefenseService {
    private CombatDefenseService() { }

    public static void register() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (!(entity instanceof ServerPlayerEntity player) || amount <= 0.0F) return true;

            PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
            long now = PlayerProgressState.persistentWorldTime(player.getServerWorld());
            // Aura Protetora declara invulnerabilidade a qualquer dano, inclusive ambiental.
            if (state.isAbilityInvulnerable(player.getUuid(), now)) return false;
            // Barreiras por golpes só consomem carga em ataques com uma entidade agressora.
            if (source.getAttacker() == null || !state.consumeCombatShieldHit(player.getUuid(), now)) return true;

            player.sendMessage(Text.translatable("message.verden_world.combat.shield_absorbed"), true);
            player.getServerWorld().spawnParticles(VerdenParticles.LIGHT_SHARD,
                    player.getX(), player.getBodyY(0.65), player.getZ(),
                    10, 0.32, 0.42, 0.32, 0.025);
            return false;
        });
    }
}
