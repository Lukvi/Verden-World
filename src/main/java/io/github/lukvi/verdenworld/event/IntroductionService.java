package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.JourneyPolicy;
import io.github.lukvi.verdenworld.network.VerdenIntroductionActionPayload;
import io.github.lukvi.verdenworld.network.VerdenIntroductionPayload;
import io.github.lukvi.verdenworld.network.VerdenIdentitySubmitPayload;
import io.github.lukvi.verdenworld.player.IntroductionProgressState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

/** Controla a introdução individual de cada jogador em mundos gerados por Verden. */
public final class IntroductionService {
    private IntroductionService() { }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (!(player.getServerWorld().getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) continue;
                IntroductionProgressState state = IntroductionProgressState.get(player.getServerWorld());
                int sceneStage = state.get(player.getUuid()).stage();
                // A marca de invulnerável fica gravada no jogador: se sobrou de uma abertura
                // interrompida (ou de versão antiga), nenhum inimigo consegue feri-lo.
                if (sceneStage >= 99 && player.isInvulnerable()
                        && !player.isCreative() && !player.isSpectator()) player.setInvulnerable(false);
                if (sceneStage < 99) {
                    if (!ownsCurrentScene(state, player, sceneStage)
                            && !prepareStage(player, state, sceneStage)) {
                        abortBlockedIntroduction(player, state);
                        continue;
                    }
                    if (sceneStage == 0) IntroductionCitySceneBuilder.tick(player);
                    if (sceneStage <= 6) IntroductionCameraDirector.apply(player, sceneStage);
                    player.setVelocity(Vec3d.ZERO);
                    player.velocityModified = true;
                    player.setInvulnerable(true);
                }
            }
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> {
            ServerPlayerEntity player = handler.player;
            if (!(player.getServerWorld().getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
            IntroductionProgressState savedState = IntroductionProgressState.get(player.getServerWorld());
            String savedName = savedState.characterName(player.getUuid());
            if (!savedName.isBlank()) {
                player.setCustomName(Text.literal(savedName));
                player.setCustomNameVisible(true);
            }
            IntroductionProgressState.Progress progress = savedState.get(player.getUuid());
            if (progress.stage() < 99 && !prepareStage(player, savedState, progress.stage())) {
                abortBlockedIntroduction(player, savedState);
                return;
            }
            if (progress.stage() < 99) {
                ServerPlayNetworking.send(player,
                        new VerdenIntroductionPayload(progress.stage(), progress.choice()));
            }
        }));

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                IntroductionCameraDirector.clear(handler.player));

        ServerPlayNetworking.registerGlobalReceiver(VerdenIntroductionActionPayload.ID, (payload, context) ->
                context.server().execute(() -> advance(context.player(), payload)));
        ServerPlayNetworking.registerGlobalReceiver(VerdenIdentitySubmitPayload.ID, (payload, context) ->
                context.server().execute(() -> saveIdentity(context.player(), payload.characterName())));
    }

    /**
     * Recuperação administrativa: limpa qualquer cenário temporário, devolve o jogador
     * ao ponto original salvo e reinicia a introdução sem apagar a identidade escolhida.
     */
    public static boolean resetIntroduction(ServerPlayerEntity player) {
        if (!(player.getServerWorld().getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) {
            return false;
        }
        IntroductionProgressState state = IntroductionProgressState.get(player.getServerWorld());
        IntroductionCameraDirector.clear(player);
        IntroductionCitySceneBuilder.clear(player);
        IntroductionSceneBuilder.finish(player);
        state.setReturnPoint(player.getUuid(), null);
        state.set(player.getUuid(), 0, -1);
        if (!prepareStage(player, state, 0)) {
            abortBlockedIntroduction(player, state);
            return false;
        }
        player.setInvulnerable(true);
        ServerPlayNetworking.send(player, new VerdenIntroductionPayload(0, -1));
        return true;
    }

    private static boolean ownsCurrentScene(IntroductionProgressState state,
                                            ServerPlayerEntity player, int stage) {
        return stage < 2 ? state.ownsCityScene(player.getUuid())
                : state.ownsHallScene(player.getUuid());
    }

    /** Constrói somente a cena que o jogador possui; cenas alheias nunca são sobrescritas. */
    private static boolean prepareStage(ServerPlayerEntity player,
                                        IntroductionProgressState state, int stage) {
        if (stage < 2) {
            IntroductionCitySceneBuilder.prepare(player, stage);
            return state.ownsCityScene(player.getUuid());
        }
        IntroductionCitySceneBuilder.clear(player);
        IntroductionSceneBuilder.prepare(player, stage);
        return state.ownsHallScene(player.getUuid());
    }

    /**
     * Se a região reservada estiver ocupada, encerra a introdução com segurança:
     * não teleporta a câmera para um cenário inexistente nem prende o jogador.
     */
    private static void abortBlockedIntroduction(ServerPlayerEntity player,
                                                  IntroductionProgressState state) {
        IntroductionCameraDirector.clear(player);
        IntroductionCitySceneBuilder.clear(player);
        IntroductionSceneBuilder.finish(player);
        state.set(player.getUuid(), 99, -1);
        player.setInvulnerable(player.isCreative() || player.isSpectator());
        ServerPlayNetworking.send(player, new VerdenIntroductionPayload(99, -1));
        player.sendMessage(Text.literal(
                "A introdução foi encerrada porque a área cinematográfica estava ocupada. Nenhuma construção foi alterada."),
                false);
    }

    /** Responde inclusive a ações obsoletas para o cliente nunca ficar preso aguardando. */
    private static void sendAuthoritativeProgress(ServerPlayerEntity player,
                                                   IntroductionProgressState.Progress progress) {
        ServerPlayNetworking.send(player,
                new VerdenIntroductionPayload(progress.stage(), progress.choice()));
    }

    private static void saveIdentity(ServerPlayerEntity player, String rawName) {
        if (!(player.getServerWorld().getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        if (rawName == null || rawName.isBlank() || rawName.length() > 32) return;
        String name = rawName.strip().replaceAll("[\\p{Cntrl}]", "");
        if (name.isBlank() || name.length() > 32) return;
        IntroductionProgressState state = IntroductionProgressState.get(player.getServerWorld());
        if (state.get(player.getUuid()).stage() != 7) return;
        state.setCharacterName(player.getUuid(), name);
        player.setCustomName(Text.literal(name));
        player.setCustomNameVisible(true);
        // Depois do nome, a escolha de onde nascer.
        state.set(player.getUuid(), BIRTH_STAGE, -1);
        ServerPlayNetworking.send(player, new VerdenIntroductionPayload(BIRTH_STAGE, -1));
    }

    /** Etapa em que o jogador escolhe a cidade onde a história começa. */
    public static final int BIRTH_STAGE = 8;

    private static void choosePlace(ServerPlayerEntity player, int choice) {
        IntroductionProgressState state = IntroductionProgressState.get(player.getServerWorld());
        if (choice < 0 || choice >= JourneyPolicy.BIRTHPLACES.size()
                || !VerdenWorldMod.terrain().byId.containsKey(JourneyPolicy.BIRTHPLACES.get(choice).id())) {
            sendAuthoritativeProgress(player, state.get(player.getUuid()));
            return;
        }
        IntroductionCameraDirector.clear(player);
        IntroductionCitySceneBuilder.clear(player);
        IntroductionSceneBuilder.finish(player);
        state.set(player.getUuid(), 99, -1);
        player.setInvulnerable(player.isCreative() || player.isSpectator());
        ServerPlayNetworking.send(player, new VerdenIntroductionPayload(99, BORN));
        JourneyService.begin(player, JourneyPolicy.BIRTHPLACES.get(choice));
    }

    /** Enviado no lugar da escolha: nasceu agora, sem o passeio de câmera de chegada. */
    public static final int BORN = -2;

    private static void advance(ServerPlayerEntity player, VerdenIntroductionActionPayload action) {
        if (!(player.getServerWorld().getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        IntroductionProgressState state = IntroductionProgressState.get(player.getServerWorld());
        IntroductionProgressState.Progress current = state.get(player.getUuid());
        if (current.stage() >= 99) {
            sendAuthoritativeProgress(player, current);
            return;
        }
        if (action.stage() == BIRTH_STAGE && current.stage() == BIRTH_STAGE) {
            choosePlace(player, action.choice());
            return;
        }
        if (action.stage() != -1 && action.stage() != current.stage()) {
            sendAuthoritativeProgress(player, current);
            return;
        }

        int next = current.stage();
        int choice = -1;
        if (action.stage() == -1) {
            // Pular encurta a história, mas o nome e o lugar de nascimento continuam sendo seus.
            if (current.stage() >= 7) {
                sendAuthoritativeProgress(player, current);
                return;
            }
            IntroductionCameraDirector.clear(player);
            next = 7;
        } else if (action.stage() == 2 || action.stage() == 4) {
            if (action.choice() < 0 || action.choice() > 3) {
                sendAuthoritativeProgress(player, current);
                return;
            }
            choice = action.choice();
            next++;
        } else if (action.stage() >= 0 && action.stage() <= 6 && action.choice() == -1) {
            next++;
            if (next == 7) next = 7;
        } else {
            sendAuthoritativeProgress(player, current);
            return;
        }

        state.set(player.getUuid(), next, choice);
        if (next < 99 && !prepareStage(player, state, next)) {
            abortBlockedIntroduction(player, state);
            return;
        }
        if (next >= 99) {
            IntroductionCameraDirector.clear(player);
            player.setInvulnerable(player.isCreative() || player.isSpectator());
            ServerPlayNetworking.send(player, new VerdenIntroductionPayload(99, -1));
            player.sendMessage(Text.literal("Sua jornada em Verden começa agora."), false);
        } else {
            ServerPlayNetworking.send(player, new VerdenIntroductionPayload(next, choice));
        }
    }
}
