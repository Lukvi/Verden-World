package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.IntroductionFlow;
import io.github.lukvi.verdenworld.network.VerdenIdentityOpenPayload;
import io.github.lukvi.verdenworld.network.VerdenIdentitySubmitPayload;
import io.github.lukvi.verdenworld.network.VerdenIntroductionActionPayload;
import io.github.lukvi.verdenworld.network.VerdenIntroductionOpenPayload;
import io.github.lukvi.verdenworld.player.IntroductionProgressState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/** Abre a introdução em mundos Verden e valida cada escolha no servidor. */
public final class IntroductionService {
    /** Nome impossível de escolher: pede ao cliente que feche a tela de identidade. */
    public static final String CLOSE = "\n";
    private IntroductionService() { }

    public static void register() {
        PayloadTypeRegistry.playS2C().register(VerdenIntroductionOpenPayload.ID, VerdenIntroductionOpenPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(VerdenIdentityOpenPayload.ID, VerdenIdentityOpenPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(VerdenIntroductionActionPayload.ID, VerdenIntroductionActionPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(VerdenIdentitySubmitPayload.ID, VerdenIdentitySubmitPayload.CODEC);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> open(handler.player)));

        ServerPlayNetworking.registerGlobalReceiver(VerdenIntroductionActionPayload.ID, (payload, context) ->
                context.server().execute(() -> {
                    ServerPlayerEntity player = context.player();
                    if (!isVerden(player)) return;
                    IntroductionProgressState state = IntroductionProgressState.get(player.getServerWorld());
                    var saved = state.get(player.getUuid());
                    var next = IntroductionFlow.next(new IntroductionFlow.Step(saved.stage(), saved.choice()),
                            payload.stage(), payload.choice());
                    if (next != null) state.set(player.getUuid(), next.stage(), next.choice());
                    open(player);
                }));

        ServerPlayNetworking.registerGlobalReceiver(VerdenIdentitySubmitPayload.ID, (payload, context) ->
                context.server().execute(() -> {
                    ServerPlayerEntity player = context.player();
                    if (!isVerden(player)) return;
                    submitName(player, payload.name());
                }));
    }

    private static void submitName(ServerPlayerEntity player, String raw) {
        IntroductionProgressState state = IntroductionProgressState.get(player.getServerWorld());
        if (!state.characterName(player.getUuid()).isEmpty()) return;
        String name = IntroductionFlow.cleanName(raw);
        if (state.get(player.getUuid()).stage() != IntroductionFlow.DONE || name.isEmpty()) {
            open(player);
            return;
        }
        state.setCharacterName(player.getUuid(), name);
        ServerPlayNetworking.send(player, new VerdenIdentityOpenPayload(CLOSE));
        player.sendMessage(Text.literal("Bem-vindo(a) a Verden, " + name + "."), false);
    }

    private static boolean isVerden(ServerPlayerEntity player) {
        return player.getServer().getOverworld().getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator;
    }

    /** Mostra o passo em que o jogador está; não faz nada se já concluiu. */
    private static void open(ServerPlayerEntity player) {
        if (!isVerden(player) || !ServerPlayNetworking.canSend(player, VerdenIntroductionOpenPayload.ID)) return;
        IntroductionProgressState state = IntroductionProgressState.get(player.getServerWorld());
        var saved = state.get(player.getUuid());
        if (saved.stage() != IntroductionFlow.DONE)
            ServerPlayNetworking.send(player, new VerdenIntroductionOpenPayload(saved.stage(), saved.choice()));
        else if (state.characterName(player.getUuid()).isEmpty())
            ServerPlayNetworking.send(player, new VerdenIdentityOpenPayload(player.getGameProfile().getName()));
    }
}
