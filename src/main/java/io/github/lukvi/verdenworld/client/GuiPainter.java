package io.github.lukvi.verdenworld.client;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.SpellUi;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

/** Liga o desenho comum das telas de magia ao DrawContext do jogo. */
final class GuiPainter implements SpellUi.Painter {
    private final DrawContext context;

    GuiPainter(DrawContext context) {
        this.context = context;
    }

    @Override
    public void fill(int x1, int y1, int x2, int y2, int argb) {
        context.fill(x1, y1, x2, y2, argb);
    }

    @Override
    public void text(String text, int x, int y, int argb) {
        context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text, x, y, argb);
    }

    @Override
    public int width(String text) {
        return MinecraftClient.getInstance().textRenderer.getWidth(text);
    }

    @Override
    public void glyph(String glyph, int x, int y, int size, int argb) {
        RenderSystem.enableBlend();
        context.setShaderColor((argb >> 16 & 255) / 255.0F, (argb >> 8 & 255) / 255.0F, (argb & 255) / 255.0F,
                (argb >>> 24) / 255.0F);
        context.drawTexture(VerdenWorldMod.id("textures/gui/magic/" + glyph + ".png"), x, y, size, size,
                0.0F, 0.0F, 32, 32, 32, 32);
        context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void model(String form, String school, int x, int y, int size, float age) {
        MatrixStack matrices = context.getMatrices();
        matrices.push();
        matrices.translate(x, y, 120.0F);
        matrices.scale(size * 0.75F, -size * 0.75F, size * 0.2F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(18.0F));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(58.0F + (float) Math.sin(age * 0.05F) * 30.0F));
        SpellRenderer.draw(matrices, context.getVertexConsumers(), form, school, age, 1.0F);
        context.draw();
        matrices.pop();
    }
}
