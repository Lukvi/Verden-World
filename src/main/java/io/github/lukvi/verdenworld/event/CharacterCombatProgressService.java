package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.CharacterProgress;
import io.github.lukvi.verdenworld.core.CombatExperiencePolicy;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Concede XP geral por vitórias reais contra inimigos hostis, com limite antiexploit por jogador. */
public final class CharacterCombatProgressService {
    private static final String REWARD_COOLDOWN = "verden-character-combat-xp";

    private CharacterCombatProgressService() { }

    public static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (!(entity instanceof HostileEntity)) return;
            if (!(source.getAttacker() instanceof ServerPlayerEntity player)
                    || player.isCreative() || player.isSpectator()) return;
            if (!(player.getWorld() instanceof ServerWorld world)) return;

            int reward = CombatExperiencePolicy.experienceForHostile(entity.getMaxHealth());
            if (reward <= 0) return;

            PlayerProgressState state = PlayerProgressState.get(world);
            long now = PlayerProgressState.persistentWorldTime(world);
            if (state.isAbilityOnCooldown(player.getUuid(), REWARD_COOLDOWN, now)) return;
            state.setAbilityCooldown(player.getUuid(), REWARD_COOLDOWN,
                    CombatExperiencePolicy.cooldownUntil(now));

            CharacterProgress previous = state.characterProgress(player.getUuid());
            CharacterProgress updated = state.earnCharacterExperience(player.getUuid(), reward);
            player.sendMessage(Text.translatable("message.verden_world.character.combat_experience", reward)
                    .formatted(Formatting.GOLD), true);

            if (updated.level().compareTo(previous.level()) > 0) {
                player.sendMessage(Text.translatable("message.verden_world.character.level_up",
                        updated.level()).formatted(Formatting.GOLD), false);
                CharacterHealthService.apply(player);
                CharacterProgressService.sync(player);
            }
        });
    }
}
