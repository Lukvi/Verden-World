package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.ArrivalBannerPolicy;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.network.VerdenArrivalBannerPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;

/** Cartão temporário de chegada, com o céu do momento. Não há HUD permanente. */
public final class ArrivalBannerHud {
    private static VerdenArrivalBannerPayload current;
    private static int age;
    /** Capital recém-descoberta esperando a tela ficar livre para o sobrevoo. */
    private static VerdenArrivalBannerPayload flyover;
    private static int flyoverWait;

    private ArrivalBannerHud() { }

    /** A bússola sai do caminho enquanto o cartão ocupa o topo. */
    static boolean isShowing() { return current != null; }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(VerdenArrivalBannerPayload.ID, (payload, context) -> {
            current = payload;
            age = 0;
            // Flerin já tem o panorama da introdução.
            if (payload.experience() > 0 && payload.kind().equals("capital")
                    && !payload.name().equals("Flerin")) {
                flyover = payload;
                flyoverWait = 200;
            }
            context.client().getSoundManager().play(PositionedSoundInstance.master(
                    SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, payload.experience() > 0 ? 1.2F : 0.8F, 0.6F));
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (flyover != null) {
                // Só começa a pé, em chão firme e sem outra tela; senão desiste.
                if (client.currentScreen == null && client.player != null && client.player.isOnGround()
                        && !client.player.hasVehicle() && client.player.hurtTime == 0) {
                    client.setScreen(new CapitalFlyoverScreen(flyover));
                    flyover = null;
                } else if (--flyoverWait <= 0) flyover = null;
            }
            // Com uma tela aberta o cartão espera, para não passar sem ser visto.
            if (current != null && client.currentScreen == null
                    && ++age >= ArrivalBannerPolicy.TOTAL_TICKS) current = null;
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            current = null;
            flyover = null;
        });
        HudRenderCallback.EVENT.register((context, tickCounter) ->
                render(context, tickCounter.getTickDelta(false)));
    }

    private static void render(DrawContext context, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (current == null || client.world == null || client.options.hudHidden
                || client.currentScreen != null) return;
        float opacity = ArrivalBannerPolicy.opacity(age + delta);
        int alpha = (int) (opacity * 255);
        if (alpha < 8) return; // o texto vanilla trata alfa quase zero como opaco

        VerdenCalendar.ClockTime time = VerdenCalendar.atDayTicks(client.world.getTimeOfDay());
        boolean night = ArrivalBannerPolicy.isNight(time.hour());
        int accent = night ? 0x9DB8F2 : 0xF2C46D;
        int centre = context.getScaledWindowWidth() / 2;
        int top = 18;

        // Arco do céu: os pontos já percorridos ficam acesos.
        float progress = ArrivalBannerPolicy.skyProgress(time.hour(), time.minute());
        for (int i = 0; i <= 16; i++) {
            float step = i / 16F;
            int x = arcX(centre, step), y = arcY(top, step);
            context.fill(x, y, x + 1, y + 1, argb(step <= progress ? alpha : alpha / 3, accent));
        }
        int bx = arcX(centre, progress), by = arcY(top, progress);
        context.fill(bx - 2, by - 3, bx + 3, by + 4, argb(alpha, accent));
        context.fill(bx - 3, by - 2, bx + 4, by + 3, argb(alpha, accent));
        if (night) context.fill(bx, by - 3, bx + 4, by + 1, argb(alpha, 0x26304A)); // minguante

        drawCrest(context, current.name(), centre - 82, top + 6, alpha);
        drawCrest(context, current.name(), centre + 65, top + 6, alpha);

        context.getMatrices().push();
        context.getMatrices().translate(centre, top + 29, 0);
        context.getMatrices().scale(2F, 2F, 1F);
        context.drawCenteredTextWithShadow(client.textRenderer, current.name(), 0, 0, argb(alpha, 0xFFF6E3));
        context.getMatrices().pop();

        // A linha se abre do centro enquanto o cartão aparece.
        int half = (int) (80 * Math.min(1F, (age + delta) / 24F));
        context.fill(centre - half, top + 50, centre + half, top + 51, argb(alpha, accent));

        context.drawCenteredTextWithShadow(client.textRenderer,
                ArrivalBannerPolicy.kindLabel(current.kind()) + ", dia " + current.day() + " do mês "
                        + current.month() + ", " + time.formatted(), centre, top + 55, argb(alpha, 0xD8D2C4));
        context.drawCenteredTextWithShadow(client.textRenderer,
                ArrivalBannerPolicy.line(current.name(), current.settlement(), time.hour()), centre, top + 67, argb(alpha, accent));
        if (current.experience() > 0) context.drawCenteredTextWithShadow(client.textRenderer,
                "Lugar descoberto: +" + current.experience() + " XP de Exploração",
                centre, top + 81, argb(alpha, 0xFFD36B));
    }

    /** Fênix sobre espadas cruzadas, o símbolo de Jord. */
    private static final String[] PHOENIX = {
            "#.....###.....#",
            "##.....#.....##",
            "###...###...###",
            ".####.###.####.",
            "..###########..",
            "....#######....",
            "......###......",
            ".x...#.#.#...x.",
            "..x.#..#..#.x..",
            "...x.......x...",
            "..x.x.....x.x..",
    };

    private static void drawCrest(DrawContext context, String place, int x, int y, int alpha) {
        boolean jord = place.equals("Jord") || place.equals("Porto de Jord");
        boolean flerin = place.equals("Flerin");
        if (!jord && !flerin) return;
        context.fill(x, y, x + 17, y + 17, argb(alpha, 0xC9A24B));
        context.fill(x + 1, y + 1, x + 16, y + 16, argb(alpha, jord ? 0x17151C : 0xA8322D));
        if (!jord) return; // Flerin: bandeira avermelhada; o símbolo não é descrito.
        for (int row = 0; row < PHOENIX.length; row++) {
            for (int column = 0; column < PHOENIX[row].length(); column++) {
                char pixel = PHOENIX[row].charAt(column);
                if (pixel == '.') continue;
                context.fill(x + 1 + column, y + 3 + row, x + 2 + column, y + 4 + row,
                        argb(alpha, pixel == '#' ? 0xF2C14E : 0xBFC3CC));
            }
        }
    }

    private static int arcX(int centre, float step) {
        return centre - (int) Math.round(Math.cos(Math.PI * step) * 46);
    }

    private static int arcY(int top, float step) {
        return top + 20 - (int) Math.round(Math.sin(Math.PI * step) * 16);
    }

    private static int argb(int alpha, int rgb) {
        return alpha << 24 | rgb;
    }
}
