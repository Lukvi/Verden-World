package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.sim.Payloads;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class VerdenWorldClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenCreator.ID, (payload, context) ->
                context.client().execute(() -> context.client().setScreen(new CharacterScreen())));
        ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenDashboard.ID, (payload, context) ->
                context.client().execute(() -> context.client().setScreen(new VerdenDashboardScreen(payload.data()))));
    }
}
