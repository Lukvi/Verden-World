package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.network.VerdenArrivalBannerPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Inicia o sobrevoo quando uma capital ou um lugar marcante é descoberto. */
public final class CapitalFlyoverTrigger {
    private static VerdenArrivalBannerPayload pending;
    private static int wait;
    private static long quietUntil;

    /** A abertura e os primeiros instantes de quem acabou de nascer não são interrompidos por sobrevoo. */
    static void hush() {
        pending = null;
        quietUntil = System.currentTimeMillis() + 60_000L;
    }

    private CapitalFlyoverTrigger() { }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(VerdenArrivalBannerPayload.ID, (payload, context) -> {
            // Flerin já tem o panorama da introdução.
            boolean landmark = payload.kind().equals("capital") || payload.name().equals("Montainezz")
                    || payload.name().equals("Porto de Jord") || payload.name().equals("Interseção dos Rios");
            if (payload.experience() > 0 && landmark && !payload.name().equals("Flerin")
                    && System.currentTimeMillis() >= quietUntil) {
                pending = payload;
                wait = 200;
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (pending == null) return;
            // Só começa a pé, em chão firme e sem outra tela; senão desiste.
            if (client.currentScreen == null && client.player != null && client.player.isOnGround()
                    && !client.player.hasVehicle() && client.player.hurtTime == 0) {
                client.setScreen(new CapitalFlyoverScreen(pending));
                pending = null;
            } else if (--wait <= 0) pending = null;
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            pending = null;
            quietUntil = 0L;
        });
    }
}
