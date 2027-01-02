package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.JourneyUi;
import io.github.lukvi.verdenworld.core.ShiftUi;
import io.github.lukvi.verdenworld.network.VerdenShiftPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

/** A lista do expediente na tela, abaixo dos primeiros objetivos quando os dois aparecem. */
final class ShiftHud {
    private static NbtCompound card;

    private ShiftHud() { }

    static void register() {
        ClientPlayNetworking.registerGlobalReceiver(VerdenShiftPayload.ID, (payload, context) ->
                card = payload.data().contains("title") ? payload.data() : null);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> card = null);
        HudRenderCallback.EVENT.register((context, tickCounter) -> render(context, tickCounter.getTickDelta(false)));
    }

    private static void render(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (card == null || client.player == null || client.options.hudHidden
                || client.getDebugHud().shouldShowDebugHud()) return;
        NbtList saved = card.getList("lines", NbtElement.COMPOUND_TYPE);
        List<ShiftUi.Line> lines = new ArrayList<>();
        for (int i = 0; i < saved.size(); i++) {
            NbtCompound line = saved.getCompound(i);
            lines.add(new ShiftUi.Line(line.getString("text"), line.getString("count"), line.getBoolean("done"),
                    line.getBoolean("urgent")));
        }
        double angle = 0.0;
        int distance = -1;
        if (card.contains("x")) {
            double dx = card.getInt("x") + 0.5 - client.player.getX(), dz = card.getInt("z") + 0.5 - client.player.getZ();
            float bearing = (float) Math.toDegrees(Math.atan2(-dx, dz));
            angle = Math.toRadians(MathHelper.wrapDegrees(bearing - client.player.getYaw(tickDelta)));
            distance = (int) Math.hypot(dx, dz);
        }
        int y = JourneyHud.bottom > 0 ? JourneyHud.bottom + 6 : context.getScaledWindowHeight() / 4;
        ShiftUi.card(new GuiPainter(context), context.getScaledWindowWidth() - JourneyUi.PANEL_W - 6, y,
                card.getString("title"), lines, card.getString("foot"), angle, distance, card.getInt("seconds"),
                card.getInt("color"));
    }
}
