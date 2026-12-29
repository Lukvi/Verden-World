package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.clothing.TemperaturePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;

/** Termômetro ao lado da barra de itens e um leve véu alaranjado no calor. */
final class TemperatureHud {
    private static int body = 99, flags;

    static void register() {
        ClientPlayNetworking.registerGlobalReceiver(TemperaturePayload.ID,
                (payload, context) -> {
                    body = payload.body();
                    flags = payload.flags();
                });
        HudRenderCallback.EVENT.register((draw, tick) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (body == 99 || client.player == null || client.options.hudHidden) return;
            int width = draw.getScaledWindowWidth(), height = draw.getScaledWindowHeight();
            if (body > 2) {
                int alpha = Math.min(90, body * 12) << 24;
                draw.fillGradient(0, 0, width, height / 5, alpha | 0xFF7A1A, 0x00FF7A1A);
                draw.fillGradient(0, height - height / 5, width, height, 0x00FF7A1A, alpha | 0xFF7A1A);
            }
            int x = width / 2 + 98, y = height - 14;
            int[] colors = {0xFF3A6FD8, 0xFF7FB6F0, 0xFF6FCF6A, 0xFFF0B347, 0xFFD94A2B};
            draw.fill(x - 1, y - 1, x + 51, y + 6, 0xC0101010);
            for (int i = 0; i < 5; i++) draw.fill(x + i * 10, y, x + i * 10 + 10, y + 5, colors[i]);
            int mark = x + 25 + Math.max(-8, Math.min(8, body)) * 3;
            draw.fill(mark - 1, y - 3, mark + 2, y + 8, 0xFFFFFFFF);
            String weather = (flags & 2) != 0 ? "Nevasca" : (flags & 4) != 0 ? "Tempestade de areia" : "";
            if ((flags & 1) != 0) weather = weather.isEmpty() ? "Molhado" : weather + " · molhado";
            draw.drawTextWithShadow(client.textRenderer, weather, x, y - 24, 0xFF9FD8FF);
            draw.drawTextWithShadow(client.textRenderer,
                    body < -5 ? "Congelando" : body < -2 ? "Frio" : body > 5 ? "Sufocante" : body > 2 ? "Calor" : "Agradável",
                    x, y - 13, 0xFFFFFFFF);
        });
    }
}
