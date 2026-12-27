package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.network.VerdenJournalRequestPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;

/** Folha pregada: lista o que o quadro, o cartaz ou o posto oferece, uma ação por vez. */
public final class BoardScreen extends Screen {
    private static final int W = 320, H = 214, ROWS = 8, INK = 0xFF2B2118;
    private final NbtCompound data;
    private final NbtList rows;
    private int left, top, scroll, chosen = -1;
    private ButtonWidget action;

    public BoardScreen(NbtCompound data) {
        super(Text.literal(data.getString("title")));
        this.data = data;
        this.rows = data.getList("rows", NbtElement.COMPOUND_TYPE);
    }

    @Override protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        action = addDrawableChild(ButtonWidget.builder(Text.literal(""), b -> {
            if (chosen < 0 || chosen >= rows.size()) return;
            NbtCompound row = rows.getCompound(chosen);
            ClientPlayNetworking.send(new VerdenJournalRequestPayload(row.getString("request")));
            if (row.getBoolean("close")) close();
        }).dimensions(left + W - 82, top + H - 28, 74, 20).build());
        refresh();
    }

    private void refresh() {
        boolean ready = chosen >= 0 && chosen < rows.size() && !rows.getCompound(chosen).getString("request").isEmpty();
        action.visible = ready;
        if (ready) action.setMessage(Text.literal(rows.getCompound(chosen).getString("action")));
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseX >= left + 8 && mouseX < left + W - 8) {
            int row = (int) Math.floor((mouseY - (top + 34)) / 16);
            if (row >= 0 && row < ROWS && scroll + row < rows.size()) {
                chosen = scroll + row;
                refresh();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll = Math.max(0, Math.min(Math.max(0, rows.size() - ROWS), scroll - (int) Math.signum(vertical) * 2));
        return true;
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x77000000);
        context.fill(left - 6, top - 6, left + W + 6, top + H + 6, 0xFF5A3F27);
        context.fill(left, top, left + W, top + H, 0xFF2F4136);
        context.fill(left + 4, top + 29, left + W - 4, top + 30, 0xFFE3C78B);
        context.drawCenteredTextWithShadow(textRenderer, title, left + W / 2, top + 7, 0xFFFFDFA2);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(data.getString("subtitle")),
                left + W / 2, top + 18, 0xFFD7D3C8);
        if (rows.isEmpty())
            context.drawCenteredTextWithShadow(textRenderer, Text.literal("Nada pregado aqui por enquanto."),
                    left + W / 2, top + 80, 0xFFD7D3C8);
        for (int row = 0; row < ROWS && scroll + row < rows.size(); row++) {
            NbtCompound entry = rows.getCompound(scroll + row);
            int y = top + 34 + row * 16;
            boolean hover = mouseX >= left + 8 && mouseX < left + W - 8 && mouseY >= y && mouseY < y + 16;
            if (scroll + row == chosen || hover)
                context.fill(left + 8, y, left + W - 8, y + 15, scroll + row == chosen ? 0xFF5B6848 : 0xFF394A3E);
            String info = entry.getString("info");
            context.drawTextWithShadow(textRenderer, Text.literal(textRenderer.trimToWidth(entry.getString("text"),
                    W - 36 - textRenderer.getWidth(info))), left + 12, y + 4, entry.getInt("color"));
            context.drawTextWithShadow(textRenderer, Text.literal(info),
                    left + W - 12 - textRenderer.getWidth(info), y + 4, 0xFFBFD9E5);
        }
        if (chosen >= 0 && chosen < rows.size()) {
            var wrapped = textRenderer.wrapLines(Text.literal(rows.getCompound(chosen).getString("detail")), W - 108);
            for (int line = 0; line < wrapped.size() && line < 4; line++)
                context.drawTextWithShadow(textRenderer, wrapped.get(line), left + 12, top + 168 + line * 11, 0xFFF0EEE8);
        }
    }

    @Override public boolean shouldPause() { return false; }
}
