package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.PartyUi;
import io.github.lukvi.verdenworld.network.VerdenJournalRequestPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.sound.SoundEvents;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.text.Text;

/** Tela do grupo: membros à esquerda, ficha e ordens à direita. */
public final class PartyScreen extends Screen {
    private int selected;

    public PartyScreen() {
        super(Text.literal("Seu grupo"));
    }

    private int left() { return (width - PartyUi.SCREEN_W) / 2; }

    private int top() { return (height - PartyUi.SCREEN_H) / 2; }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        var members = PartyClient.members();
        if (button == 0) {
            for (var spot : PartyUi.buttons(left(), top(), members, selected)) {
                if (!spot.contains(mouseX, mouseY)) continue;
                client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                if (spot.id().equals("aba_grupo")) return true;
                if (spot.id().equals("aba_jogadores"))
                    ClientPlayNetworking.send(new VerdenJournalRequestPayload("social:abrir"));
                else if (spot.id().equals("aba_lacos"))
                    ClientPlayNetworking.send(new VerdenJournalRequestPayload("laco:abrir"));
                else if (spot.id().startsWith("sel:")) selected = Integer.parseInt(spot.id().substring(4));
                else ClientPlayNetworking.send(new VerdenJournalRequestPayload(
                        "grupo:" + spot.id() + ":" + members.get(selected).id()));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x77000000);
        var members = PartyClient.members();
        if (selected >= members.size()) selected = Math.max(0, members.size() - 1);
        PartyUi.screen(new GuiPainter(context), left(), top(), members, selected, mouseX, mouseY);
    }

    @Override
    public boolean shouldPause() { return false; }
}
