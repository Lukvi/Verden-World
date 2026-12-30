package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.network.VerdenPlaceItemPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

final class PlacedItemClient {
    private PlacedItemClient() { }

    static void register() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.verden_world.place_item", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_Y, "category.verden_world"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.wasPressed()) {
                if (client.player != null && ClientPlayNetworking.canSend(VerdenPlaceItemPayload.ID))
                    ClientPlayNetworking.send(new VerdenPlaceItemPayload());
            }
        });
    }
}
