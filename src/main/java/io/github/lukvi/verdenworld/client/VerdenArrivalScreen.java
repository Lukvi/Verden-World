package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.ArrivalTourPolicy;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Panorama cinematográfico de chegada antes de abrir o Atlas pela primeira vez. */
public final class VerdenArrivalScreen extends Screen {
    private int ticks;
    private int shownShot = -1;
    private float shotStartedAt;
    private boolean previousHudHidden;
    private float originalYaw;
    private float originalPitch;
    private int originalFov;

    public VerdenArrivalScreen() { super(Text.literal("Verden — Despertar")); }

    @Override protected void init() {
        super.init();
        previousHudHidden = client.options.hudHidden;
        originalFov = client.options.getFov().getValue();
        if (client.player != null) {
            originalYaw = client.player.getYaw();
            originalPitch = client.player.getPitch();
        }
        client.options.hudHidden = true;
        client.options.getFov().setValue(Math.min(originalFov, 70));
    }

    @Override public void tick() {
        super.tick();
        ticks++;
        if (client != null && client.player != null) {
            ArrivalTourPolicy.Camera pose = ArrivalTourPolicy.camera(ticks, originalPitch);
            client.player.setYaw(originalYaw + pose.yawOffset());
            client.player.setPitch(pose.pitch());
        }
        if (ticks >= ArrivalTourPolicy.DURATION_TICKS) openAtlas();
    }

    private void openAtlas() {
        if (client == null) return;
        restoreCamera();
        client.setScreen(new io.github.lukvi.verdenworld.client.gps.GpsScreen(null));
    }

    private void restoreCamera() {
        if (client == null) return;
        client.options.hudHidden = previousHudHidden;
        client.options.getFov().setValue(originalFov);
        if (client.player != null) {
            client.player.setYaw(originalYaw);
            client.player.setPitch(originalPitch);
        }
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        float age = ticks + delta;
        float fade = ArrivalTourPolicy.fade(ticks);
        int alpha = Math.max(0, Math.min(255, (int) (fade * 255)));
        if (alpha > 0) context.fill(0, 0, width, height, (alpha << 24) | 0x00101714);
        int shot = ArrivalTourPolicy.shot(ticks);
        String[] titles = {"F L E R I N", "UM MUNDO ALÉM DO HORIZONTE",
                "CAMINHOS E DESCOBERTAS", "SUA JORNADA, SEU RITMO"};
        String[] subtitles = {
                "Este é o seu ponto de partida. Observe a cidade antes de seguir.",
                "Verden se estende muito além do lugar onde você despertou.",
                "Localidades, rios e regiões aparecem no Atlas conforme você explora.",
                "Não há pressa. Escolha para onde ir e construa sua própria história."
        };
        int bandAlpha = age < 18 ? (int) ((1.0F - age / 18.0F) * 150) : 112;
        if (age > ArrivalTourPolicy.DURATION_TICKS - 18) bandAlpha = (int) (fade * 150);
        if (shot != shownShot) {
            shownShot = shot;
            shotStartedAt = age;
        }
        // Barras de cinema que entram em um segundo; cada título surge suavemente.
        int bar = (int) (Math.max(14, height / 12) * Math.min(1.0F, age / 20.0F));
        context.fill(0, 0, width, bar, 0xF0000000);
        context.fill(0, height - 18, width, height, 0xF0000000);
        int textAlpha = Math.max(8, (int) (255 * Math.min(1.0F, (age - shotStartedAt) / 16.0F))) << 24;
        int y = height - 88;
        context.fill(0, y - 18, width, height - 20, (bandAlpha << 24));
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(titles[shot]), width / 2, y, textAlpha | 0xFFDFA0);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(subtitles[shot]), width / 2, y + 20, textAlpha | 0xF0EEE8);
        int barWidth = Math.min(260, width - 48), barX = (width - barWidth) / 2;
        context.fill(barX, y + 43, barX + barWidth, y + 45, 0x665D665E);
        context.fill(barX, y + 43, barX + (int) (barWidth
                * Math.min(1.0, ticks / (double) ArrivalTourPolicy.DURATION_TICKS)),
                y + 45, 0xFFE3BC78);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Panorama de chegada  ·  " + (shot + 1) + " / 4"), width / 2, 14, 0xFFD7D3C8);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Enter ou Espaço: abrir Atlas agora  ·  Esc: continuar"),
                width / 2, height - 12, 0xFFD7D3C8);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_SPACE
                || keyCode == GLFW.GLFW_KEY_ESCAPE) {
            openAtlas();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    @Override public boolean shouldPause() { return false; }
    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public void removed() { restoreCamera(); super.removed(); }
}
