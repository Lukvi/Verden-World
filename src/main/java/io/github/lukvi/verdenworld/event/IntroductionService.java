package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.network.VerdenIntroductionActionPayload;
import io.github.lukvi.verdenworld.network.VerdenIntroductionPayload;
import io.github.lukvi.verdenworld.player.IntroductionProgressState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/** Controla a introdução individual de cada jogador em mundos gerados por Verden. */
public final class IntroductionService {
    private IntroductionService() { }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> {
            ServerPlayerEntity player = handler.player;
            if (!(player.getServerWorld().getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
            IntroductionProgressState.Progress progress =
                    IntroductionProgressState.get(player.getServerWorld()).get(player.getUuid());
            if (progress.stage() < 99) {
                ServerPlayNetworking.send(player,
                        new VerdenIntroductionPayload(progress.stage(), progress.choice()));
            }
        }));

        ServerPlayNetworking.registerGlobalReceiver(VerdenIntroductionActionPayload.ID, (payload, context) ->
                context.server().execute(() -> advance(context.player(), payload)));
    }

    private static void advance(ServerPlayerEntity player, VerdenIntroductionActionPayload action) {
        if (!(player.getServerWorld().getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        IntroductionProgressState state = IntroductionProgressState.get(player.getServerWorld());
        IntroductionProgressState.Progress current = state.get(player.getUuid());
        if (current.stage() >= 99) return;
        if (action.stage() != -1 && action.stage() != current.stage()) return;

        int next = current.stage();
        int choice = -1;
        if (action.stage() == -1) {
            next = 99; // Pular é uma escolha explícita do jogador.
        } else if (action.stage() == 2 || action.stage() == 4) {
            if (action.choice() < 0 || action.choice() > 3) return;
            choice = action.choice();
            next++;
        } else if (action.stage() >= 0 && action.stage() <= 6 && action.choice() == -1) {
            next++;
            if (next == 7) next = 99;
        } else {
            return;
        }

        state.set(player.getUuid(), next, choice);
        if (next >= 99) {
            ServerPlayNetworking.send(player, new VerdenIntroductionPayload(99, -1));
            player.sendMessage(Text.literal("Sua jornada em Verden começa agora."), false);
        } else {
            ServerPlayNetworking.send(player, new VerdenIntroductionPayload(next, choice));
        }
    }
}
