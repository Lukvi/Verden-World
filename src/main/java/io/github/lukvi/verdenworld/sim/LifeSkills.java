package io.github.lukvi.verdenworld.sim;

import io.github.lukvi.verdenworld.core.sim.LifeSkill;
import io.github.lukvi.verdenworld.core.sim.Profession;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.minecraft.server.MinecraftServer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.passive.RabbitEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.block.CropBlock;
import net.minecraft.block.SweetBerryBushBlock;
import net.minecraft.block.Blocks;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

/** Eventos das atividades cotidianas. A lógica de pontuação fica no servidor. */
public final class LifeSkills {
    private LifeSkills() { }

    private static boolean isVerden(MinecraftServer server) {
        return server != null && server.getOverworld().getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator;
    }

    public static void register() {
        // Fontes de caça explicitamente catalogadas: Coelho (10 XP) e Lobo (30 XP).
        // Atribui progresso somente ao jogador responsável pelo abate; lobos domesticados não contam.
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (!(damageSource.getAttacker() instanceof ServerPlayerEntity hunter)) return;
            if (hunter.isCreative() || !isVerden(hunter.getServer())) return;

            int experience = entity instanceof RabbitEntity ? 10
                    : entity instanceof WolfEntity wolf && !wolf.isTamed() ? 30 : 0;
            if (experience > 0) {
                ProfessionProgressState.of(hunter.getServer()).award(hunter.getUuid(), Profession.HUNTER, experience);
            }
        });

        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (!(world instanceof ServerWorld) || !(player instanceof ServerPlayerEntity serverPlayer)) return;
            if (serverPlayer.isCreative() || !isVerden(serverPlayer.getServer())) return;

            // Ofícios recebem progresso por trabalho efetivo, sem conceder XP no Criativo.
            if (state.isIn(BlockTags.LOGS)) {
                ProfessionProgressState.of(serverPlayer.getServer()).award(serverPlayer.getUuid(), Profession.LUMBERJACK, 3);
            }
            if (state.isIn(BlockTags.COAL_ORES) || state.isIn(BlockTags.COPPER_ORES)
                    || state.isIn(BlockTags.DIAMOND_ORES) || state.isIn(BlockTags.EMERALD_ORES)
                    || state.isIn(BlockTags.GOLD_ORES) || state.isIn(BlockTags.IRON_ORES)
                    || state.isIn(BlockTags.LAPIS_ORES) || state.isIn(BlockTags.REDSTONE_ORES)
                    || state.isOf(Blocks.NETHER_QUARTZ_ORE) || state.isOf(Blocks.NETHER_GOLD_ORE)) {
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
