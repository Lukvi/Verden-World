package io.github.lukvi.verdenworld.sim;

import io.github.lukvi.verdenworld.core.sim.LifeSkill;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.CropBlock;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

/** Eventos das atividades cotidianas. A lógica de pontuação fica no servidor. */
public final class LifeSkills {
    private LifeSkills() { }

    public static void register() {
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (!(world instanceof ServerWorld) || !(player instanceof ServerPlayerEntity serverPlayer)) return;
            if (serverPlayer.isCreative() || !Characters.isVerden(serverPlayer.getServer())) return;
            if (SimState.of(serverPlayer.getServer()).character(serverPlayer.getUuid()) == null) return;
            if (!(state.getBlock() instanceof CropBlock crop) || !crop.isMature(state)) return;

            // Colher uma planta realmente madura ensina agricultura; quebrar mudas não concede XP.
            LifeProgressState.of(serverPlayer.getServer()).award(serverPlayer.getUuid(), LifeSkill.FARMING, 3);
        });
    }
}
