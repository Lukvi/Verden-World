package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.EventPolicy;
import io.github.lukvi.verdenworld.core.EventUi;
import io.github.lukvi.verdenworld.network.VerdenEventPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;

/** Na tela: o que está acontecendo, para onde ir, e a faixa quando você consegue. */
public final class EventHud {
    private static final long BANNER_MS = 4200;
    private static NbtCompound card;
    private static long cardSince;
    private static NbtCompound banner;
    private static long bannerSince;
    private static NbtCompound versus;
    private static long versusSince;
    private static final long VERSUS_MS = 3000;

    private EventHud() { }

    static void register() {
        ClientPlayNetworking.registerGlobalReceiver(VerdenEventPayload.ID, (payload, context) ->
                receive(context.client(), payload.data()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            card = null;
            banner = null;
            versus = null;
        });
        HudRenderCallback.EVENT.register((context, tickCounter) -> render(context, tickCounter.getTickDelta(false)));
    }

    private static void receive(MinecraftClient client, NbtCompound data) {
        if (data.contains("versus")) {
            versus = data;
            versusSince = Util.getMeasuringTimeMs();
            banner = null;
            client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.GOAT_HORN_SOUNDS.get(0).value(),
                    1.0F, 0.7F));
            return;
        }
        if (data.contains("banner")) {
            banner = data;
            bannerSince = Util.getMeasuringTimeMs();
            client.getSoundManager().play(PositionedSoundInstance.master(data.getBoolean("good")
                    ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE : SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(),
                    1.0F, 0.6F));
            return;
        }
        if (!data.contains("title")) {
            card = null;
            return;
        }
        if (card == null || !card.getString("title").equals(data.getString("title")))
            cardSince = Util.getMeasuringTimeMs();
        card = data;
    }

    private static void render(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;
        GuiPainter painter = new GuiPainter(context);
        long now = Util.getMeasuringTimeMs();
        int width = context.getScaledWindowWidth(), height = context.getScaledWindowHeight();
        if (card != null) {
            double dx = card.getDouble("x") - client.player.getX(), dz = card.getDouble("z") - client.player.getZ();
            float bearing = (float) Math.toDegrees(Math.atan2(-dx, dz));
            double angle = Math.toRadians(MathHelper.wrapDegrees(bearing - client.player.getYaw(tickDelta)));
            EventUi.card(painter, height * 3 / 10, card.getString("title"), card.getString("objective"), angle,
                    (int) Math.hypot(dx, dz), card.getFloat("left"), Math.min(1.0F, (now - cardSince) / 300.0F),
                    card.getInt("color"));
        }
        if (versus != null) {
            float t = (now - versusSince) / (float) VERSUS_MS;
            if (t >= 1.0F) versus = null;
            else {
                int top = height * 2 / 7, stage = versus.getInt("stage");
                EventUi.versus(painter, width, top, versus.getString("versus"), versus.getString("rival"),
                        versus.getString("rank"), stage > 0 ? -1 : versus.getInt("won"), versus.getInt("lost"), t);
                if (stage > 0) EventUi.ladder(painter, width, top + 56, EventPolicy.ROUNDS, stage - 1);
            }
        }
        if (banner != null) {
            float t = (now - bannerSince) / (float) BANNER_MS;
            if (t >= 1.0F) banner = null;
            else EventUi.banner(painter, width, height / 5, banner.getString("banner"), banner.getString("sub"),
                    banner.getInt("color"), t);
        }
    }
}
