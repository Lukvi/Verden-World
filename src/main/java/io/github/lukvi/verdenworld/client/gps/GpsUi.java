package io.github.lukvi.verdenworld.client.gps;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.world.MapData;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.RotationAxis;

/** O estilo do mapa GPS: painéis escuros com filete dourado, botões e ícones próprios. */
final class GpsUi {
    static final int GOLD = 0xFFC9A25A, GOLD_LIGHT = 0xFFF0D086, GOLD_DARK = 0xFF6E5230,
            INK = 0xFF16100C, TEXT = 0xFFF2ECDC, MUTED = 0xFF9CA8A6, ACCENT = 0xFFE85CD6;

    private GpsUi() { }

    /** Painel com gradiente, filete duplo e cravos nos quatro cantos. */
    static void panel(DrawContext context, int x, int y, int w, int h) {
        context.fill(x - 1, y - 1, x + w + 1, y + h + 1, INK);
        context.fillGradient(x, y, x + w, y + h, 0xF4212C30, 0xF4141B1F);
        context.drawBorder(x, y, w, h, GOLD_DARK);
        context.drawBorder(x + 2, y + 2, w - 4, h - 4, 0x55C9A25A);
        for (int cx : new int[]{x, x + w - 3}) for (int cy : new int[]{y, y + h - 3}) {
            context.fill(cx, cy, cx + 3, cy + 3, GOLD_LIGHT);
            context.fill(cx + 1, cy + 1, cx + 2, cy + 2, GOLD_DARK);
        }
    }

    /** Moldura dourada em volta de um mapa, sem cobri-lo. */
    static void frame(DrawContext context, int x, int y, int w, int h) {
        context.drawBorder(x - 3, y - 3, w + 6, h + 6, INK);
        context.drawBorder(x - 2, y - 2, w + 4, h + 4, GOLD);
        context.drawBorder(x - 1, y - 1, w + 2, h + 2, GOLD_DARK);
        for (int cx : new int[]{x - 4, x + w - 1}) for (int cy : new int[]{y - 4, y + h - 1}) {
            context.fill(cx, cy, cx + 5, cy + 5, INK);
            context.fill(cx + 1, cy + 1, cx + 4, cy + 4, GOLD_LIGHT);
            context.fill(cx + 2, cy + 2, cx + 3, cy + 3, GOLD_DARK);
        }
    }

    static void icon(DrawContext context, String name, int centerX, int centerY, int size) {
        context.drawTexture(VerdenWorldMod.id("textures/gui/gps/" + name + ".png"),
                centerX - size / 2, centerY - size / 2, size, size, 0, 0, 16, 16, 16, 16);
    }

    static String iconName(MapData.Kind kind) { return kind.name().toLowerCase(java.util.Locale.ROOT); }

    /** O alfinete do destino, com a ponta em (x, y). */
    static void pin(DrawContext context, int x, int y) { icon(context, "pin", x, y - 6, 16); }

    /** A seta do jogador, apontando para onde ele olha. */
    static void arrow(DrawContext context, double x, double y, float yaw) {
        context.getMatrices().push();
        context.getMatrices().translate(x, y, 0);
        context.getMatrices().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(yaw + 180));
        icon(context, "arrow", 0, 0, 14);
        context.getMatrices().pop();
    }

    static Button button(int x, int y, int w, String label, ButtonWidget.PressAction action) {
        return new Button(x, y, w, Text.literal(label), action);
    }

    static final class Button extends ButtonWidget {
        Button(int x, int y, int w, Text message, PressAction action) {
            super(x, y, w, 18, message, action, DEFAULT_NARRATION_SUPPLIER);
        }

        @Override
        protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            boolean lit = active && isSelected();
            context.fill(x, y, x + w, y + h, INK);
            context.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1,
                    !active ? 0xFF2A2F31 : lit ? 0xFF7A5C32 : 0xFF3D4B47,
                    !active ? 0xFF202426 : lit ? 0xFF4C381E : 0xFF26302E);
            context.drawBorder(x + 1, y + 1, w - 2, h - 2, !active ? 0xFF454B4C : lit ? GOLD_LIGHT : GOLD_DARK);
            context.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, getMessage(),
                    x + w / 2, y + (h - 8) / 2, !active ? 0xFF6E7575 : lit ? 0xFFFFF4D0 : TEXT);
        }
    }
}
