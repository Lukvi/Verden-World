package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.CrimeUi;
import io.github.lukvi.verdenworld.core.PartyUi;
import io.github.lukvi.verdenworld.network.VerdenJournalRequestPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** A voz de prisão. Fechar com Esc não resolve: a guarda pergunta de novo. */
final class CrimeScreen extends Screen {
    private final CrimeUi.Arrest arrest;

    CrimeScreen(NbtCompound data) {
        super(Text.literal("Voz de prisão"));
        List<String> crimes = new ArrayList<>();
        for (NbtElement element : data.getList("crimes", NbtElement.STRING_TYPE)) crimes.add(element.asString());
        arrest = new CrimeUi.Arrest(data.getString("town"), data.getInt("points"), crimes, data.getInt("money"));
    }

    private int left() { return (width - PartyUi.SCREEN_W) / 2; }

    private int top() { return (height - PartyUi.SCREEN_H) / 2; }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (var spot : CrimeUi.buttons(left(), top(), arrest.points())) {
                if (!spot.contains(mouseX, mouseY)) continue;
                client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                ClientPlayNetworking.send(new VerdenJournalRequestPayload("crime:" + spot.id()));
                close();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x88200008);
        CrimeUi.screen(new GuiPainter(context), left(), top(), arrest, mouseX, mouseY);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
