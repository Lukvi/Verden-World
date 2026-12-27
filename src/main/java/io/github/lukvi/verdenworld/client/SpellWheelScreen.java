package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.SpellUi;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Roda de escolha: segure a tecla, aponte com o mouse e solte. */
public final class SpellWheelScreen extends Screen {
    private int hovered = MagicHud.selected;
    private int ticks;

    public SpellWheelScreen() {
        super(Text.translatable("screen.verden_world.spell_wheel"));
    }

    @Override
    public void tick() {
        ticks++;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        hovered = SpellUi.wheelPick(width, height, mouseX, mouseY, hovered);
        SpellUi.wheel(new GuiPainter(context), width, height, MagicHud.slots(), hovered, ticks + delta);
    }

    private void choose() {
        if (!VerdenWorldClient.slotState(hovered).isEmpty()) MagicHud.selected = hovered;
        close();
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (VerdenWorldClient.isWheelKey(keyCode, scanCode)) {
            choose();
            return true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode >= GLFW.GLFW_KEY_1 && keyCode <= GLFW.GLFW_KEY_4) {
            hovered = keyCode - GLFW.GLFW_KEY_1;
            choose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        choose();
        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
