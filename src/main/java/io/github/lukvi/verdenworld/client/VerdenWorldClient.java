package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.event.IntroductionService;
import io.github.lukvi.verdenworld.network.VerdenIdentityOpenPayload;
import io.github.lukvi.verdenworld.network.VerdenIntroductionOpenPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class VerdenWorldClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(VerdenIntroductionOpenPayload.ID, (payload, context) ->
                context.client().execute(() ->
                        context.client().setScreen(new VerdenIntroductionScreen(payload.stage(), payload.choice()))));
        ClientPlayNetworking.registerGlobalReceiver(VerdenIdentityOpenPayload.ID, (payload, context) ->
                context.client().execute(() -> context.client().setScreen(
                        IntroductionService.CLOSE.equals(payload.name()) ? null : new CharacterIdentityScreen(payload.name()))));
    }
}
