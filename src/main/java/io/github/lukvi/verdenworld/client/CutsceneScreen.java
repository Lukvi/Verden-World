package io.github.lukvi.verdenworld.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Cena curta: a tela escurece entre duas tarjas e conta o que aconteceu, linha por linha. */
final class CutsceneScreen extends Screen {
    private static final int LINE_TICKS = 40;
    private final String heading;
    private final List<String> lines = new ArrayList<>();
    private int age;

    CutsceneScreen(NbtCompound data) {
        super(Text.literal("Cena"));
        heading = data.getString("title");
        for (NbtElement element : data.getList("lines", NbtElement.STRING_TYPE)) lines.add(element.asString());
    }

    private int length() { return (lines.size() + 1) * LINE_TICKS + 20; }

    @Override
    public void tick() {
        if (age % LINE_TICKS == 0 && age / LINE_TICKS <= lines.size() && client != null)
            client.getSoundManager().play(PositionedSoundInstance.master(
                    age == 0 ? SoundEvents.BLOCK_IRON_DOOR_CLOSE : SoundEvents.BLOCK_CHAIN_STEP, 0.9F));
        if (++age >= length()) close();
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        float time = age + delta;
        // Escurece depressa e clareia no fim.
        float fade = Math.min(1.0F, Math.min(time / 6.0F + 0.4F, (length() - time) / 20.0F));
        int alpha = Math.max(0, (int) (fade * 255.0F));
        context.fill(0, 0, width, height, alpha << 24 | 0x07050A);
        int bar = (int) (Math.min(1.0F, time / 14.0F) * height / 7);
        context.fill(0, 0, width, bar, 0xFF000000);
        context.fill(0, height - bar, width, height, 0xFF000000);
        context.fill(0, bar, width, bar + 1, 0xFF8E3A45);
        context.fill(0, height - bar - 1, width, height - bar, 0xFF8E3A45);
        int y = height / 2 - (lines.size() * 16 + 30) / 2;
        if (alpha < 24) return;
        context.getMatrices().push();
        context.getMatrices().translate(width / 2.0F, y, 0.0F);
        context.getMatrices().scale(2.0F, 2.0F, 1.0F);
        context.drawCenteredTextWithShadow(textRenderer, heading, 0, 0, alpha << 24 | 0xFFD88A);
        context.getMatrices().pop();
        for (int i = 0; i < lines.size(); i++) {
            float shown = (time - (i + 1) * LINE_TICKS) / 12.0F;
            int mine = Math.max(0, Math.min(alpha, (int) (shown * 255.0F)));
            if (mine >= 24)
                context.drawCenteredTextWithShadow(textRenderer, lines.get(i), width / 2, y + 32 + i * 16,
                        mine << 24 | 0xF0EEE8);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
