package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.network.VerdenRacePayload;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

/** Replica a raça da ficha a quem consegue ver o jogador. */
public final class RaceAppearanceService {
    private RaceAppearanceService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(RaceAppearanceService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 40 != 0 || world.getPlayers().isEmpty()) return;
        PlayerProgressState state = PlayerProgressState.get(world);
        for (ServerPlayerEntity player : world.getPlayers()) {
            VerdenRacePayload payload = new VerdenRacePayload(player.getUuid(),
                    state.characterSheet(player.getUuid()).getString("race"));
            ServerPlayNetworking.send(player, payload);
            for (ServerPlayerEntity viewer : PlayerLookup.tracking(player)) {
                ServerPlayNetworking.send(viewer, payload);
            }
        }
    }
}
