package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;

/**
 * Progressão de atividades comuns. Os valores de XP são adaptações de gameplay.
 * A recompensa só ocorre depois de uma quebra válida confirmada pelo servidor.
 */
public final class PlayerActivityProgressService {
    private static final int XP_PER_LOG = 1;
    private static final int XP_PER_MINED_BLOCK = 1;

    private PlayerActivityProgressService() { }

    public static void register() {
        PlayerBlockBreakEvents.AFTER.register(PlayerActivityProgressService::afterBlockBreak);
    }

    private static void afterBlockBreak(World world, PlayerEntity player,
                                        net.minecraft.util.math.BlockPos pos,
                                        BlockState state, net.minecraft.block.entity.BlockEntity blockEntity) {
        if (world.isClient || !(player instanceof ServerPlayerEntity serverPlayer)) return;

        PlayerProgress.Skill skill;
        int experience;
        if (state.isIn(BlockTags.LOGS)) {
            skill = PlayerProgress.Skill.WOODCUTTING;
            experience = XP_PER_LOG;
        } else if (state.isIn(BlockTags.PICKAXE_MINEABLE)) {
            skill = PlayerProgress.Skill.MINING;
            experience = XP_PER_MINED_BLOCK;
        } else {
            return;
        }

        PlayerProgressState.get(serverPlayer.getServerWorld())
                .earn(serverPlayer.getUuid(), skill, experience);
    }
}
