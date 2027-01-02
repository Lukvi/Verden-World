package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.VoyageUi;
import io.github.lukvi.verdenworld.network.VerdenJournalRequestPayload;
import io.github.lukvi.verdenworld.network.VerdenVoyageHudPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/** Barra da viagem no rodapé e a tecla que abre o painel (de dentro do veículo não dá para clicar nele). */
final class VoyageClient {
    private static VerdenVoyageHudPayload state;
    private static int stale;
    private static KeyBinding panelKey;

    private VoyageClient() { }

    static void register() {
        panelKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.verden_world.voyage", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_Y, "category.verden_world"));
        ClientPlayNetworking.registerGlobalReceiver(VerdenVoyageHudPayload.ID, (payload, context) -> {
            state = payload.progress() < 0 ? null : payload;
            stale = 0;
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> state = null);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Sem notícias do servidor por alguns segundos, a barra some.
            if (state != null && !client.isPaused() && ++stale > 80) state = null;
            sway(client);
            while (panelKey.wasPressed())
                if (client.player != null && state != null && client.currentScreen == null)
                    ClientPlayNetworking.send(new VerdenJournalRequestPayload(
                            "loja:viagem_abrir:00000000-0000-0000-0000-000000000000:x"));
        });
        HudRenderCallback.EVENT.register((context, tick) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (state == null || client.options.hudHidden
                    || client.currentScreen != null && !(client.currentScreen instanceof ChatScreen)) return;
            // Acima da vida e do aviso de desmontar.
            VoyageUi.hud(new GuiPainter(context),
                    (context.getScaledWindowWidth() - VoyageUi.HUD_W) / 2,
                    context.getScaledWindowHeight() - 76 - VoyageUi.HUD_H,
                    state.destination(), state.progress(), VoyageUi.duration(state.seconds()), state.boat(), state.air(),
                    panelKey.getBoundKeyLocalizedText().getString(),
                    client.world != null && client.world.getRegistryKey().getValue().getPath().equals("alto_mar")
                            ? "" : client.options.sneakKey.getBoundKeyLocalizedText().getString());
        });
    }

    private static int swayTicks;

    /** Balanço suave da visão durante a viagem; segue a opção de balançar a visão do jogo. */
    private static void sway(MinecraftClient client) {
        if (state == null || client.player == null || client.currentScreen != null || client.isPaused()
                || !client.options.getBobView().getValue()) return;
        // O balão flutua como um barco, só que mais de leve.
        boolean boat = state.boat() || state.air();
        double speed = boat ? 0.07 : 0.55, strength = boat ? 1.1 : 0.22;
        swayTicks++;
        // Soma a diferença entre dois instantes: o mouse continua livre e nada acumula.
        client.player.setPitch(client.player.getPitch() + (float) (strength
                * (Math.sin(swayTicks * speed) - Math.sin((swayTicks - 1) * speed))));
        client.player.setYaw(client.player.getYaw() + (float) (strength * 0.5
                * (Math.sin(swayTicks * speed * 0.6) - Math.sin((swayTicks - 1) * speed * 0.6))));
    }

    static VerdenVoyageHudPayload state() {
        return state;
    }
}
