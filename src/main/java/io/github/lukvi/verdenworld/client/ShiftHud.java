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
    /** Um cartão por assunto: o do ofício e o da guilda. */
    private static final java.util.Map<String, NbtCompound> CARDS = new java.util.TreeMap<>();

    private ShiftHud() { }

    static void register() {
        ClientPlayNetworking.registerGlobalReceiver(VerdenShiftPayload.ID, (payload, context) -> {
            String slot = payload.data().getString("slot");
            if (payload.data().contains("title")) CARDS.put(slot, payload.data());
            else CARDS.remove(slot);
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> CARDS.clear());
        HudRenderCallback.EVENT.register((context, tickCounter) -> render(context, tickCounter.getTickDelta(false)));
    }

    private static void render(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (CARDS.isEmpty() || client.player == null || client.options.hudHidden
                || client.getDebugHud().shouldShowDebugHud()) return;
        int y = JourneyHud.bottom > 0 ? JourneyHud.bottom + 6 : context.getScaledWindowHeight() / 6;
        for (NbtCompound card : CARDS.values()) y = draw(context, client, card, y, tickDelta) + 6;
    }

    private static int draw(DrawContext context, MinecraftClient client, NbtCompound card, int y, float tickDelta) {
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
        return ShiftUi.card(new GuiPainter(context), context.getScaledWindowWidth() - JourneyUi.PANEL_W - 6, y,
                card.getString("title"), lines, card.getString("foot"), angle, distance, card.getInt("seconds"),
                card.getInt("color"));
    }
}
