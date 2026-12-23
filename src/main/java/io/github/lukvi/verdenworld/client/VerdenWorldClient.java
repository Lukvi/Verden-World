package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.network.VerdenPanelPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.TypedActionResult;

/** Registros exclusivamente visuais do cliente. */
public final class VerdenWorldClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(VerdenWorldMod.CARGO_CART_ENTITY, CargoCartRenderer::new);
        ClientPlayNetworking.registerGlobalReceiver(VerdenPanelPayload.ID, (payload, context) ->
                context.client().setScreen(new VerdenPanelScreen(payload.data())));
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (!world.isClient || !player.getStackInHand(hand).isOf(VerdenWorldMod.WORLD_MAP))
                return TypedActionResult.pass(player.getStackInHand(hand));
            MinecraftClient.getInstance().setScreen(new VerdenMapScreen());
            return TypedActionResult.success(player.getStackInHand(hand));
        });
    }
}
