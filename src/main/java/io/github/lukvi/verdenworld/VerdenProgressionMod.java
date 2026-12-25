package io.github.lukvi.verdenworld;

import io.github.lukvi.verdenworld.event.PlayerSkillEvents;
import io.github.lukvi.verdenworld.event.CharacterCombatProgressService;
import net.fabricmc.api.ModInitializer;

/** Entry point isolado para os sistemas de progressão do jogador. */
public final class VerdenProgressionMod implements ModInitializer {
    @Override
    public void onInitialize() {
        PlayerSkillEvents.register();
        io.github.lukvi.verdenworld.event.ResidentCommissionService.register();
        CharacterCombatProgressService.register();
    }
}
