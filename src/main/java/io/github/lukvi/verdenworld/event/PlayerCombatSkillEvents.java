package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.PlayerProgress;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Progressão de combate e defesa baseada em impactos reais, sem XP por tentativa no ar. */
public final class PlayerCombatSkillEvents {
    private static final long COMBAT_XP_INTERVAL = 8L;
    private static final long DEFENSE_XP_INTERVAL = 20L;
    private static final Map<UUID, Long> LAST_COMBAT_XP = new HashMap<>();
    private static final Map<UUID, Long> LAST_DEFENSE_XP = new HashMap<>();

    private PlayerCombatSkillEvents() { }

    public static void register() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
            if (!(entity.getWorld() instanceof ServerWorld world)) return;
            if (!(source.getAttacker() instanceof LivingEntity attacker)) return;

            if (attacker instanceof ServerPlayerEntity player
                    && (entity instanceof HostileEntity || entity instanceof PlayerEntity)
                    && entity != player && !player.isCreative() && !player.isSpectator()
                    && damageTaken > 0.0F) {
                long now = world.getTime();
                long previous = LAST_COMBAT_XP.getOrDefault(player.getUuid(), Long.MIN_VALUE / 2);
                if (now - previous >= COMBAT_XP_INTERVAL) {
                    LAST_COMBAT_XP.put(player.getUuid(), now);
                    int experience = Math.max(1, Math.min(5, (int) Math.ceil(damageTaken)));
                    PlayerSkillEvents.award(world, player, PlayerProgress.Skill.COMBAT, experience);
                }
            }

            if (entity instanceof ServerPlayerEntity defender
                    && attacker != defender && blocked && !defender.isCreative() && !defender.isSpectator()) {
                long now = world.getTime();
                long previous = LAST_DEFENSE_XP.getOrDefault(defender.getUuid(), Long.MIN_VALUE / 2);
                if (now - previous >= DEFENSE_XP_INTERVAL) {
                    LAST_DEFENSE_XP.put(defender.getUuid(), now);
                    PlayerSkillEvents.award(world, defender, PlayerProgress.Skill.DEFENSE, 2);
                }
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            long now = server.getOverworld().getTime();
            LAST_COMBAT_XP.entrySet().removeIf(entry -> now - entry.getValue() > 24000L);
            LAST_DEFENSE_XP.entrySet().removeIf(entry -> now - entry.getValue() > 24000L);
        });
    }
}
