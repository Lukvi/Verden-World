package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.network.ProsaOpenPayload;
import io.github.lukvi.verdenworld.network.ProsaPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

/** Mire num morador e aperte a vírgula (configurável) para abrir a prosa. */
public final class ProsaClient {
    private ProsaClient() { }

    public static void register() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.verden_world.prosa",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_COMMA, "category.verden_world"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.wasPressed()) {
                if (client.currentScreen == null && client.crosshairTarget instanceof EntityHitResult hit
                        && hit.getEntity() instanceof VerdenResidentEntity resident)
                    ClientPlayNetworking.send(new ProsaOpenPayload(resident.getId()));
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(ProsaPayload.ID, (payload, context) -> {
            if (context.client().currentScreen instanceof ProsaScreen open
                    && open.entityId() == payload.entityId()) open.update(payload);
            else context.client().setScreen(new ProsaScreen(payload));
        });
    }
}
