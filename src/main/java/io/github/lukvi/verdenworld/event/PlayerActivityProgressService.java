package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.BlockState;
import net.minecraft.state.property.Property;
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
    private static final int XP_PER_MATURE_CROP = 2;

    private PlayerActivityProgressService() { }

    public static void register() {
        PlayerBlockBreakEvents.AFTER.register(PlayerActivityProgressService::afterBlockBreak);
    }

    private static boolean isMatureCrop(BlockState state) {
        for (Property<?> property : state.getProperties()) {
            if (!"age".equals(property.getName())) continue;
            Object currentAge = state.get(property);
            int maximumAge = property.getValues().stream()
                    .filter(Integer.class::isInstance)
                    .map(Integer.class::cast)
                    .mapToInt(Integer::intValue)
                    .max().orElse(-1);
            return currentAge instanceof Integer age && maximumAge >= 0 && age >= maximumAge;
        }
        return false;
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
        } else if (state.isIn(BlockTags.CROPS) && isMatureCrop(state)) {
            skill = PlayerProgress.Skill.FARMING;
            experience = XP_PER_MATURE_CROP;
        } else {
            return;
        }

        PlayerProgressState.get(serverPlayer.getServerWorld())
                .earn(serverPlayer.getUuid(), skill, experience);
    }
}
