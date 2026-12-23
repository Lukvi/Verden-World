package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.ExplorationScanPolicy;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

/**
 * Registra a primeira visita do jogador a cada célula de exploração.
 * A célula mede 64x64 blocos; a recompensa é uma adaptação de gameplay.
 */
public final class ExplorationService {
    private static final int EXPERIENCE_PER_AREA = 3;

    private ExplorationService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(ExplorationService::tick);
    }

    private static void tick(ServerWorld world) {
        if (!ExplorationScanPolicy.shouldScan(world.getTime())) return;
        if (world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;

        PlayerProgressState state = PlayerProgressState.get(world);
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator()) continue;
            if (!state.discoverArea(player.getUuid(), player.getBlockX(), player.getBlockZ())) continue;

            PlayerSkillEvents.award(world, player, PlayerProgress.Skill.EXPLORATION, EXPERIENCE_PER_AREA);
            player.sendMessage(Text.literal("Nova área explorada  ·  +" + EXPERIENCE_PER_AREA
                    + " XP Exploração").formatted(Formatting.GOLD), true);
        }
    }
}
