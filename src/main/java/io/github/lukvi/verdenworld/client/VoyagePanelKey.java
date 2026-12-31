package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.network.VerdenJournalRequestPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/** Tecla do painel da viagem: de dentro do veículo não dá para clicar nele. */
final class VoyagePanelKey {
    private VoyagePanelKey() { }

    static void register() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.verden_world.voyage", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_Y, "category.verden_world"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.wasPressed())
                if (client.player != null && client.player.hasVehicle())
                    ClientPlayNetworking.send(new VerdenJournalRequestPayload(
                            "loja:viagem_abrir:00000000-0000-0000-0000-000000000000:x"));
        });
    }
}
