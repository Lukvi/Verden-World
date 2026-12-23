package io.github.lukvi.verdenworld.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Transição visual da identidade escolhida para o primeiro despertar em Verden. */
public final class VerdenArrivalScreen extends Screen {
    private int ticks;
    private boolean previousHudHidden;

    public VerdenArrivalScreen() {
        super(Text.literal("Verden — Despertar"));
    }

    @Override protected void init() {
        super.init();
        previousHudHidden = client.options.hudHidden;
        client.options.hudHidden = true;
    }

    @Override public void tick() {
        super.tick();
        if (++ticks >= 92 && client != null) client.setScreen(null);
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        float age = ticks + delta;
        int alpha;
        if (age < 24) alpha = 255 - (int)(age / 24f * 255);
        else if (age > 72) alpha = (int)Math.min(150, (age - 72) / 20f * 150);
        else alpha = 0;
        if (alpha > 0) context.fill(0, 0, width, height, (alpha << 24) | 0x00FFFFFF);

        if (age >= 22 && age <= 72) {
            float fadeIn = Math.min(1f, (age - 22) / 16f);
            int textAlpha = (int)(fadeIn * 255);
            context.fill(0, height / 2 - 34, width, height / 2 + 38, (int)(fadeIn * 145) << 24);
            context.drawCenteredTextWithShadow(textRenderer, Text.literal("F L E R I N"),
                    width / 2, height / 2 - 15, (textAlpha << 24) | 0x00F2D7A0);
            context.drawCenteredTextWithShadow(textRenderer, Text.literal("Uma nova vida começa em Verden."),
                    width / 2, height / 2 + 8, (textAlpha << 24) | 0x00FFFFFF);
        }
        super.render(context, Integer.MIN_VALUE, Integer.MIN_VALUE, delta);
    }

    @Override public void removed() {
        if (client != null) client.options.hudHidden = previousHudHidden;
        super.removed();
    }

    @Override public boolean shouldPause() { return false; }
    @Override public boolean shouldCloseOnEsc() { return false; }
}
