package io.github.lukvi.verdenworld.sim;

import io.github.lukvi.verdenworld.core.sim.LifeSkill;
import io.github.lukvi.verdenworld.item.CanonItems;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.CropBlock;
import net.minecraft.block.SweetBerryBushBlock;
import net.minecraft.block.Blocks;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;

/** Eventos das atividades cotidianas. A lógica de pontuação fica no servidor. */
public final class LifeSkills {
    private LifeSkills() { }

    private static void drop(ServerWorld world, net.minecraft.util.math.BlockPos pos, ItemStack stack) {
        world.spawnEntity(new ItemEntity(world, pos.getX() + 0.5, pos.getY() + 0.35, pos.getZ() + 0.5, stack));
    }

    public static void register() {
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (!(world instanceof ServerWorld) || !(player instanceof ServerPlayerEntity serverPlayer)) return;
            if (serverPlayer.isCreative() || !Characters.isVerden(serverPlayer.getServer())) return;
            if (SimState.of(serverPlayer.getServer()).character(serverPlayer.getUuid()) == null) return;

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

                // Ervas são encontradas em plantas silvestres; cogumelos podem ser recolhidos na mata.
                if ((state.isIn(BlockTags.FLOWERS) || state.isOf(Blocks.SHORT_GRASS)
                        || state.isOf(Blocks.TALL_GRASS) || state.isOf(Blocks.FERN) || state.isOf(Blocks.LARGE_FERN))
                        && world.random.nextFloat() < 0.22f) {
                    drop(world, pos, new ItemStack(CanonItems.ERVA_COMUM));
                } else if ((state.isOf(Blocks.BROWN_MUSHROOM) || state.isOf(Blocks.RED_MUSHROOM))
                        && world.random.nextFloat() < 0.55f) {
                    drop(world, pos, new ItemStack(CanonItems.COGUMELO_COMUM));
                } else if (ripeBerries && world.random.nextFloat() < 0.35f) {
                    drop(world, pos, new ItemStack(CanonItems.PLANTA_FERMENTAVEL));
                }
            }
        });
    }
}
