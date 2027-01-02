package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.ScreenshotRecorder;

/** Só no ramo de teste. */
final class ClientSmokeDriver {
    private static int fly = -1;

    static void register() {
        if (System.getenv("VERDEN_SMOKE") == null) return;
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            String text = message.getString();
            if (!text.startsWith("SMOKE:")) return;
            String order = text.substring(6);
            MinecraftClient client = MinecraftClient.getInstance();
            client.execute(() -> run(client, order));
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (fly < 0 || client.player == null) return;
            fly++;
            if (fly % 5 == 0 && fly < 100) VerdenWorldMod.LOG.info("SMOKE cliente voo t={} voando={} pos={} vel={}",
                    fly, client.player.isFallFlying(), client.player.getPos(), client.player.getVelocity());
            if (fly == 2 && client.player.checkFallFlying())
                client.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket(
                        client.player, net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode.START_FALL_FLYING));
            if (fly == 5) client.options.jumpKey.setPressed(true);
        });
    }

    private static void run(MinecraftClient client, String order) {
        try {
            if (order.startsWith("shot:")) {
                if (client.player != null) io.github.lukvi.verdenworld.VerdenWorldMod.LOGGER.info("SMOKE mao cliente slot="
                        + client.player.getInventory().selectedSlot + " item=" + client.player.getMainHandStack()
                        + " livro=" + client.player.getMainHandStack().contains(net.minecraft.component.DataComponentTypes.WRITTEN_BOOK_CONTENT)
                        + " tela=" + (client.currentScreen == null ? "-" : client.currentScreen.getClass().getSimpleName()));
                VerdenWorldMod.LOG.info("SMOKE foto {} tela={}", order.substring(5),
                        client.currentScreen == null ? "-" : client.currentScreen.getClass().getSimpleName());
                client.inGameHud.getChatHud().clear(false);
                ScreenshotRecorder.saveScreenshot(client.runDirectory, order.substring(5) + ".png",
                        client.getFramebuffer(), ignored -> { });
            } else if (order.equals("close")) client.setScreen(null);
            else if (order.equals("third")) client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            else if (order.equals("fly")) fly = 0;
            else if (order.equals("front")) client.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
            else if (order.equals("first")) client.options.setPerspective(Perspective.FIRST_PERSON);
            else if (order.startsWith("map:")) {
                var tab = io.github.lukvi.verdenworld.client.gps.GpsScreen.class.getDeclaredField("tab");
                tab.setAccessible(true);
                tab.setInt(null, Integer.parseInt(order.substring(4)));
                client.setScreen(new io.github.lukvi.verdenworld.client.gps.GpsScreen(null));
            }
            else if (order.equals("land")) {
                fly = -1;
                client.options.jumpKey.setPressed(false);
                client.options.setPerspective(Perspective.FIRST_PERSON);
            } else if (order.equals("grimoire")) client.setScreen(new GrimoireScreen());
            else if (order.equals("journal"))
                ClientPlayNetworking.send(new io.github.lukvi.verdenworld.network.VerdenJournalRequestPayload(""));
            else if (order.equals("stop")) client.scheduleStop();
        } catch (Throwable t) {
            VerdenWorldMod.LOG.error("SMOKE FALHA cliente " + order, t);
        }
    }
}
