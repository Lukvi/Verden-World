package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.GuildUi;
import io.github.lukvi.verdenworld.network.VerdenJournalRequestPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** Conversa com o mestre de uma guilda. */
public final class StoryScreen extends Screen {
    private final NbtCompound data;
    private final List<String> labels = new ArrayList<>(), requests = new ArrayList<>();
    private int shown;

    public StoryScreen(NbtCompound data) {
        super(Text.literal(data.getString("speaker")));
        this.data = data;
        NbtList choices = data.getList("choices", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < choices.size(); i++) {
            labels.add(choices.getCompound(i).getString("label"));
            requests.add(choices.getCompound(i).getString("request"));
        }
    }

    private boolean written() {
        return shown >= data.getString("text").length();
    }

    @Override public void tick() {
        if (written()) return;
        shown += 2;
        if (shown % 8 == 0)
            client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK.value(), 1.8F, 0.08F));
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        GuildUi.story(new GuiPainter(context), width, height, data.getString("speaker"), data.getString("role"),
                data.getString("heading"), data.getString("text"), shown, labels,
                GuildUi.hit(mouseX, mouseY, labels.size(), width, height), data.getInt("color"));
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!written()) shown = data.getString("text").length();
        else choose(GuildUi.hit(mouseX, mouseY, labels.size(), width, height));
        return true;
    }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!written() && (keyCode == GLFW.GLFW_KEY_SPACE || keyCode == GLFW.GLFW_KEY_ENTER)) {
            shown = data.getString("text").length();
            return true;
        }
        if (written() && keyCode >= GLFW.GLFW_KEY_1 && keyCode <= GLFW.GLFW_KEY_9) {
            choose(keyCode - GLFW.GLFW_KEY_1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void choose(int index) {
        if (index < 0 || index >= labels.size()) return;
        String request = requests.get(index);
        close();
        if (!request.isEmpty()) ClientPlayNetworking.send(new VerdenJournalRequestPayload(request));
    }

    @Override public boolean shouldPause() { return false; }
}
