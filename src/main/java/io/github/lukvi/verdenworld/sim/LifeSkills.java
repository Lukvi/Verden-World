package io.github.lukvi.verdenworld.sim;

import io.github.lukvi.verdenworld.core.sim.LifeSkill;
import io.github.lukvi.verdenworld.core.sim.Profession;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.CropBlock;
import net.minecraft.block.SweetBerryBushBlock;
import net.minecraft.block.Blocks;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import io.github.lukvi.verdenworld.sim.ProfessionProgressState;

/** Eventos das atividades cotidianas. A lógica de pontuação fica no servidor. */
public final class LifeSkills {
    private LifeSkills() { }

    public static void register() {
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (!(world instanceof ServerWorld) || !(player instanceof ServerPlayerEntity serverPlayer)) return;
            if (serverPlayer.isCreative() || !Characters.isVerden(serverPlayer.getServer())) return;
            if (SimState.of(serverPlayer.getServer()).character(serverPlayer.getUuid()) == null) return;

            // Ofícios recebem progresso por trabalho efetivo, sem conceder XP no Criativo.
            if (state.isIn(BlockTags.LOGS)) {
                ProfessionProgressState.of(serverPlayer.getServer()).award(serverPlayer.getUuid(), Profession.LUMBERJACK, 3);
            }
            if (state.isIn(BlockTags.COAL_ORES) || state.isIn(BlockTags.COPPER_ORES)
                    || state.isIn(BlockTags.DIAMOND_ORES) || state.isIn(BlockTags.EMERALD_ORES)
                    || state.isIn(BlockTags.GOLD_ORES) || state.isIn(BlockTags.IRON_ORES)
                    || state.isIn(BlockTags.LAPIS_ORES) || state.isIn(BlockTags.REDSTONE_ORES)
                    || state.isIn(BlockTags.QUARTZ_ORES)) {
                ProfessionProgressState.of(serverPlayer.getServer()).award(serverPlayer.getUuid(), Profession.MINER, 3);
            }

            // Colher uma planta realmente madura ensina agricultura; quebrar mudas não concede XP.
            if (state.getBlock() instanceof CropBlock crop && crop.isMature(state)) {
                LifeProgressState.of(serverPlayer.getServer()).award(serverPlayer.getUuid(), LifeSkill.FARMING, 3);
                return;
            }

            // Coleta reconhece recursos vegetais simples, sem premiar troncos ou toda a vegetação.
            boolean wildPlant = state.isIn(BlockTags.FLOWERS)
                    || state.isOf(Blocks.SHORT_GRASS)
                    || state.isOf(Blocks.TALL_GRASS)
                    || state.isOf(Blocks.FERN)
                    || state.isOf(Blocks.LARGE_FERN)
                    || state.isOf(Blocks.DEAD_BUSH)
                    || state.isOf(Blocks.BROWN_MUSHROOM)
                    || state.isOf(Blocks.RED_MUSHROOM);
            boolean ripeBerries = state.isOf(Blocks.SWEET_BERRY_BUSH)
                    && state.get(SweetBerryBushBlock.AGE) >= 2;
            if (wildPlant || ripeBerries) {
                LifeProgressState.of(serverPlayer.getServer()).award(serverPlayer.getUuid(), LifeSkill.GATHERING, 2);

                // A experiência registra a atividade; não gera ingredientes sem fonte botânica canônica.
            }
        });
    }
}
