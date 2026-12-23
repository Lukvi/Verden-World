package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.SkillProgress;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FlowerBlock;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Concede experiência discreta por atividades cotidianas realizadas pelo jogador. */
public final class PlayerSkillEvents {
    private PlayerSkillEvents() { }

    public static void register() {
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (!(world instanceof ServerWorld serverWorld) || player.isCreative() || player.isSpectator()) return;

            PlayerProgress.Skill skill = skillFor(state);
            if (skill == null) return;
            int experience = experienceFor(skill);

            PlayerProgressState saved = PlayerProgressState.get(serverWorld);
            int previousLevel = saved.get(player.getUuid()).skill(skill).level();
            SkillProgress updated = saved.earn(player.getUuid(), skill, experience);

            if (updated.level() > previousLevel) {
                player.sendMessage(Text.literal(displayName(skill)
                        + " evoluiu para o nível " + updated.level() + "!").formatted(Formatting.GREEN), true);
            }
        });
    }

    private static PlayerProgress.Skill skillFor(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop && crop.isMature(state))
            return PlayerProgress.Skill.FARMING;
        if (state.isIn(BlockTags.LOGS)) return PlayerProgress.Skill.WOODCUTTING;
        if (state.isIn(BlockTags.PICKAXE_MINEABLE)) return PlayerProgress.Skill.MINING;
        if (state.isIn(BlockTags.LEAVES) || state.getBlock() instanceof FlowerBlock)
            return PlayerProgress.Skill.FORAGING;
        return null;
    }

    private static int experienceFor(PlayerProgress.Skill skill) {
        return switch (skill) {
            case FARMING -> 4;
            case WOODCUTTING -> 3;
            case MINING -> 2;
            case FORAGING -> 1;
            default -> 0;
        };
    }

    private static String displayName(PlayerProgress.Skill skill) {
        return switch (skill) {
            case FARMING -> "Agricultura";
            case FORAGING -> "Coleta";
            case FISHING -> "Pesca";
            case COOKING -> "Culinária";
            case CRAFTING -> "Artesanato";
            case MINING -> "Mineração";
            case WOODCUTTING -> "Silvicultura";
            case ANIMAL_CARE -> "Cuidado de animais";
            case EXPLORATION -> "Exploração";
            case SOCIAL -> "Socialização";
        };
    }
}
