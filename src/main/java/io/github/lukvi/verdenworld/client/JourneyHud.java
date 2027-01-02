package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.JourneyPolicy;
import io.github.lukvi.verdenworld.core.JourneyUi;
import io.github.lukvi.verdenworld.network.VerdenJourneyPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;

/** O objetivo atual, à direita da tela, com a seta até o lugar. */
final class JourneyHud {
    private static NbtCompound card;
    private static long since;
    /** Onde o painel terminou no último quadro, para o do expediente ficar embaixo. */
    static int bottom;

    private JourneyHud() { }

    static void register() {
        ClientPlayNetworking.registerGlobalReceiver(VerdenJourneyPayload.ID, (payload, context) -> {
            NbtCompound data = payload.data();
            if (!data.contains("step")) card = null;
            else {
                if (card != null && card.getInt("step") != data.getInt("step")) since = Util.getMeasuringTimeMs();
                card = data;
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> card = null);
        HudRenderCallback.EVENT.register((context, tickCounter) -> render(context, tickCounter.getTickDelta(false)));
    }

    private static void render(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        bottom = 0;
        if (card == null || client.player == null || client.options.hudHidden
                || client.getDebugHud().shouldShowDebugHud()) return;
        int step = card.getInt("step");
        if (step < 0 || step >= JourneyPolicy.STEPS.size()) return;
        double angle = 0.0;
        int distance = -1;
        if (card.contains("x")) {
            double dx = card.getInt("x") + 0.5 - client.player.getX(), dz = card.getInt("z") + 0.5 - client.player.getZ();
            float bearing = (float) Math.toDegrees(Math.atan2(-dx, dz));
            angle = Math.toRadians(MathHelper.wrapDegrees(bearing - client.player.getYaw(tickDelta)));
            distance = (int) Math.hypot(dx, dz);
        }
        float flash = Math.max(0.0F, 1.0F - (Util.getMeasuringTimeMs() - since) / 1500.0F);
        bottom = JourneyUi.tracker(new GuiPainter(context), context.getScaledWindowWidth() - JourneyUi.PANEL_W - 6,
                context.getScaledWindowHeight() / 4, step, angle, distance, flash);
    }
}
