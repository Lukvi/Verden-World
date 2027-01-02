package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.JourneyUi;
import io.github.lukvi.verdenworld.event.IntroductionService;
import io.github.lukvi.verdenworld.network.VerdenIntroductionActionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Onde nascer: um cartão por cidade. */
public final class BirthplaceScreen extends Screen {
    private int waiting;

    public BirthplaceScreen() {
        super(Text.literal("Onde sua história começa?"));
    }

    @Override public void tick() {
        if (waiting > 0) waiting--;
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        JourneyUi.birthplaces(new GuiPainter(context), width, height,
                JourneyUi.hit(mouseX, mouseY, width, height));
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int card = button == 0 ? JourneyUi.hit(mouseX, mouseY, width, height) : -1;
        if (card >= 0) choose(card);
        return true;
    }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode >= GLFW.GLFW_KEY_1 && keyCode <= GLFW.GLFW_KEY_6) {
            choose(keyCode - GLFW.GLFW_KEY_1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void choose(int card) {
        if (waiting > 0) return;
        waiting = 60;
        client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F));
        ClientPlayNetworking.send(new VerdenIntroductionActionPayload(IntroductionService.BIRTH_STAGE, card));
    }

    @Override public boolean shouldPause() { return false; }
    @Override public boolean shouldCloseOnEsc() { return false; }
}
